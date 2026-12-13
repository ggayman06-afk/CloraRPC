# Clora RPC

تطبيق Android (Kotlin + Jetpack Compose) لإعداد Discord Rich Presence.

## حالة المشروع
## حالة المشروع
- لم يُبنَ APK بعد ولم يُجرَّب على جهاز.
- طبقة `domain` تُرجمت واختُبرت على JVM. باقي كود Kotlin و C++ لم يُترجَم بعد.

## البناء (APK)
**GitHub Actions (يعمل من الهاتف):** ارفع محتويات المجلد إلى مستودع GitHub، ثم
Actions ← Build APK، ونزّل `CloraRPC-debug-apk`. تأكد من رفع المجلد المخفي `.github`.

**Android Studio:** افتح المجلد ثم Build ← Build APK(s).
الناتج: `app/build/outputs/apk/debug/app-debug.apk`.

بدون ملف الـ SDK يعمل التطبيق في **وضع المعاينة المحلية** ولا يرسل شيئاً إلى Discord.

## تفعيل الاتصال الرسمي
1. من https://discord.com/developers/applications أنشئ تطبيقاً.
2. فعّل Discord Social SDK للتطبيق (نموذج قصير وشروط استخدام).
3. من قسم Downloads نزّل SDK نسخة 1.10 أو أحدث (حزمة Android / C++).
4. ضع الملف باسم `app/libs/discord_partner_sdk.aar`.
5. ابنِ من جديد. في GitHub Actions استخدم مستودعاً خاصاً وأضف الملف بـ `git add -f`
   (راجع شروط Discord قبل ذلك).
6. في التطبيق: الإعدادات ← الصق Application ID.
7. ثبّت تطبيق Discord وسجّل الدخول ثم اضغط «تشغيل».

## الأمان
لا كلمة مرور، ولا User Token، ولا Cookies، ولا OAuth. الاتصال عبر RPC الرسمي إلى تطبيق Discord المثبت.

## البنية
| المسار | المحتوى |
|---|---|
| `domain/` | النماذج والقواعد (بدون Android) |
| `data/` | الحفظ المحلي |
| `discord/` | واجهة الاتصال والخدمة |
| `ui/` | شاشات Compose |
| `src/sdk/` | الجسر الرسمي (Kotlin + C++)، يُبنى فقط عند وجود الـ AAR |
| `src/nosdk/` | بديل المعاينة |
