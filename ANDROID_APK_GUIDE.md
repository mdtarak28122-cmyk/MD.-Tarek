# গংগাপুর মাধ্যমিক বিদ্যালয় — Android APK তৈরির নির্দেশিকা

এই প্রজেক্টে Android ফোনে ব্যবহারের জন্য **অ্যান্ড্রয়েড মোবাইল নেভিগেশন (Bottom Nav Bar)**, **অফলাইন PWA মোড**, এবং **Capacitor Android কনফিগারেশন (`capacitor.config.json`)** প্রস্তুত করা রয়েছে।

বাস্তব `.apk` ফাইল তৈরি করতে নিচের যেকোনো একটি সহজ পদ্ধতি অনুসরণ করুন:

## পদ্ধতি ১: সবচেয়ে সহজ (কোডিং ছাড়াই PWABuilder দিয়ে APK)
1. অ্যাপটি Publish করে লাইভ `https://...` লিংকটি নিন।
2. কম্পিউটার বা মোবাইলে **https://www.pwabuilder.com/** ওয়েবসাইটে যান।
3. অ্যাপের লাইভ লিংকটি বসিয়ে **Start** ক্লিক করুন।
4. **Package For Stores → Android** নির্বাচন করে `.apk` / `.aab` ফাইল ডাউনলোড করুন।
5. ডাউনলোড করা `.apk` ফাইলটি Android ফোনে ইন্সটল করুন।

## পদ্ধতি ২: Capacitor ও Android Studio দিয়ে নিজস্ব APK
1. প্রজেক্টটি আপনার কম্পিউটারে ডাউনলোড করে টার্মিনালে চালান:
   ```bash
   npm install
   npm run build
   npm install @capacitor/core @capacitor/cli @capacitor/android
   npx cap add android
   npx cap sync
   npx cap open android
   ```
2. Android Studio খুলে গেলে উপরের মেনু থেকে **Build → Build Bundle(s) / APK(s) → Build APK(s)** ক্লিক করুন।
3. তৈরি হওয়া `app-debug.apk` ফাইলটি ফোনে নিয়ে ইন্সটল করুন।
