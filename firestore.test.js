const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    companyName: "Vishvakarma Pekars",
    companyAddr: "Ganeshpuri Bhiluda 314031",
    authSign: "KG",
    workerSignLabel: "Worker Signature",
    authSignLabel: "Authorized Signature",
    selectedWorkerId: "w1",
    selectedMonth: "2026-12",
    sectionHidden: false,
    calcHidden: false,
    driveAutoBackup: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWorkerPayload(uid, ts) {
  return {
    userId: uid,
    name: "Gauri shankar katara",
    card: "10",
    address: "Ganeshpuri Bhiluda",
    sortOrder: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRecordPayload(uid, workerId, month, ts) {
  return {
    userId: uid,
    workerId,
    month,
    rate: 400,
    otRate: 50,
    useCustomOtRate: false,
    workerSign: "@KG shankar",
    days: {
      "1": { st: "A", at: "0", upad: "", sign: "" },
      "2": { st: "P", at: "1", upad: "", sign: "" },
      "6": { st: "P", at: "2", upad: "500", sign: "" },
    },
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/workers`).get());
  await assertFails(
    unauthDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .set(validProfilePayload(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb
      .collection(`users/${ALICE_UID}/records`)
      .doc("w1_2026-12")
      .set(validRecordPayload(ALICE_UID, "w1", "2026-12", ts))
  );
});

test("Authenticated owner: valid company profile create, partial update & Drive fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update including Drive metadata
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .update({
        companyName: "Vishvakarma Pekars Updated",
        driveLastBackupAt: "20 Dec, 01:20 PM",
        driveFileId: "drive_abc123",
        updatedAt: updated,
      })
  );

  // Reject ghost field
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .update({
        isAdmin: true,
        updatedAt: updated,
      })
  );

  // Reject immutable createdAt change
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .update({
        createdAt: updated,
        updatedAt: updated,
      })
  );

  // Reject invalid month format
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/profile`)
      .doc("company")
      .update({
        selectedMonth: "2026/12",
        updatedAt: updated,
      })
  );
});

test("Authenticated owner: valid worker create, update, list & @DocumentId safety", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty list query must succeed (does not reference existing())
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/workers`).get());

  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/workers`)
      .doc("w1")
      .set(validWorkerPayload(ALICE_UID, created))
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/workers`)
      .doc("w1")
      .update({
        name: "Bhavesh katara",
        card: "40",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject storing `@DocumentId` 'id' field in payload
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/workers`)
      .doc("w2")
      .set({
        id: "w2",
        ...validWorkerPayload(ALICE_UID, created),
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/workers`)
      .doc("w3")
      .set(validWorkerPayload(ALICE_UID, new Date(Date.now() + 120000)))
  );
});

test("Authenticated owner: attendance record create, partial update & immutable workerId/month", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/records`).get());

  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/records`)
      .doc("w1_2026-12")
      .set(validRecordPayload(ALICE_UID, "w1", "2026-12", created))
  );

  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/records`)
      .doc("w1_2026-12")
      .update({
        rate: 500,
        otRate: 70,
        useCustomOtRate: true,
        days: {
          "2": { st: "P", at: "3", upad: "200", sign: "OK" },
        },
        updatedAt: updated,
      })
  );

  // Reject changing immutable month
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/records`)
      .doc("w1_2026-12")
      .update({
        month: "2026-11",
        updatedAt: updated,
      })
  );

  // Reject negative rate
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/records`)
      .doc("w1_2026-12")
      .update({
        rate: -50,
        updatedAt: updated,
      })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's data", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection(`users/${ALICE_UID}/profile`).doc("company").set(validProfilePayload(ALICE_UID, ts));
    await db.collection(`users/${ALICE_UID}/workers`).doc("w1").set(validWorkerPayload(ALICE_UID, ts));
    await db.collection(`users/${ALICE_UID}/records`).doc("w1_2026-12").set(validRecordPayload(ALICE_UID, "w1", "2026-12", ts));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/profile`).doc("company").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/workers`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/records`).get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/workers`).doc("w1").update({ name: "Hijacked", updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/records`).doc("w1_2026-12").delete()
  );
});
