const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN_UID = "admin_uid_999";
const ADMIN_EMAIL = "kishannkishann14@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("awareness_tips").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("cyber_alerts").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("incident_reports").where("userId", "==", ALICE_UID).get()
  );
});

test("User profile registration, 5-char username uniqueness, and privilege escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 2000);

  // Valid username claim (exact 5 chars)
  await assertSucceeds(
    aliceDb.collection("usernames").doc("ali01").set({
      userId: ALICE_UID,
      createdAt: past,
    })
  );

  // Duplicate username claim fails
  await assertFails(
    bobDb.collection("usernames").doc("ali01").set({
      userId: BOB_UID,
      createdAt: past,
    })
  );

  // Invalid username length (!= 5 chars) fails
  await assertFails(
    bobDb.collection("usernames").doc("bob").set({
      userId: BOB_UID,
      createdAt: past,
    })
  );

  // Self-assigned ADMIN role fails for non-admin user
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Cyber",
      username: "ali01",
      email: "alice@example.com",
      mobile: "9876543210",
      role: "ADMIN",
      awarenessScore: 0,
      completedModules: [],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid USER profile creation succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Cyber",
      username: "ali01",
      email: "alice@example.com",
      mobile: "9876543210",
      role: "USER",
      awarenessScore: 10,
      completedModules: ["cyber_safety"],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user PII read and list fail for non-admin
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // User cannot escalate own role on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial update on allowed fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      awarenessScore: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Bootstrapped admin email spoof check and admin operations", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext(BOB_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 2000);

  // Spoofed unverified email rejected
  await assertFails(
    spoofedAdminDb.collection("cyber_alerts").doc("alert_1").set({
      title: "Fake Alert",
      description: "Should fail because email_verified is false",
      severity: "High",
      category: "UPI",
      published: true,
      publishedAt: past,
    })
  );

  // Real verified admin can publish alert, tip, guide, and quiz question
  await assertSucceeds(
    realAdminDb.collection("cyber_alerts").doc("alert_1").set({
      title: "UPI QR Fraud Spike",
      description: "Never scan a QR code or enter UPI PIN to receive money.",
      severity: "Critical",
      category: "UPI & Banking",
      published: true,
      publishedAt: past,
    })
  );

  await assertSucceeds(
    realAdminDb.collection("awareness_tips").doc("tip_1").set({
      title: "Never Share OTP",
      description: "Banks never ask for OTP or UPI PIN over calls or SMS.",
      category: "Banking",
      priority: 1,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Regular user can query published tips/alerts, but unfiltered list query fails
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("cyber_alerts").where("published", "==", true).get()
  );
  await assertFails(aliceDb.collection("cyber_alerts").get());

  // Regular user cannot create or modify alerts
  await assertFails(
    aliceDb.collection("cyber_alerts").doc("alert_2").set({
      title: "User Alert",
      description: "Unauthorized alert write",
      severity: "Low",
      category: "General",
      published: true,
      publishedAt: past,
    })
  );
});

test("Quiz results and incident reports isolation & admin workflow", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const past = new Date(Date.now() - 2000);

  // Alice submits quiz result
  await assertSucceeds(
    aliceDb.collection("quiz_results").doc("res_1").set({
      userId: ALICE_UID,
      category: "All Modules",
      score: 9,
      totalQuestions: 10,
      percentage: 90,
      completedAt: past,
    })
  );

  // Scoped query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("quiz_results").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("quiz_results").get());

  // Alice submits incident report (omitting optional null fields, status = Submitted)
  await assertSucceeds(
    aliceDb.collection("incident_reports").doc("rep_1").set({
      referenceCode: "CYB-2026-1001",
      userId: ALICE_UID,
      incidentType: "UPI Payment Scam",
      description: "Received a fake cashback collect request on UPI app.",
      incidentDate: "2026-12-08",
      status: "Submitted",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read Alice's incident report
  await assertFails(bobDb.collection("incident_reports").doc("rep_1").get());

  // Alice cannot set status to Resolved herself
  await assertFails(
    aliceDb.collection("incident_reports").doc("rep_1").update({
      status: "Resolved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can update report status and add adminNotes
  await assertSucceeds(
    realAdminDb.collection("incident_reports").doc("rep_1").update({
      status: "Under Review",
      adminNotes: "Advised to report on cybercrime.gov.in and call 1930.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Once Under Review, Alice cannot mutate description
  await assertFails(
    aliceDb.collection("incident_reports").doc("rep_1").update({
      description: "Tampered description after review started.",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
