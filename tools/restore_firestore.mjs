import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import admin from "firebase-admin";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const keyPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.join(__dirname, "serviceAccountKey.json");
const inputPath = path.resolve(__dirname, "..", "database", "firestore_backup.json");

if (!fs.existsSync(keyPath)) {
  console.error("Hata: Firebase service account anahtarı bulunamadı:", keyPath);
  process.exit(1);
}

if (!fs.existsSync(inputPath)) {
  console.error("Hata: Yedek dosyası bulunamadı:", inputPath);
  process.exit(1);
}

const serviceAccount = JSON.parse(fs.readFileSync(keyPath, "utf8"));
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function restoreCollection(collectionRef, docsMap) {
  let count = 0;
  for (const [docId, rawData] of Object.entries(docsMap)) {
    const { _subcollections, ...fields } = rawData;
    const docRef = collectionRef.doc(docId);
    await docRef.set(fields, { merge: true });
    count++;

    if (_subcollections && typeof _subcollections === "object") {
      for (const [subName, subDocs] of Object.entries(_subcollections)) {
        await restoreCollection(docRef.collection(subName), subDocs);
      }
    }
  }
  return count;
}

async function main() {
  const backup = JSON.parse(fs.readFileSync(inputPath, "utf8"));
  const collections = backup.collections || {};

  for (const [colName, docs] of Object.entries(collections)) {
    const restored = await restoreCollection(db.collection(colName), docs);
    console.log(`${colName}: ${restored} belge geri yüklendi.`);
  }

  console.log("Geri yükleme tamamlandı.");
}

main().catch((err) => {
  console.error("Geri yükleme hatası:", err);
  process.exit(1);
});
