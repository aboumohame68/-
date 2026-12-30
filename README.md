# Contipline — تُصاغ بالاستمرارية

تطبيق أندرويد أصلي (**Kotlin + Jetpack Compose + SceneView**) لتمارين اللياقة والانضباط الرياضي، يعمل **دون إنترنت** بعد أول تنزيل لمجسم العضلات ثلاثي الأبعاد الأصلي من GitHub (**human-muscle-rig**).

---

## أسهل طريقة لتحميل ملف APK على هاتفك (بدون كمبيوتر)

لأن محرر الكود في AI Studio مخصّص للنصوص ولا يعرض ملفات APK الضخمة (~56 ميجابايت)، تم تجهيز بناء تلقائي على **GitHub** ينشر لك رابط تحميل مباشر جاهز بضغطة واحدة:

1. **ارفع المشروع إلى GitHub**
   اضغط على زر **GitHub** داخل AI Studio، واربط المشروع بمستودع (Repository) خاص بك على حسابك.
2. **انتظر انتهاء البناء التلقائي**
   افتح مستودعك على GitHub ثم ادخل إلى تبويب **Actions** وتأكد أن **`Build Contipline APK`** ظهر بعلامة صح خضراء (يستغرق بضع دقائق في أول مرة).
3. **حمّل التطبيق مباشرةً من صفحة Releases**
   ارجع للصفحة الرئيسية للمستودع واضغط على قسم **Releases** → **`Contipline — أحدث نسخة APK`** → اضغط مباشرة على ملف **`Contipline-debug.apk`** ليبدأ التحميل فوراً على هاتفك (بدون فك ضغط!).
4. **ثبّت التطبيق**
   افتح الملف المحمّل على هاتفك واسمح بالتثبيت من المتصفح عند الطلب.

> **ملاحظة:** في أي وقت تريد إعادة البناء يدوياً من GitHub، افتح تبويب **Actions** → **`Build Contipline APK`** → **`Run workflow`**. كما تتوفر نسخة احتياطية مضغوطة داخل قسم **Artifacts** في صفحة التشغيل.

---

## البناء اليدوي على الكمبيوتر (اختياري)

إذا كنت تستخدم كمبيوتراً وعليه **Android Studio** أو **JDK 21**:

```bash
./gradlew :app:assembleDebug
```

ستجد الملف الناتج في:
```text
app/build/outputs/apk/debug/app-debug.apk
```

*(تأكد من وجود ملف `debug.keystore` محلياً — في البناء السحابي على GitHub يتم إنشاؤه تلقائياً.)*

---

## أبرز مميزات التطبيق

- **مجسم تشريح ثلاثي الأبعاد أصلي (`human-muscle-rig`)**: يُحمّل لمرة واحدة من GitHub ويعمل بعدها دون إنترنت، مع الحفاظ على شكله وألوانه الطبيعية وإضاءة العضلة المستهدفة بلونها المميز فقط (داخل شاشة التشريح وتفاصيل التمارين).
- **معلّم Contipline وبرامج 30/60/90 يوماً**: خطط تدريبية متوازنة بأيام راحة واستشفاء وتقييم يومي.
- **مكتبة تمارين شاملة (50+ تمريناً)** مع بحث وفلاتر وباني روتين مخصص وجلسة تدريب حية.
- **التحليلات والتغذية والنوم والماء**: تتبع الأرقام القياسية والحجم الأسبوعي وحاسبة السعرات والماكروز و1RM.
- **مشغّل تحفيز صوتي مدمج** يعمل في الخلفية بشريط مصغّر.
- **4 لغات مع عكس الاتجاه تلقائياً**: العربية (RTL افتراضياً)، الإنجليزية، الفرنسية، والإسبانية.
- **6 ثيمات جاهزة + ألوان مخصصة** فوق خلفية صالة رياضية سينمائية.

---

## تنظيم ملفات المشروع (`app/src/main/`)

| المسار | الوظيفة |
|---|---|
| `java/com/example/MainActivity.kt` | نقطة التشغيل والتنقل بين الشاشات والنوافذ |
| `java/com/example/ui/ContiplineViewModel.kt` | إدارة حالة التطبيق والتدريب والصوت والمجسم |
| `java/com/example/ui/screens/` | الشاشات الرئيسية (الرئيسية، التدريب، التشريح، التقدم، الإعدادات، الإعداد الأولي، نوافذ التمرين) |
| `java/com/example/ui/components/` | عارض 3D (`SceneViewMuscleViewport`)، بطاقة تنزيل المجسم، المشغّل الصوتي، والخلفية |
| `java/com/example/ui/theme/` | الثيمات الستة وألوان العضلات والخطوط |
| `java/com/example/data/` | قاعدة التمارين، البرامج، تنزيل المجسم 3D، وتحليل ملف JSON للعضلات |
| `java/com/example/model/` | نماذج البيانات وحالة التطبيق |
| `java/com/example/services/` | التخزين المحلي، الصوت، وقوالب Auth / Ads / Billing |
| `java/com/example/locales/` & `assets/locales/` | نظام الترجمة والأربع لغات (`ar`, `en`, `fr`, `es`) |
| `res/drawable/` & `res/font/` | صور الخلفية، أيقونة التطبيق، والخطوط المضمّنة (`Cairo`, `Tajawal`, `Barlow Condensed`, `Inter`) |
| `.github/workflows/build-apk.yml` | البناء التلقائي ونشر ملف APK مباشر في صفحة **Releases** |

---

## أماكن استبدال الملفات والربط المستقبلي

1. **صور خلفية الصالة الرياضية**: استبدل `app/src/main/res/drawable/img_contipline_gym_bg.jpg` و`img_contipline_hero_bg.jpg`.
2. **المقاطع الصوتية (MP3)**: ضع الملفات في `app/src/main/assets/audio/` وحدّث `streamUrlPlaceholder` داخل `app/src/main/java/com/example/services/ContiplineAudioService.kt`.
3. **تسجيل الدخول بحساب Google**: استبدل `LocalAuthServiceStub` في `app/src/main/java/com/example/services/AuthService.kt`.
4. **الإعلانات الحقيقية**: القالب التجريبي في `app/src/main/java/com/example/services/AdService.kt` *(ملاحظة: تم تجنّب إضافة SDKs للإعلانات أو إذن `AD_ID` للحفاظ على توافق Google Play Creator Program)*.
5. **بوابة الدفع ($2 لإزالة الإعلانات)**: استبدل `LocalBillingServiceStub` في `app/src/main/java/com/example/services/BillingService.kt`.

---

## الترخيص والنسبة (Attribution)

يستخدم التطبيق مجسم العضلات ثلاثي الأبعاد **`human-muscle-rig`** (مرخّص بموجب **CC BY 4.0**) مع الشكر لـ **Robin Neubauer** و **BodyParts3D**.
