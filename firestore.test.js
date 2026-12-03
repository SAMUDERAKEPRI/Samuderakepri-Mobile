import { createRequire } from "node:module";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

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

function buildValidProfile(uid, ts) {
  return {
    uid,
    displayName: "Pembaca Samudera Kepri",
    email: "pembaca@samuderakepri.co.id",
    isDarkTheme: false,
    fontSizeScale: 1.0,
    autoCacheOffline: true,
    notificationsEnabled: true,
    hasGelarFaktaAccess: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildValidBookmark(uid, articleId, ts) {
  return {
    articleId,
    userId: uid,
    title: "Temuan Keuangan Bintan TA 2025",
    excerpt: "Laporan Hasil Pemeriksaan BPK RI atas Pemkab Bintan.",
    category: "Investigasi",
    region: "Bintan",
    imageUrl: "https://www.samuderakepri.co.id/wp-content/uploads/2026/12/Ilustrasi.webp",
    articleUrl: "https://www.samuderakepri.co.id/?p=38925",
    author: "Redaksi Samudera Kepri",
    publishedLabel: "Terkini",
    publishedTimestamp: 1796222889000,
    readTimeMinutes: 7,
    isInvestigative: true,
    isExclusive: false,
    savedAt: ts,
  };
}

test("Unauthenticated user cannot read or write profiles or bookmarks", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );
});

test("Unverified email user cannot access profile or bookmarks", async () => {
  const unverifiedDb = testEnv
    .authenticatedContext(ALICE_UID, { email_verified: false, email: "alice@example.com" })
    .firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(
    unverifiedDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, ts))
  );
});

test("Verified owner can create, read, and partially update own profile", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email_verified: true, email: "alice@example.com" })
    .firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update of reading preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isDarkTheme: true,
      fontSizeScale: 1.2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-bounds fontSizeScale
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontSizeScale: 3.0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isDarkTheme: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Verified owner can create, list, and delete own bookmarks; cross-user denied", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email_verified: true, email: "alice@example.com" })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email_verified: true, email: "bob@example.com" })
    .firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, ts))
  );

  // Empty subcollection list succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );

  // Create bookmark
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .doc("wp-38925")
      .set(buildValidBookmark(ALICE_UID, "wp-38925", ts))
  );

  // List bookmarks after create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );

  // Bob cannot read or write Alice's profile or bookmarks
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .doc("wp-999")
      .set(buildValidBookmark(BOB_UID, "wp-999", ts))
  );

  // Delete bookmark
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("wp-38925").delete()
  );
});
