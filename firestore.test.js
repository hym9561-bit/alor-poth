const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";
const ADMIN_UID = "admin_user_1";
const ADMIN_EMAIL = "hym9561@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated users cannot read or write profiles or catalog", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("mediaItems").where("published", "==", true).get());
  await assertFails(unauthDb.collection("duas").where("published", "==", true).get());
});

test("Owner can create and update own profile; cannot escalate role or read other profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "আয়েশা",
      email: "alice@example.com",
      language: "bn",
      themeMode: "light",
      quizPoints: 0,
      quizPlayed: 0,
      azanAlertsEnabled: true,
      role: "user",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "en",
      quizPoints: 30,
      quizPlayed: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      id: ALICE_UID,
      userId: ALICE_UID,
      displayName: "Ghost",
      email: "alice@example.com",
      language: "bn",
      themeMode: "light",
      quizPoints: 0,
      quizPlayed: 0,
      azanAlertsEnabled: true,
      role: "user",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner manages private favorites, playlists, and quizScores with isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("fav_1").set({
      userId: ALICE_UID,
      itemId: "surah_1",
      itemType: "surah",
      title: "সূরা আল-ফাতিহা",
      subtitle: "মিশারি রশিদ আল-আফাসি",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("playlists").doc("pl_1").set({
      userId: ALICE_UID,
      name: "সকালের গজল",
      itemIds: ["gojol_1"],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizScores").doc("qs_1").set({
      userId: ALICE_UID,
      category: "কুরআন ও হাদিস",
      score: 4,
      totalQuestions: 5,
      createdAt: now,
    })
  );
});

test("Only verified admin can write mediaItems, duas, hadiths, and categories", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const userDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 2000);

  const mediaPayload = {
    title: "তালাআল বাদরু আলাইনা",
    subtitle: "জনপ্রিয় আরবি নাশিদ",
    category: "আরবি নাশিদ",
    mediaType: "nasheed",
    artistOrSpeaker: "মিশারি আল-আফাসি",
    mediaUrl: "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3",
    featured: true,
    published: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(spoofDb.collection("mediaItems").doc("m_1").set({ ...mediaPayload, createdBy: "spoof_uid" }));
  await assertFails(userDb.collection("mediaItems").doc("m_1").set({ ...mediaPayload, createdBy: ALICE_UID }));
  await assertSucceeds(adminDb.collection("mediaItems").doc("m_1").set(mediaPayload));

  // Authenticated users can query published == true, cannot run unfiltered list
  await assertSucceeds(userDb.collection("mediaItems").where("published", "==", true).get());
  await assertFails(userDb.collection("mediaItems").get());
  // Admin can query unfiltered list
  await assertSucceeds(adminDb.collection("mediaItems").get());

  // Partial update by admin succeeds; user update fails
  await assertSucceeds(adminDb.collection("mediaItems").doc("m_1").update({
    title: "তালাআল বাদরু আলাইনা (আপডেট)",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(userDb.collection("mediaItems").doc("m_1").update({
    title: "Hacked",
    updatedAt: new Date(Date.now() - 1000),
  }));
});
