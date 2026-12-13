আমার জাপানের প্রতিদিন — Android APK build project

APK বানানোর নিয়ম:
1. এই ZIP extract করুন।
2. GitHub-এ একটি নতুন repository তৈরি করে ZIP-এর ভেতরের সব ফাইল upload করুন।
   .github/workflows/build-apk.yml ফাইলটিও অবশ্যই upload করবেন।
3. GitHub repository-তে Actions tab খুলুন।
4. Build Android APK workflow নির্বাচন করে Run workflow চাপুন (অথবা main/master-এ push হলে নিজে থেকে চলবে)।
5. Build সফল হলে workflow run-এর নিচে Artifacts থেকে amar-japane-android-apk.zip ডাউনলোড করুন।
6. ZIP extract করে app-debug.apk Android ফোনে install করুন।

অ্যাপটি https://amar-japane-app.vercel.app/ ওয়েবসাইটটি WebView-তে খুলবে।
এটি debug/test APK; Play Store-এ প্রকাশের signed release APK নয়।

গুরুত্বপূর্ণ:
- এই WebView wrapper-এ ওয়েবসাইটের WebAuthn/ফিঙ্গারপ্রিন্ট লগইন Android WebView-তে কাজ করবে—এ নিশ্চয়তা নেই।
  নির্ভরযোগ্য native biometric-এর জন্য Android BiometricPrompt ও website authentication bridge আলাদা করে যুক্ত করতে হবে।
- ওয়েব অ্যাপের Supabase sync/login ঠিকভাবে কনফিগার থাকা আবশ্যক।
