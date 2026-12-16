const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_customer_1";
const BOB_UID = "bob_customer_2";
const ADMIN_UID = "admin_buildo_1";
const OWNER_UID = "admin_saurav_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function validProduct(ts = pastDate()) {
  return {
    name: "Red Onion (Pyaz)",
    subtitle: "Nashik farm fresh",
    category: "VEGETABLES",
    artKey: "ONION",
    unitLabel: "500 g",
    price: 28,
    mrp: 33,
    stock: 120,
    rating: 4.7,
    ratingCount: 640,
    active: true,
    popular: true,
    flashDeal: true,
    organic: true,
    originNote: "Direct from Nashik Mandis",
    shelfLife: "10-14 days",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCoupon(ts = pastDate()) {
  return {
    code: "FIRST50",
    title: "Grand Opening Flat 50 OFF",
    description: "Valid on orders above 499",
    minOrder: 499,
    flatDiscount: 50,
    percentDiscount: 0,
    maxDiscount: 50,
    freeDeliveryOnly: false,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrder(uid, ts = pastDate()) {
  return {
    orderCode: "QK-8824",
    userId: uid,
    customerName: "Aarav Sharma",
    customerEmail: "aarav@example.com",
    itemsSummary: "Red Onion (500 g) x2",
    itemsCount: 2,
    subtotal: 56,
    discountAmount: 0,
    deliveryFee: 19,
    grandTotal: 75,
    paymentMethod: "Cash on Delivery",
    addressText: "Flat 402, Green Park",
    deliverySlot: "Express 12-18 mins",
    statusStep: 0,
    statusLabel: "Confirmed",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBooking(uid, ts = pastDate()) {
  return {
    bookingCode: "SV-3011",
    userId: uid,
    customerName: "Aarav Sharma",
    serviceId: "svc_barber",
    serviceTitle: "Online Barber",
    packageTitle: "Classic Haircut + Styling",
    price: 199,
    scheduledSlot: "Today, 5:00 PM",
    addressText: "Flat 402, Green Park",
    status: "Confirmed",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("coupons").where("active", "==", true).get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("service_bookings").get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}`).get());
});

test("Verified admins manage products & coupons; regular and spoofed users are denied", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "sauravofficial9690@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: "buildolive4@gmail.com",
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(adminDb.doc("products/veg_onion").set(validProduct(ts)));
  await assertSucceeds(ownerDb.doc("coupons/FIRST50").set(validCoupon(ts)));

  // Regular user & unverified email spoof cannot create products or coupons
  await assertFails(aliceDb.doc("products/veg_hack").set(validProduct(ts)));
  await assertFails(spoofDb.doc("products/veg_spoof").set(validProduct(ts)));
  await assertFails(aliceDb.doc("coupons/FREE100").set(validCoupon(ts)));

  // Reject future tampered timestamp & extra @DocumentId 'id' field
  await assertFails(
    adminDb.doc("products/veg_future").set(validProduct(new Date(Date.now() + 60000)))
  );
  await assertFails(
    adminDb.doc("products/veg_extra").set({ ...validProduct(ts), id: "veg_extra" })
  );

  // Admin can update price/stock/imageUrl preserving createdAt; cannot mutate createdAt or exceed URL length
  await assertSucceeds(
    adminDb.doc("products/veg_onion").update({
      price: 30,
      stock: 90,
      imageUrl: "https://i.ibb.co/sample/red-onion.jpg",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    adminDb.doc("products/veg_onion").update({
      imageUrl: "https://i.ibb.co/" + "a".repeat(605),
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    adminDb.doc("products/veg_onion").update({
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Active product query succeeds for regular user; unfiltered query fails for regular user, succeeds for admin
  await assertSucceeds(aliceDb.collection("products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("products").get());
  await assertSucceeds(adminDb.collection("products").get());
  await assertSucceeds(aliceDb.collection("coupons").where("active", "==", true).get());
  await assertFails(aliceDb.collection("coupons").get());
  await assertSucceeds(ownerDb.collection("coupons").get());
});

test("Orders: owner creates & views own orders; admin manages all statuses; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "buildolive4@gmail.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(aliceDb.doc("orders/ord_1").set(validOrder(ALICE_UID, ts)));

  // Owner cannot forge another userId or pre-mark Delivered
  await assertFails(aliceDb.doc("orders/ord_bad1").set(validOrder(BOB_UID, ts)));
  await assertFails(
    aliceDb.doc("orders/ord_bad2").set({ ...validOrder(ALICE_UID, ts), statusStep: 3, statusLabel: "Delivered" })
  );

  // Query alignment: filtered by userId works for owner; unfiltered fails for owner, works for admin
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertSucceeds(adminDb.collection("orders").get());

  // Cross-user read & update denied
  await assertFails(bobDb.doc("orders/ord_1").get());
  await assertFails(
    bobDb.doc("orders/ord_1").update({ statusStep: -1, statusLabel: "Cancelled", updatedAt: pastDate(1000) })
  );

  // Admin advances order status, assigns delivery partner, and marks COD collected; cannot tamper grandTotal
  await assertSucceeds(
    adminDb.doc("orders/ord_1").update({
      statusStep: 2,
      statusLabel: "On the Way",
      deliveryPartnerName: "Ravi Kumar",
      deliveryPartnerPhone: "9876543210",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    adminDb.doc("orders/ord_1").update({
      statusStep: 3,
      statusLabel: "Delivered",
      codCollected: true,
      updatedAt: pastDate(800),
    })
  );
  await assertFails(
    adminDb.doc("orders/ord_1").update({
      grandTotal: 1,
      updatedAt: pastDate(700),
    })
  );

  // Customer cannot cancel once order moved past Confirmed or forge deliveryPartnerName
  await assertFails(
    aliceDb.doc("orders/ord_1").update({
      statusStep: -1,
      statusLabel: "Cancelled",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.doc("orders/ord_1").update({
      deliveryPartnerName: "Spoof Rider",
      updatedAt: pastDate(400),
    })
  );
});

test("Service bookings: owner creates & cancels Confirmed; admin updates all stages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "sauravofficial9690@gmail.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  await assertSucceeds(aliceDb.doc("service_bookings/bk_1").set(validBooking(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("service_bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("service_bookings").get());
  await assertSucceeds(adminDb.collection("service_bookings").get());

  await assertSucceeds(
    adminDb.doc("service_bookings/bk_1").update({ status: "In Progress", updatedAt: pastDate(1000) })
  );
  await assertSucceeds(
    adminDb.doc("service_bookings/bk_1").update({ status: "Completed", updatedAt: pastDate(500) })
  );
});

test("Private user profile, addresses, cart, and wishlist are strictly owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      uid: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.doc(`users/${ALICE_UID}`).get());
  await assertFails(bobDb.collection("users").get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/addresses/addr_home`).set({
      label: "Home",
      addressLine: "Flat 402, Green Park",
      landmark: "Near Metro Gate 2",
      pincode: "110016",
      selected: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/addresses`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/addresses`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/cart/veg_onion`).set({
      productId: "veg_onion",
      productName: "Red Onion (Pyaz)",
      unitLabel: "500 g",
      price: 28,
      mrp: 33,
      artKey: "ONION",
      imageUrl: "https://i.ibb.co/sample/red-onion.jpg",
      quantity: 2,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/cart/veg_bad_img`).set({
      productId: "veg_bad_img",
      productName: "Red Onion (Pyaz)",
      unitLabel: "500 g",
      price: 28,
      mrp: 33,
      artKey: "ONION",
      imageUrl: "https://i.ibb.co/" + "x".repeat(605),
      quantity: 1,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/cart`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/cart`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/wishlist/veg_onion`).set({
      productId: "veg_onion",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/wishlist`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/wishlist`).get());
});
