package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ActionHidePurple
import com.example.ui.theme.ActionReportTeal
import com.example.ui.theme.ActionWhatsAppGreen
import com.example.ui.theme.ActionWhatsAppInk
import com.example.ui.theme.BrandRose
import com.example.ui.theme.DrawerBlueBottom
import com.example.ui.theme.DrawerBlueTop
import com.example.ui.theme.DrawerHeadingBlue
import com.example.ui.theme.DrawerSectionBg
import com.example.ui.theme.DrawerSectionBorder
import com.example.ui.theme.SlateNavy

/**
 * Simplified Side Drawer focused exclusively on Card Controls raised buttons.
 * All account, worker, month, sync, backup, lock, social & reset settings live
 * under the circular profile avatar SettingsScreen.
 */
@Composable
fun SideDrawerContent(
    state: AttendanceUiState,
    onClose: () -> Unit,
    onToggleHideSection: () -> Unit,
    onToggleHideCalc: () -> Unit,
    onPrintPdf: () -> Unit,
    onOpenReport: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(276.dp)
            .background(
                Brush.verticalGradient(listOf(DrawerBlueTop, DrawerBlueBottom))
            )
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Drawer Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "📋 ${stringResource(R.string.sec_card_controls)}",
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold
            )
            RaisedIconBoxButton(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.cd_close_menu),
                bgColor = Color(0xFF3B82F6),
                visualSize = 32.dp,
                iconSize = 18.dp,
                onClick = onClose
            )
        }
        HorizontalDivider(thickness = 1.5.dp, color = BrandRose)

        Surface(
            color = DrawerSectionBg.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, DrawerSectionBorder),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "📋 ${stringResource(R.string.sec_card_controls)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DrawerHeadingBlue
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RaisedPillButton(
                        icon = if (state.profile.sectionHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        label = stringResource(if (state.profile.sectionHidden) R.string.btn_show_section else R.string.btn_hide_section),
                        bgColor = ActionHidePurple,
                        onClick = onToggleHideSection,
                        modifier = Modifier.weight(1f)
                    )
                    RaisedPillButton(
                        icon = if (state.profile.calcHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        label = stringResource(if (state.profile.calcHidden) R.string.btn_show_calc else R.string.btn_hide_calc),
                        bgColor = SlateNavy,
                        onClick = onToggleHideCalc,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RaisedPillButton(
                        icon = Icons.Default.Print,
                        label = stringResource(R.string.btn_print_pdf),
                        bgColor = BrandRose,
                        onClick = onPrintPdf,
                        modifier = Modifier.weight(1f).testTag("drawer_pdf_button")
                    )
                    RaisedPillButton(
                        icon = Icons.Default.BarChart,
                        label = stringResource(R.string.btn_all_report),
                        bgColor = ActionReportTeal,
                        onClick = onOpenReport,
                        modifier = Modifier.weight(1f).testTag("drawer_all_report_button")
                    )
                }

                RaisedPillButton(
                    icon = Icons.Default.Chat,
                    label = stringResource(R.string.btn_whatsapp_summary),
                    bgColor = ActionWhatsAppGreen,
                    contentColor = ActionWhatsAppInk,
                    onClick = onShareWhatsApp,
                    modifier = Modifier.fillMaxWidth().testTag("drawer_whatsapp_button")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Open all other settings by tapping the circular profile avatar at the top.",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        DeveloperCreditBadge(darkBackground = true)
    }
}
