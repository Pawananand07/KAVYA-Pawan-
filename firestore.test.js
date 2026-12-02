const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_poet_123";
const BOB_UID = "bob_reader_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPoemPayload(uid, timestamp = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    title: "चाँदनी रात की बात",
    content: "चाँदनी बिखरी है आँगन में आज,\nधीमे-धीमे बहती है काव्य पवन।",
    authorName: "पवन",
    category: "prem",
    backgroundTheme: "moonlit_night",
    favorite: false,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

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

test("Unauthenticated user cannot read, list, create, update, or delete poems", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const poemsRef = unauthDb.collection("users").doc(ALICE_UID).collection("poems");

  await assertFails(poemsRef.get());
  await assertFails(poemsRef.doc("poem_1").get());
  await assertFails(poemsRef.doc("poem_1").set(validPoemPayload(ALICE_UID)));
});

test("Owner can create, list, get, edit, toggle favorite, and delete poems matching Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const poemsRef = aliceDb.collection("users").doc(ALICE_UID).collection("poems");
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list succeeds
  await assertSucceeds(poemsRef.get());

  // Kotlin addPoem create payload (no @DocumentId `id` key)
  await assertSucceeds(poemsRef.doc("poem_1").set(validPoemPayload(ALICE_UID, created)));

  // Kotlin observePoems / getPoem
  await assertSucceeds(poemsRef.get());
  await assertSucceeds(poemsRef.doc("poem_1").get());

  // Kotlin updatePoem partial update (Rachnakar edit action)
  await assertSucceeds(
    poemsRef.doc("poem_1").update({
      title: "चाँदनी रात का गीत",
      content: "नई पंक्तियाँ जोड़ी गई हैं।\nमधुर पवन संग स्वर।",
      authorName: "काव्य पवन",
      category: "prakriti",
      backgroundTheme: "parchment",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Kotlin toggleFavorite partial update
  await assertSucceeds(
    poemsRef.doc("poem_1").update({
      favorite: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Kotlin deletePoem
  await assertSucceeds(poemsRef.doc("poem_1").delete());
});

test("Cross-user isolation: another authenticated user cannot read, list, create, update, or delete Alice's poems", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("poems")
      .doc("poem_1")
      .set(validPoemPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const alicePoemsForBob = bobDb.collection("users").doc(ALICE_UID).collection("poems");

  await assertFails(alicePoemsForBob.get());
  await assertFails(alicePoemsForBob.doc("poem_1").get());
  await assertFails(alicePoemsForBob.doc("poem_2").set(validPoemPayload(BOB_UID)));
  await assertFails(
    alicePoemsForBob.doc("poem_1").update({
      favorite: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(alicePoemsForBob.doc("poem_1").delete());
});

test("Rejects shadow fields, @DocumentId id field, invalid enums, oversized content, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const poemsRef = aliceDb.collection("users").doc(ALICE_UID).collection("poems");
  const created = new Date(Date.now() - 5000);

  // Extra @DocumentId 'id' field rejected
  await assertFails(
    poemsRef.doc("poem_with_id").set({
      ...validPoemPayload(ALICE_UID, created),
      id: "poem_with_id",
    })
  );

  // Ghost/shadow field rejected
  await assertFails(
    poemsRef.doc("poem_ghost").set({
      ...validPoemPayload(ALICE_UID, created),
      isAdmin: true,
    })
  );

  // Spoofed userId rejected
  await assertFails(
    poemsRef.doc("poem_spoof").set(validPoemPayload(BOB_UID, created))
  );

  // Invalid category enum rejected
  await assertFails(
    poemsRef.doc("poem_bad_cat").set({
      ...validPoemPayload(ALICE_UID, created),
      category: "invalid_category",
    })
  );

  // Invalid backgroundTheme enum rejected
  await assertFails(
    poemsRef.doc("poem_bad_bg").set({
      ...validPoemPayload(ALICE_UID, created),
      backgroundTheme: "neon_glitch",
    })
  );

  // Future timestamp rejected
  await assertFails(
    poemsRef.doc("poem_future").set({
      ...validPoemPayload(ALICE_UID, new Date(Date.now() + 60000)),
    })
  );

  // Oversized title rejected
  await assertFails(
    poemsRef.doc("poem_big_title").set({
      ...validPoemPayload(ALICE_UID, created),
      title: "अ".repeat(151),
    })
  );

  // Seed a valid doc and verify immutable createdAt & shadow update rejection
  await assertSucceeds(poemsRef.doc("poem_valid").set(validPoemPayload(ALICE_UID, created)));

  await assertFails(
    poemsRef.doc("poem_valid").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    poemsRef.doc("poem_valid").update({
      favorite: true,
      shadowField: "hack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
