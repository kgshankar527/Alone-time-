package com.example.data

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String) : DriveAuthOutcome
    data class ResolutionRequired(val pendingIntent: PendingIntent) : DriveAuthOutcome
    data class Failed(val message: String) : DriveAuthOutcome
}

data class DriveBackupResult(
    val fileId: String,
    val modifiedTime: String
)

/**
 * Real Google Drive REST API v3 backup client using Google Identity Services AuthorizationClient
 * with the narrow, Play-recommended `drive.file` scope.
 */
class GoogleDriveBackupService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val backupAdapter = moshi.adapter(AttendanceBackupPayload::class.java).indent("  ")

    private val driveScope = Scope("https://www.googleapis.com/auth/drive.file")

    suspend fun requestDriveAccess(accountEmail: String? = null): DriveAuthOutcome = withContext(Dispatchers.IO) {
        try {
            val builder = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(driveScope))
            if (!accountEmail.isNullOrBlank() && accountEmail.contains("@")) {
                builder.setAccount(Account(accountEmail.trim(), "com.google"))
            }
            val request = builder.build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()
            if (result.hasResolution()) {
                val pending = result.pendingIntent
                if (pending != null) {
                    DriveAuthOutcome.ResolutionRequired(pending)
                } else {
                    DriveAuthOutcome.Failed("Drive अनुमति dialog उपलब्ध नहीं हो सका।")
                }
            } else {
                val token = result.accessToken
                if (!token.isNullOrBlank()) {
                    DriveAuthOutcome.Authorized(token)
                } else {
                    DriveAuthOutcome.Failed("Google Drive access token नहीं मिला।")
                }
            }
        } catch (e: Exception) {
            DriveAuthOutcome.Failed(formatDriveError(e.localizedMessage ?: "Google Drive अनुमति असफल रही।"))
        }
    }

    fun extractTokenFromResolution(intent: Intent?): String? {
        if (intent == null) return null
        return try {
            Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(intent)
                .accessToken
        } catch (_: Exception) {
            null
        }
    }

    suspend fun findExistingBackupFileId(accessToken: String): String? = withContext(Dispatchers.IO) {
        val rawQuery = "name = '$BACKUP_FILE_NAME' and trashed = false"
        val encodedQuery = URLEncoder.encode(rawQuery, "UTF-8")
        val url = "https://www.googleapis.com/drive/v3/files?q=$encodedQuery&spaces=drive&fields=files(id,name,modifiedTime)&pageSize=1"
        val req = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val body = resp.body?.string() ?: return@withContext null
            val json = JSONObject(body)
            val files = json.optJSONArray("files") ?: return@withContext null
            if (files.length() > 0) {
                files.getJSONObject(0).optString("id").takeIf { it.isNotBlank() }
            } else null
        }
    }

    suspend fun uploadBackup(
        accessToken: String,
        knownFileId: String?,
        payload: AttendanceBackupPayload
    ): Result<DriveBackupResult> = withContext(Dispatchers.IO) {
        try {
            val jsonText = backupAdapter.toJson(payload)
            val jsonMedia = "application/json; charset=utf-8".toMediaType()
            val fileId = knownFileId?.takeIf { it.isNotBlank() }
                ?: findExistingBackupFileId(accessToken)

            val request = if (fileId != null) {
                Request.Builder()
                    .url("https://www.googleapis.com/upload/drive/v3/files/$fileId?uploadType=media&fields=id,modifiedTime")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .patch(jsonText.toRequestBody(jsonMedia))
                    .build()
            } else {
                val metadata = JSONObject().apply {
                    put("name", BACKUP_FILE_NAME)
                    put("mimeType", "application/json")
                }.toString()
                val multipart = MultipartBody.Builder()
                    .setType("multipart/related".toMediaType())
                    .addPart(metadata.toRequestBody(jsonMedia))
                    .addPart(jsonText.toRequestBody(jsonMedia))
                    .build()
                Request.Builder()
                    .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,modifiedTime")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(multipart)
                    .build()
            }

            client.newCall(request).execute().use { resp ->
                val respBody = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException(formatHttpDriveError("backup", resp.code, respBody))
                    )
                }
                val parsed = JSONObject(respBody)
                val outId = parsed.optString("id", fileId.orEmpty())
                val outTime = parsed.optString("modifiedTime", "")
                Result.success(DriveBackupResult(fileId = outId, modifiedTime = outTime))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadBackup(
        accessToken: String,
        knownFileId: String?
    ): Result<AttendanceBackupPayload> = withContext(Dispatchers.IO) {
        try {
            val fileId = knownFileId?.takeIf { it.isNotBlank() }
                ?: findExistingBackupFileId(accessToken)
                ?: return@withContext Result.failure(
                    IllegalStateException("Google Drive पर कोई Backup फ़ाइल नहीं मिली।")
                )

            val request = Request.Builder()
                .url("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
                .addHeader("Authorization", "Bearer $accessToken")
                .get()
                .build()

            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException(formatHttpDriveError("restore", resp.code, body))
                    )
                }
                val payload = backupAdapter.fromJson(body)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Backup फ़ाइल सही JSON प्रारूप में नहीं है।")
                    )
                if (!AttendanceCalculations.isValidBackup(payload)) {
                    return@withContext Result.failure(
                        IllegalStateException("Backup फ़ाइल मान्य सीमा से बाहर है।")
                    )
                }
                Result.success(payload)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun formatDriveError(raw: String): String {
        val lower = raw.lowercase()
        return if (lower.contains("403") || lower.contains("access_denied") || lower.contains("accessnotconfigured")) {
            "Error 403 (access_denied): Google Cloud Console में (1) अपना Gmail Test User में जोड़ें या App Publish करें, (2) Google Drive API चालू करें, और (3) drive.file scope जोड़ें।"
        } else {
            raw
        }
    }

    private fun formatHttpDriveError(action: String, code: Int, body: String): String {
        val parsedMsg = try {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Exception) {
            ""
        }
        val detail = parsedMsg.ifBlank { body.take(180) }
        return if (code == 403 || detail.lowercase().contains("access_denied") || detail.lowercase().contains("drive api")) {
            "Drive $action Error 403 (access_denied): Google Cloud Console में Google Drive API चालू करें और OAuth Consent Screen (Test Users में अपना Gmail / drive.file scope) जाँचें।"
        } else {
            "Drive $action HTTP $code: $detail"
        }
    }

    fun serializeBackup(payload: AttendanceBackupPayload): String = backupAdapter.toJson(payload)

    fun deserializeBackup(json: String): Result<AttendanceBackupPayload> {
        return try {
            val payload = backupAdapter.fromJson(json)
                ?: return Result.failure(IllegalArgumentException("अमान्य JSON फ़ाइल।"))
            if (!AttendanceCalculations.isValidBackup(payload)) {
                return Result.failure(IllegalArgumentException("बैकअप डेटा अमान्य है।"))
            }
            Result.success(payload)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val BACKUP_FILE_NAME = "AttendanceCard_3M_Backup.json"
    }
}
