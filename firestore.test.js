const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_1";
const BOB_UID = "bob_viewer_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCreationPayload(creatorId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    creatorId,
    creatorName: "Aria Studio",
    visibility: "public",
    itemType: "THEME",
    name: "Sunset Velvet",
    description: "Warm coral and dark slate minimalist theme.",
    colorCategory: "RED",
    styleCategory: "AESTHETIC",
    artPreset: "CRIMSON_DUNES",
    accentColorHex: 0xFFE94057,
    bgColorHex: 0xFF1A0D10,
    darkPalette: true,
    iconRadiusDp: 16,
    fontLanguage: "ENGLISH",
    fontResKey: "playfair_display",
    fontSampleText: "The quick brown fox",
    downloadsCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated users cannot read or write users or public_creations", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("public_creations").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("public_creations").doc("c1").set(validCreationPayload(ALICE_UID)));
});

test("User profile: owner CRUD succeeds, cross-user and shadow fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aria",
      avatarIndex: 2,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Aria Studio",
      avatarIndex: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & cross-user access
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: now }));
});

test("Creator Studio: publish, public feed query, download increment, and creator-only edit/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Creator Alice publishes a public creation
  await assertSucceeds(
    aliceDb.collection("public_creations").doc("pub_theme_1").set(validCreationPayload(ALICE_UID))
  );

  // Reject publishing with redundant @DocumentId `id` key or tampered creatorId
  await assertFails(
    aliceDb.collection("public_creations").doc("pub_theme_bad_id").set(
      validCreationPayload(ALICE_UID, { id: "pub_theme_bad_id" })
    )
  );
  await assertFails(
    bobDb.collection("public_creations").doc("pub_spoof").set(validCreationPayload(ALICE_UID))
  );

  // Bob can query public feed WITH visibility filter, but unfiltered query fails
  await assertSucceeds(
    bobDb.collection("public_creations").where("visibility", "==", "public").get()
  );
  await assertFails(bobDb.collection("public_creations").get());

  // Bob can increment downloadsCount by +1, but not +5 or edit name
  await assertSucceeds(
    bobDb.collection("public_creations").doc("pub_theme_1").update({
      downloadsCount: 1,
    })
  );
  await assertFails(
    bobDb.collection("public_creations").doc("pub_theme_1").update({
      downloadsCount: 6,
    })
  );
  await assertFails(
    bobDb.collection("public_creations").doc("pub_theme_1").update({
      name: "Stolen Theme",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can edit and delete her own creation; Bob cannot delete it
  await assertSucceeds(
    aliceDb.collection("public_creations").doc("pub_theme_1").update({
      name: "Sunset Velvet Pro",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("public_creations").doc("pub_theme_1").delete());
  await assertSucceeds(aliceDb.collection("public_creations").doc("pub_theme_1").delete());
});

test("Validation bounds: reject future timestamps and invalid enums", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("public_creations").doc("future_ts").set(
      validCreationPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
  await assertFails(
    aliceDb.collection("public_creations").doc("bad_color").set(
      validCreationPayload(ALICE_UID, { colorCategory: "INVALID" })
    )
  );
});
