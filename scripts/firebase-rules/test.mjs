import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { initializeTestEnvironment, assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { collection, deleteDoc, doc, getDoc, getDocs, setDoc, updateDoc, writeBatch } from "firebase/firestore";

const rules = await readFile("firebase/firestore.rules", "utf8");
const env = await initializeTestEnvironment({
  projectId: "demo-sonavia-profile",
  firestore: { host: "127.0.0.1", port: 8080, rules },
});
const showNone = { streak: false, minutes: false, topSongs: false, topArtists: false };
const makeProfile = (username, isPublic = false) => ({
  displayName: "Pendengar Uji", username, avatarStyle: 0, coverStyle: 3,
  joinedAt: 1796083200000, public: isPublic, show: { ...showNone },
});
async function createProfile(db, uid, username, isPublic = false) {
  const batch = writeBatch(db);
  batch.set(doc(db, "usernames", username), { uid });
  batch.set(doc(db, "profiles", uid), makeProfile(username, isPublic));
  await batch.commit();
}
async function check(label, fn) {
  await fn();
  console.log("PASS " + label);
}
try {
  const alice = env.authenticatedContext("alice").firestore();
  const bob = env.authenticatedContext("bob").firestore();
  const carol = env.authenticatedContext("carol").firestore();
  const anonymous = env.unauthenticatedContext().firestore();

  await check("pemilik membuat reservasi username dan profil secara atomik", async () => {
    await createProfile(alice, "alice", "alice_01");
  });
  await check("pemilik membaca profil privatnya", async () => {
    await assertSucceeds(getDoc(doc(alice, "profiles", "alice")));
  });
  await check("pengguna lain tidak dapat membaca profil privat", async () => {
    await assertFails(getDoc(doc(bob, "profiles", "alice")));
  });
  await check("username hanya dapat di-get pengguna masuk dan tidak dapat di-list", async () => {
    await assertSucceeds(getDoc(doc(bob, "usernames", "alice_01")));
    await assertFails(getDoc(doc(anonymous, "usernames", "alice_01")));
    await assertFails(getDocs(collection(alice, "usernames")));
  });
  await check("profil publik dapat dibaca pengguna lain, tetapi koleksinya tidak dapat di-list", async () => {
    await updateDoc(doc(alice, "profiles", "alice"), { public: true });
    await assertSucceeds(getDoc(doc(bob, "profiles", "alice")));
    await assertFails(getDocs(collection(bob, "profiles")));
    await updateDoc(doc(alice, "profiles", "alice"), { public: false });
    await assertFails(getDoc(doc(bob, "profiles", "alice")));
  });
  await check("profil menolak field asing dan snapshot yang tidak diizinkan", async () => {
    await assertFails(updateDoc(doc(alice, "profiles", "alice"), { privateEmail: "leak@example.test" }));
    await assertFails(updateDoc(doc(alice, "profiles", "alice"), { streakDays: 2 }));
    const batch = writeBatch(alice);
    batch.update(doc(alice, "profiles", "alice"), {
      public: true, "show.topSongs": true,
      topSongs: Array.from({ length: 6 }, (_, i) => ({ title: "Lagu " + i, artist: "Artis" })),
    });
    await assertFails(batch.commit());
  });
  await check("profileMedia hanya dapat dibaca pemilik saat privat dan pengguna lain saat publik", async () => {
    await setDoc(doc(alice, "profileMedia", "alice"), { avatar: "data-avatar", cover: "data-cover", updatedAt: 1796083200000 });
    await assertSucceeds(getDoc(doc(alice, "profileMedia", "alice")));
    await assertFails(getDoc(doc(bob, "profileMedia", "alice")));
    await assertFails(getDocs(collection(alice, "profileMedia")));
    await updateDoc(doc(alice, "profiles", "alice"), { public: true });
    await assertSucceeds(getDoc(doc(bob, "profileMedia", "alice")));
    await updateDoc(doc(alice, "profiles", "alice"), { public: false });
    await assertFails(getDoc(doc(bob, "profileMedia", "alice")));
  });
  await check("profileMedia menolak gambar terlalu besar, tipe salah, dan field asing", async () => {
    await assertFails(setDoc(doc(alice, "profileMedia", "bad_avatar"), { avatar: "a".repeat(70001), updatedAt: 1796083200000 }));
    await assertFails(setDoc(doc(alice, "profileMedia", "bad_cover"), { cover: "c".repeat(300001), updatedAt: 1796083200000 }));
    await assertFails(setDoc(doc(alice, "profileMedia", "bad_type"), { avatar: 12, updatedAt: 1796083200000 }));
    await assertFails(setDoc(doc(alice, "profileMedia", "bad_field"), { avatar: "x", unknown: true, updatedAt: 1796083200000 }));
    await assertFails(setDoc(doc(alice, "profiles", "bad_cover_style"), { ...makeProfile("bad_cover_style"), coverStyle: 6 }));
  });
  await check("username menolak format dan field salah, serta tidak dapat diperbarui", async () => {
    await assertFails(setDoc(doc(alice, "usernames", "Bad.Name"), { uid: "alice" }));
    await assertFails(setDoc(doc(alice, "usernames", "valid_name"), { uid: "alice", extra: true }));
    await assertFails(updateDoc(doc(alice, "usernames", "alice_01"), { uid: "alice" }));
    await assertFails(deleteDoc(doc(bob, "usernames", "alice_01")));
  });
  await check("dua pengguna yang berebut username sama hanya satu yang menang", async () => {
    const outcomes = await Promise.allSettled([
      setDoc(doc(bob, "usernames", "race_name"), { uid: "bob" }),
      setDoc(doc(carol, "usernames", "race_name"), { uid: "carol" }),
    ]);
    assert.equal(outcomes.filter((x) => x.status === "fulfilled").length, 1);
    assert.equal(outcomes.filter((x) => x.status === "rejected").length, 1);
  });
  await check("ganti username atomik membuat baru, mengubah profil, dan melepas yang lama", async () => {
    const batch = writeBatch(alice);
    batch.set(doc(alice, "usernames", "alice_new"), { uid: "alice" });
    batch.update(doc(alice, "profiles", "alice"), { username: "alice_new" });
    batch.delete(doc(alice, "usernames", "alice_01"));
    await assertSucceeds(batch.commit());
    await assertSucceeds(getDoc(doc(alice, "usernames", "alice_new")));
    const released = await assertSucceeds(getDoc(doc(alice, "usernames", "alice_01")));
    assert.equal(released.exists(), false);
  });
  await check("users/{uid} tetap menerima hanya backup dan updatedAt", async () => {
    await assertSucceeds(setDoc(doc(alice, "users", "alice"), { backup: "{}", updatedAt: 1796083200000 }));
    await assertFails(updateDoc(doc(alice, "users", "alice"), { extra: "no" }));
    await assertFails(getDoc(doc(bob, "users", "alice")));
  });
  await check("koleksi lain tetap tertutup", async () => {
    await assertFails(getDoc(doc(alice, "private", "secret")));
    await assertFails(setDoc(doc(alice, "private", "secret"), { value: true }));
  });
  await check("hapus tiga dokumen atomik dan retry setelah Auth gagal tetap idempoten", async () => {
    const batch = writeBatch(alice);
    batch.delete(doc(alice, "users", "alice"));
    batch.delete(doc(alice, "profiles", "alice"));
    batch.delete(doc(alice, "profileMedia", "alice"));
    batch.delete(doc(alice, "usernames", "alice_new"));
    await assertSucceeds(batch.commit());
    const retry = writeBatch(alice);
    retry.delete(doc(alice, "users", "alice"));
    retry.delete(doc(alice, "profiles", "alice"));
    retry.delete(doc(alice, "profileMedia", "alice"));
    retry.delete(doc(alice, "usernames", "alice_new"));
    await assertSucceeds(retry.commit());
  });
  console.log("Semua pengujian aturan Firestore selesai.");
} finally {
  await env.cleanup();
}
