# GitHub থেকে APK রিলিজ করার গাইড (Ares Colony)

এই প্রজেক্টে **GitHub Actions** অটোমেশন যুক্ত করা হয়েছে (`.github/workflows/release-apk.yml`)। কোড GitHub-এ পুশ করার পর মাত্র এক ক্লিকেই (অথবা ট্যাগ পুশ করলেই) সরাসরি **GitHub Releases**-এ ইনস্টলযোগ্য APK প্রকাশ হয়ে যাবে।

---

## ধাপ ১: প্রজেক্ট GitHub-এ পুশ করুন

AI Studio-এর **GitHub** বাটনে ক্লিক করে আপনার রিপোজিটরিতে কোড সিঙ্ক/পুশ করুন।

---

## ধাপ ২: এক ক্লিকে APK রিলিজ করুন (সবচেয়ে সহজ উপায়)

1. আপনার GitHub রিপোজিটরি খুলে **Actions** ট্যাবে যান।
2. বাম পাশ থেকে **Build & Release Ares Colony APK** সিলেক্ট করুন।
3. **Run workflow** বাটনে ক্লিক করুন:
   - `version_tag`: যেমন `v1.0.0` (পরবর্তী আপডেটে `v1.0.1`, `v1.1.0` ইত্যাদি)
   - `build_type`: `auto` রাখুন
   - `create_release`: টিক দেওয়া রাখুন
4. কিছু মিনিটের মধ্যে বিল্ড শেষ হলে রিপোজিটরির **Releases** সেকশনে আপনার APK ও `SHA-256` চেকসাম ফাইল ডাউনলোডের জন্য চলে আসবে!

---

## ধাপ ৩: গিট ট্যাগ দিয়ে অটো রিলিজ (কমান্ড লাইন)

যখনই নতুন ভার্সন রিলিজ করতে চান, শুধু ট্যাগ পুশ করুন:

```bash
git tag v1.0.0
git push origin v1.0.0
```

সাথে সাথেই GitHub Actions চালু হয়ে **AresColony-v1.0.0-debug.apk** (বা সিক্রেট দেওয়া থাকলে **release.apk**) রিলিজ পেজে আপলোড করে দেবে।

---

## ধাপ ৪ (ঐচ্ছিক): Signed Release APK সেটআপ

কোনো সিক্রেট না দিলেও আপনার APK স্বয়ংক্রিয়ভাবে রেডি-টু-ইনস্টল `debug` মোডে রিলিজ হবে। তবে আপনি যদি **Play Store / অফিশিয়াল Signed Release APK** তৈরি করতে চান:

### ১) নতুন Upload Keystore তৈরি করুন (শুধু একবার)

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000
```

### ২) Keystore-কে Base64 টেক্সটে রূপান্তর করুন

- **Linux / macOS:**
  ```bash
  base64 -w 0 my-upload-key.jks
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))
  ```

### ৩) GitHub Repository Secrets-এ যুক্ত করুন

GitHub রিপোজিটরি → **Settings** → **Secrets and variables** → **Actions** → **New repository secret**:

| Secret Name | মান (Value) |
| :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | উপরের Base64 স্ট্রিং |
| `RELEASE_STORE_PASSWORD` | Keystore তৈরির সময় দেওয়া পাসওয়ার্ড |
| `RELEASE_KEY_PASSWORD` | Key পাসওয়ার্ড (সাধারণত একই) |

এই ৩টি সিক্রেট যুক্ত করার পর পরের বার `auto` বা `release` মোডে রান করলেই স্বয়ংক্রিয়ভাবে **Signed Release APK** (`AresColony-vX.Y.Z-release.apk`) তৈরি ও রিলিজ হবে!

> **নিরাপত্তা টিপস:** কখনোই `my-upload-key.jks` ফাইল বা পাসওয়ার্ড সরাসরি GitHub কোডে আপলোড করবেন না। সবসময় GitHub Secrets ব্যবহার করুন।

---

## রিলিজ ভার্সন বাড়ানোর নিয়ম

নতুন আপডেট রিলিজ করার আগে `app/build.gradle.kts` ফাইলে নিচের দুই লাইন আপডেট করতে পারেন:

```kotlin
versionCode = 2
versionName = "1.1.0"
```
