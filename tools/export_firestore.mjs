import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import admin from "firebase-admin";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const keyPath = process.env.GOOGLE_APPLICATION_CREDENTIALS || path.join(__dirname, "serviceAccountKey.json");
const outputPath = path.resolve(__dirname, "..", "database", "firestore_backup.json");

if (!fs.existsSync(keyPath)) {
  console.error("Hata: Firebase service account anahtarı bulunamadı:", keyPath);
  console.error("Firebase Console -> Project Settings -> Service accounts -> Generate new private key yolundan indirip tools/serviceAccountKey.json olarak kaydedin.");
  process.exit(1);
}

const serviceAccount = JSON.parse(fs.readFileSync(keyPath, "utf8"));
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function exportCollection(collectionRef) {
  const snapshot = await collectionRef.get();
  const docs = {};

  for (const doc of snapshot.docs) {
    const entry = {
      ...doc.data()
    };

    const subcollections = await doc.ref.listCollections();
    if (subcollections.length > 0) {
      entry._subcollections = {};
      for (const sub of subcollections) {
        entry._subcollections[sub.id] = await exportCollection(sub);
      }
    }

    docs[doc.id] = entry;
  }

  return docs;
}

async function main() {
  const rootCollections = await db.listCollections();
  const backup = {
    meta: {
      project: serviceAccount.project_id,
      exportedAt: new Date().toISOString(),
      format: "firestore-json-export-v1"
    },
    collections: {}
  };

  for (const col of rootCollections) {
    backup.collections[col.id] = await exportCollection(col);
  }

  fs.mkdirSync(path.dirname(outputPath), { recursive: true });
  fs.writeFileSync(outputPath, JSON.stringify(backup, null, 2), "utf8");

  const summary = Object.entries(backup.collections)
    .map(([name, docs]) => `${name}: ${Object.keys(docs).length} kayıt`)
    .join(", ");
  console.log(`Yedekleme tamamlandı -> ${outputPath}`);
  console.log(`Özet: ${summary}`);
}

main().catch((err) => {
  console.error("Yedekleme hatası:", err);
  process.exit(1);
});
