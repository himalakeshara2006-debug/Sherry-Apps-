const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_jahuta_123";
const BOB_UID = "bob_jahuta_456";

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

test("Unauthenticated user cannot read or write users or communityPosts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("communityPosts").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      role: "AUDIENCE",
      bio: "",
      favoriteSongIds: [],
      favoriteDramaIds: [],
      followedArtistIds: [],
      followedGroupIds: [],
      interestedEventIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner can create, read, and partially update without ghost fields or id poisoning", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Wimalarathna Perera",
      role: "PERFORMER",
      bio: "Traditional Wayamba Jahuta vocalist",
      favoriteSongIds: [],
      favoriteDramaIds: [],
      followedArtistIds: [],
      followedGroupIds: [],
      interestedEventIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update mirroring Kotlin UserRepository (favorites + bio)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Master of Saraswathi Pooja Geetha",
      favoriteSongIds: ["song_saraswathi_pooja"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      id: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("UserProfile: cross-user read and write are denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const t = new Date(Date.now() - 10000);
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      role: "AUDIENCE",
      bio: "",
      favoriteSongIds: [],
      favoriteDramaIds: [],
      followedArtistIds: [],
      followedGroupIds: [],
      interestedEventIds: [],
      createdAt: t,
      updatedAt: t,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("CommunityPost: public filtered query succeeds, unfiltered query fails, like & comment work safely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates a post
  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorRole: "AUDIENCE",
      category: "HERITAGE",
      content: "Attended an unforgettable overnight Jahuta performance in Wariyapola!",
      relatedTag: "Wariyapola Kala Sangamaya",
      visibility: "PUBLIC",
      likedByUids: [],
      likeCount: 0,
      commentCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bobDb.collection("communityPosts").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered query on top-level collection fails
  await assertFails(bobDb.collection("communityPosts").get());

  // Bob likes Alice's post
  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").update({
      likedByUids: [BOB_UID],
      likeCount: 1,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob cannot spoof likeCount mismatch
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      likedByUids: [BOB_UID],
      likeCount: 99,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob cannot edit Alice's post content
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      content: "Edited by Bob",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob comments on Alice's post and increments commentCount
  await assertSucceeds(
    bobDb
      .collection("communityPosts")
      .doc("post_1")
      .collection("comments")
      .doc("comment_1")
      .set({
        postId: "post_1",
        authorId: BOB_UID,
        authorName: "Bob",
        text: "Saraswathi Pooja opening was magical!",
        visibility: "PUBLIC",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").update({
      commentCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered comment query succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb
      .collection("communityPosts")
      .doc("post_1")
      .collection("comments")
      .where("visibility", "==", "PUBLIC")
      .get()
  );
  await assertFails(
    aliceDb.collection("communityPosts").doc("post_1").collection("comments").get()
  );

  // Bob cannot delete Alice's post; Alice can
  await assertFails(bobDb.collection("communityPosts").doc("post_1").delete());
  await assertSucceeds(aliceDb.collection("communityPosts").doc("post_1").delete());
});

test("DramaGroup: owner creates/updates page, artists, and media items; non-owners can read PUBLIC but cannot mutate", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Unauthenticated blocked
  await assertFails(
    unauthDb.collection("dramaGroups").where("visibility", "==", "PUBLIC").get()
  );

  // Alice creates a drama group page (omitting optional fields cleanly)
  await assertSucceeds(
    aliceDb.collection("dramaGroups").doc("group_alice").set({
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      groupName: "Saraswathi Geetha Natya Sangamaya",
      province: "Wayamba - Kurunegala",
      description: "Traditional overnight dialogue & mudra theatre troupe.",
      artistCount: 24,
      directorName: "Panadaragama Wimalarathna",
      directorPhone: "+94 77 123 4567",
      bookingContactName: "M.B. Herath",
      bookingContactPhone: "+94 71 987 6543",
      pastPerformances: ["2025 - Kurunegala Esala Stage", "2024 - Wariyapola Gala"],
      upcomingLocations: ["Nikaweratiya - Dec 22"],
      whatsappLink: "https://wa.me/94771234567",
      youtubeLink: "https://youtube.com/@jahuta",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered PUBLIC query succeeds for Bob; unfiltered fails
  await assertSucceeds(
    bobDb.collection("dramaGroups").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("dramaGroups").get());

  // Bob cannot update Alice's drama group
  await assertFails(
    bobDb.collection("dramaGroups").doc("group_alice").update({
      groupName: "Hijacked Group",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice updates her group safely
  await assertSucceeds(
    aliceDb.collection("dramaGroups").doc("group_alice").update({
      artistCount: 28,
      facebookLink: "https://facebook.com/jahuta",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice adds a Dialogue Artist under her group; Bob cannot
  await assertSucceeds(
    aliceDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("artists")
      .doc("art_1")
      .set({
        groupId: "group_alice",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        name: "H.A. Somasiri",
        roleCategory: "COMEDY",
        roleTitle: "විකට රංගන ශිල්පී",
        createdAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    bobDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("artists")
      .doc("art_2")
      .set({
        groupId: "group_alice",
        ownerId: BOB_UID,
        visibility: "PUBLIC",
        name: "Intruder",
        roleCategory: "DIALOGUE",
        roleTitle: "දෙබස් ශිල්පී",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  // Alice adds a Saraswathi Pooja YouTube video link; Bob can list PUBLIC media
  await assertSucceeds(
    aliceDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("mediaItems")
      .doc("media_1")
      .set({
        groupId: "group_alice",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        category: "SARASWATHI_POOJA",
        title: "Saraswathi Pooja Opening 2025",
        mediaUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        sourcePlatform: "YOUTUBE",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("mediaItems")
      .where("visibility", "==", "PUBLIC")
      .get()
  );
  await assertFails(
    bobDb.collection("dramaGroups").doc("group_alice").collection("mediaItems").get()
  );

  // Bob rates Alice's drama group and updates rating summary; invalid rating (>5) rejected
  await assertFails(
    bobDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("reviews")
      .doc(BOB_UID)
      .set({
        targetType: "DRAMA_GROUP",
        targetId: "group_alice",
        authorId: BOB_UID,
        authorName: "Bob",
        rating: 6,
        comment: "Invalid rating",
        visibility: "PUBLIC",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb
      .collection("dramaGroups")
      .doc("group_alice")
      .collection("reviews")
      .doc(BOB_UID)
      .set({
        targetType: "DRAMA_GROUP",
        targetId: "group_alice",
        authorId: BOB_UID,
        authorName: "Bob",
        rating: 5,
        comment: "Magnificent Saraswathi Pooja performance!",
        visibility: "PUBLIC",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb.collection("dramaGroups").doc("group_alice").update({
      ratingTotal: 5,
      ratingCount: 1,
      ratingAverage: 5.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Artists & CatalogReviews: artist self-registration, media links, and ratings/comments enforce ownership and public reads", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertFails(unauthDb.collection("artists").where("visibility", "==", "PUBLIC").get());

  // Alice creates her Artist profile
  await assertSucceeds(
    aliceDb.collection("artists").doc("artist_alice").set({
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      name: "K.M. Bandara",
      artistType: "DIALOGUE",
      roleTitle: "දෙබස් කථන ශිල්පී",
      district: "Kurunegala",
      contactPhone: "+94 77 555 1122",
      bio: "Experienced dialogue & dramatic narrator in Wayamba Jahuta stages.",
      whatsappLink: "0775551122",
      youtubeLink: "https://youtube.com/@kmbandara",
      ratingTotal: 0,
      ratingCount: 0,
      ratingAverage: 0.0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("artists").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("artists").get());

  // Bob cannot hijack Alice's artist profile fields
  await assertFails(
    bobDb.collection("artists").doc("artist_alice").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice adds a social video preview link; Bob cannot add to Alice's media
  await assertSucceeds(
    aliceDb
      .collection("artists")
      .doc("artist_alice")
      .collection("mediaItems")
      .doc("vid_1")
      .set({
        artistId: "artist_alice",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        mediaType: "VIDEO",
        title: "Raja Sabha Dialogue Performance",
        mediaUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        sourcePlatform: "YOUTUBE",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertFails(
    bobDb
      .collection("artists")
      .doc("artist_alice")
      .collection("mediaItems")
      .doc("vid_2")
      .set({
        artistId: "artist_alice",
        ownerId: BOB_UID,
        visibility: "PUBLIC",
        mediaType: "VIDEO",
        title: "Spam",
        mediaUrl: "https://youtube.com/watch?v=123",
        sourcePlatform: "YOUTUBE",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  // Bob rates & comments on Alice's artist profile
  await assertSucceeds(
    bobDb
      .collection("artists")
      .doc("artist_alice")
      .collection("reviews")
      .doc(BOB_UID)
      .set({
        targetType: "ARTIST",
        targetId: "artist_alice",
        authorId: BOB_UID,
        authorName: "Bob",
        rating: 4,
        comment: "Powerful voice projection!",
        visibility: "PUBLIC",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    bobDb.collection("artists").doc("artist_alice").update({
      ratingTotal: 4,
      ratingCount: 1,
      ratingAverage: 4.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Catalog review for sample group works and blocks cross-user delete
  const sampleRevId = `DRAMA_GROUP_group_wariyapola_${BOB_UID}`;
  await assertSucceeds(
    bobDb.collection("catalogReviews").doc(sampleRevId).set({
      targetType: "DRAMA_GROUP",
      targetId: "group_wariyapola",
      authorId: BOB_UID,
      authorName: "Bob",
      rating: 5,
      comment: "Classic heritage troupe!",
      visibility: "PUBLIC",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("catalogReviews").doc(sampleRevId).delete());
});

test("DramaGroup Next Show, Posters, MP3 chunks & dramaGroupFeed enforce ownership and limits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("dramaGroups").doc("group_show").set({
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      groupName: "Wariyapola Kala Sangamaya",
      province: "Wayamba",
      description: "Night stage drama troupe",
      artistCount: 20,
      directorName: "Sirisena",
      directorPhone: "0771112222",
      bookingContactName: "Sirisena",
      bookingContactPhone: "0771112222",
      pastPerformances: [],
      upcomingLocations: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice schedules Next Show
  await assertSucceeds(
    aliceDb.collection("dramaGroups").doc("group_show").update({
      nextShowTown: "Kurunegala",
      nextShowVillage: "Wariyapola",
      nextShowDate: "2026-12-01",
      nextShowTime: "8:30 PM",
      nextShowUpdatedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot hijack Next Show
  await assertFails(
    bobDb.collection("dramaGroups").doc("group_show").update({
      nextShowTown: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice adds an MP3 media item + chunk + mirrors to dramaGroupFeed
  await assertSucceeds(
    aliceDb
      .collection("dramaGroups")
      .doc("group_show")
      .collection("mediaItems")
      .doc("mp3_1")
      .set({
        groupId: "group_show",
        groupName: "Wariyapola Kala Sangamaya",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        category: "MP3_AUDIO",
        title: "Saraswathi Geethaya MP3",
        mediaUrl: "chunked://group/group_show/mp3_1",
        sourcePlatform: "MP3",
        chunkCount: 1,
        mimeType: "audio/mpeg",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("dramaGroups")
      .doc("group_show")
      .collection("mediaItems")
      .doc("mp3_1")
      .collection("chunks")
      .doc("0")
      .set({
        parentId: "mp3_1",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        chunkIndex: 0,
        dataChunk: "SUQzAwAAAA==",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("dramaGroupFeed").doc("mp3_1").set({
      groupId: "group_show",
      groupName: "Wariyapola Kala Sangamaya",
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      category: "MP3_AUDIO",
      title: "Saraswathi Geethaya MP3",
      mediaUrl: "chunked://group/group_show/mp3_1",
      sourcePlatform: "MP3",
      chunkCount: 1,
      mimeType: "audio/mpeg",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can list Home dramaGroupFeed & chunks; cannot spoof feed post for Alice's group
  await assertSucceeds(
    bobDb.collection("dramaGroupFeed").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    bobDb.collection("dramaGroupFeed").doc("spoof_1").set({
      groupId: "group_show",
      groupName: "Wariyapola Kala Sangamaya",
      ownerId: BOB_UID,
      visibility: "PUBLIC",
      category: "POSTERS",
      title: "Fake Poster",
      mediaUrl: "https://example.com/poster.png",
      sourcePlatform: "IMAGE",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("SoundProviders: owner creates/updates listing & equipment photos; non-owner reads and rates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("soundProviders").doc("sound_1").set({
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      companyName: "Lanka Audio & Stage Lights",
      province: "Wayamba - Kurunegala",
      equipmentTypes: ["Line Array", "Subwoofer", "Wireless Mics"],
      equipmentDetails: "12kW JBL Line Array with 8 Shure wireless mics & Midas mixer.",
      transportFee: "Rs. 15,000 (Within Kurunegala)",
      dailyRate: "Rs. 45,000 / night",
      contactPhone: "+94 77 222 3344",
      ratingTotal: 0,
      ratingCount: 0,
      ratingAverage: 0.0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    bobDb.collection("soundProviders").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("soundProviders").get());

  // Bob cannot edit Alice's sound rates
  await assertFails(
    bobDb.collection("soundProviders").doc("sound_1").update({
      dailyRate: "Rs. 100",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice adds an equipment photo
  await assertSucceeds(
    aliceDb
      .collection("soundProviders")
      .doc("sound_1")
      .collection("photos")
      .doc("eq_1")
      .set({
        providerId: "sound_1",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        title: "JBL Rig Setup",
        photoUrl: "data:image/jpeg;base64,/9j/4AAQ",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  // Bob rates sound provider
  await assertSucceeds(
    bobDb
      .collection("soundProviders")
      .doc("sound_1")
      .collection("reviews")
      .doc(BOB_UID)
      .set({
        targetType: "SOUND_PROVIDER",
        targetId: "sound_1",
        authorId: BOB_UID,
        authorName: "Bob",
        rating: 5,
        comment: "Crystal clear stage sound!",
        visibility: "PUBLIC",
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("MediaShowcase: signed-in users upload HD Photos & <=20s Videos with <=30-char description", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Reject >30 char description
  await assertFails(
    aliceDb.collection("mediaShowcase").doc("vid_too_long_desc").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      visibility: "PUBLIC",
      mediaType: "HD_PHOTO",
      title: "Stage Lighting",
      description: "This description is definitely longer than thirty characters!",
      durationSeconds: 0,
      previewData: "data:image/jpeg;base64,/9j/4AAQ",
      chunkCount: 0,
      mimeType: "image/jpeg",
      createdAt: now,
    })
  );

  // Reject >30s video duration
  await assertFails(
    aliceDb.collection("mediaShowcase").doc("vid_too_long_time").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      visibility: "PUBLIC",
      mediaType: "VIDEO_20S",
      title: "Long Clip",
      description: "35s clip",
      durationSeconds: 35,
      previewData: "data:image/jpeg;base64,/9j/4AAQ",
      chunkCount: 1,
      mimeType: "video/mp4",
      createdAt: now,
    })
  );

  // Valid 30s video + chunk succeeds; hearts & comments succeed; only author can delete
  await assertSucceeds(
    aliceDb.collection("mediaShowcase").doc("vid_ok").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      visibility: "PUBLIC",
      mediaType: "VIDEO_20S",
      title: "Dholki Solo Intro",
      description: "Live stage beat 2026",
      durationSeconds: 30,
      previewData: "data:image/jpeg;base64,/9j/4AAQ",
      chunkCount: 1,
      mimeType: "video/mp4",
      localFileSizeBytes: 25000000,
      likedByUids: [],
      likeCount: 0,
      commentCount: 0,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("mediaShowcase")
      .doc("vid_ok")
      .collection("chunks")
      .doc("0")
      .set({
        parentId: "vid_ok",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        chunkIndex: 0,
        dataChunk: "AAAAFGZ0eXBtcDQy",
        createdAt: now,
      })
  );

  // Bob can heart (like) and comment on vid_ok
  await assertSucceeds(
    bobDb.collection("mediaShowcase").doc("vid_ok").update({
      likedByUids: [BOB_UID],
      likeCount: 1,
    })
  );
  // Spoofing likeCount mismatch fails
  await assertFails(
    bobDb.collection("mediaShowcase").doc("vid_ok").update({
      likedByUids: [BOB_UID],
      likeCount: 99,
    })
  );
  await assertSucceeds(
    bobDb
      .collection("mediaShowcase")
      .doc("vid_ok")
      .collection("comments")
      .doc("c1")
      .set({
        mediaId: "vid_ok",
        authorId: BOB_UID,
        authorName: "Bob",
        text: "Super performance!",
        visibility: "PUBLIC",
        createdAt: now,
      })
  );
  await assertSucceeds(
    bobDb.collection("mediaShowcase").doc("vid_ok").update({
      commentCount: 1,
    })
  );

  await assertSucceeds(
    bobDb.collection("mediaShowcase").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("mediaShowcase").doc("vid_ok").delete());
  await assertSucceeds(aliceDb.collection("mediaShowcase").doc("vid_ok").delete());

  // Showcase with authorPhotoUrl & authorGroupName succeeds
  await assertSucceeds(
    aliceDb.collection("mediaShowcase").doc("photo_attr").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorPhotoUrl: "https://example.com/alice.jpg",
      authorGroupName: "Ruhunu Kala Sangamaya",
      visibility: "PUBLIC",
      mediaType: "HD_PHOTO",
      title: "Stage Decor",
      description: "Opening lamp",
      durationSeconds: 0,
      previewData: "data:image/jpeg;base64,/9j/4AAQ",
      chunkCount: 0,
      mimeType: "image/jpeg",
      likedByUids: [],
      likeCount: 0,
      commentCount: 0,
      createdAt: now,
    })
  );
});

test("DramaGroupFeed: supports TIKTOK platform", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("dramaGroups").doc("group_tt").set({
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      groupName: "Wayamba TikTok Group",
      province: "Wayamba",
      description: "Folk troupe",
      artistCount: 10,
      directorName: "Alice",
      directorPhone: "0771112233",
      bookingContactName: "Alice",
      bookingContactPhone: "0771112233",
      pastPerformances: [],
      upcomingLocations: [],
      ratingTotal: 0,
      ratingCount: 0,
      ratingAverage: 0.0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("dramaGroups")
      .doc("group_tt")
      .collection("mediaItems")
      .doc("tt_1")
      .set({
        groupId: "group_tt",
        groupName: "Wayamba TikTok Group",
        ownerId: ALICE_UID,
        visibility: "PUBLIC",
        category: "DRAMA_SCENES",
        title: "TikTok Stage Clip",
        mediaUrl: "https://www.tiktok.com/@jahuta/video/123456",
        sourcePlatform: "TIKTOK",
        createdAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("dramaGroupFeed").doc("tt_1").set({
      groupId: "group_tt",
      groupName: "Wayamba TikTok Group",
      ownerId: ALICE_UID,
      visibility: "PUBLIC",
      category: "DRAMA_SCENES",
      title: "TikTok Stage Clip",
      mediaUrl: "https://www.tiktok.com/@jahuta/video/123456",
      sourcePlatform: "TIKTOK",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("PublicUsers: owner-only writes, authenticated public discovery", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("publicUsers").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Perera",
      role: "ORGANIZER",
      photoUrl: "https://example.com/alice.jpg",
      groupName: "Wariyapola Kala Sangamaya",
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can list public users with visibility == PUBLIC, but cannot write Alice's doc
  await assertSucceeds(
    bobDb.collection("publicUsers").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(
    bobDb.collection("publicUsers").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update her groupName
  await assertSucceeds(
    aliceDb.collection("publicUsers").doc(ALICE_UID).update({
      groupName: "Kurunegala Geetha Natya",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Chats & Messages: participant-only read/write, blocks 3rd-party snooping", async () => {
  const CHARLIE_UID = "charlie_uid";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const chatId = [ALICE_UID, BOB_UID].sort().join("_");

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participant1Id: ALICE_UID,
      participant1Name: "Alice",
      participant1Group: "Ruhunu Group",
      participant2Id: BOB_UID,
      participant2Name: "Bob",
      lastMessage: "",
      lastSenderId: "",
      lastMessageAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Participant queries succeed; 3rd party Charlie is denied
  await assertSucceeds(
    bobDb.collection("chats").where("participantIds", "array-contains", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("chats").doc(chatId).get());
  await assertFails(charlieDb.collection("chats").get());
  await assertFails(
    charlieDb.collection("chats").where("participantIds", "array-contains", BOB_UID).get()
  );

  // Bob sends a message in the chat
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").set({
      chatId: chatId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Ayubowan! Next show details?",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).update({
      lastMessage: "Ayubowan! Next show details?",
      lastSenderId: BOB_UID,
      lastMessageAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can read messages; Charlie cannot read or send messages
  await assertSucceeds(
    aliceDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .where("participantIds", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    charlieDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    charlieDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .where("participantIds", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    charlieDb.collection("chats").doc(chatId).collection("messages").doc("msg_2").set({
      chatId: chatId,
      participantIds: [ALICE_UID, BOB_UID],
      senderId: CHARLIE_UID,
      senderName: "Charlie",
      text: "Sneak in",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
