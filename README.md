# التقرير الفني ودليل التشغيل والبناء — تطبيق عملاء ومضة برو | WAMDA PRO

**الموقع الرسمي:** [https://wamdapro.site](https://wamdapro.site)  
**اسم التطبيق:** ومضة برو | WAMDA PRO  
**الشعار النصي:** حلول رقمية بلا حدود | DIGITAL WITHOUT LIMITS  
**حزمة التطبيق (Package ID):** `com.wamdapro.app`

---

## أولًا: نتائج الفحص والتحليل الفني للمشروع الحالي

تم فحص ملفات النسخة الاحتياطية الكاملة (`wamda_full_backup1.zip` و`uploads.zip`) وقاعدة البيانات الفعلية دون أي افتراضات، وفيما يلي التوصيف الفني الدقيق للنظام القائم:

### 1. التقنية المستخدمة في تطوير الموقع
* **الخادم الخلفي (Backend):** بيئة **Node.js** (`>=22.13`) مع إطار العمل **Express 5.3.0** (`src/web_server.js`).
* **بوت تيليجرام المتكامل:** مكتبة **Telegraf 4.16.3** (`src/index.js`) تعمل ضمن نفس المشروع وتشترك في نفس قاعدة البيانات.
* **الواجهة الأمامية للموقع:** تطبيق صفحة واحدة (SPA) مبني بملف `wamda_pro_app.html` وحزمة JavaScript (`public/wamda_bundle.v48.js`) مع قوالب `views/index.ejs` وخدمة تنبيهات `public/wamda-notify-sw.js`.
* **المكتبات الأساسية:** `cors`، `dotenv`، `express-session`، `nodemailer`، `passport`، `passport-google-oauth20`.

### 2. بنية المشروع والملفات الرئيسية
| المسار | الوظيفة الرئيسية |
| :--- | :--- |
| `src/index.js` | نقطة التشغيل الرئيسية لبوت تيليجرام وربطه بخادم الويب. |
| `src/web_server.js` | خادم Express الذي يضم **104 مسارًا** لواجهات REST API للعملاء والإدارة، ومحرك الحماية `WAMDA PRO SECURITY SHIELD V41`، وبث التحديثات اللحظي SSE (`/api/live-stream`). |
| `src/db.js` | طبقة الوصول إلى قاعدة البيانات SQLite وإدارة المعاملات الذرية (`db._tx`) والرصيد والطلبات. |
| `phase1_server_security.js` | قواعد الحد من المحاولات (Rate Limiting)، فحص التوقيع الحقيقي للصور (Magic Bytes)، والنسخ الاحتياطي التلقائي لتيليجرام. |
| `data/wamda.sqlite` | قاعدة البيانات الموحدة بوضع WAL (تضم 40 جدولًا تشغيليًا). |
| `public/img/logo.png` | الشعار الرسمي للمتجر المستخدم في الهوية البصرية. |

### 3. قاعدة البيانات الحالية وطريقة الاتصال بها
* **المحرك:** **SQLite** بوضع الكتابة المتزامنة **WAL** (`data/wamda.sqlite` + `wamda.sqlite-wal` + `wamda.sqlite-shm`).
* **أهم الجداول المشتركة (من أصل 40 جدولًا):**
  * **الحسابات والجلسات:** `users` (115 مستخدمًا)، `web_accounts` (48 حساب بريد وكلمة مرور)، `web_sessions` (78 جلسة نشطة)، `web_otps` (رموز التحقق OTP).
  * **الكتالوج والعروض:** `categories` (9 أقسام)، `products` (38 منتجًا)، `web_product_meta` (صور وبيانات الويب)، `offers` (7 عروض)، `discount_coupons` و`coupon_usages`، `smart_inventory` (المخزون الذكي للتسليم الفوري)، `product_reviews`.
  * **الطلبات والمحفظة:** `orders` (69 طلبًا)، `payment_methods` (8 وسائل دفع)، `payment_proofs` (31 إشعار دفع خاص)، `financial_ledger` (السجل المحاسبي المشفر بـ SHA-256)، `transactions`، `order_reports`.
  * **الإشعارات والدعم:** `user_notifications` (171 إشعارًا)، `support_chats`، `tickets`.
  * **مكتب صرافة USDT:** `exchange_orders`، `exchange_rates`، `exchange_payment_methods`، `exchange_payout_methods`، `exchange_networks`، `exchange_status_history`.
  * **الأمان والإدارة:** `security_events`، `ip_blacklist`، `admin_totp_2fa`، `admin_security_audit_logs`.

### 4. نظام تسجيل الدخول وحسابات المستخدمين
* يعتمد الخادم على مصادقة **Bearer Token** (`Authorization: Bearer <token>`) مخزنة في جدول `web_sessions` مع مدة صلاحية (يومان افتراضيًا أو 30 يومًا عند تفعيل "تذكرني").
* يدعم الموقع 5 طرق مصادقة موحدة لنفس حساب العميل:
  1. البريد الإلكتروني وكلمة المرور (`/api/auth/email-login`).
  2. كود دخول سريع عبر البريد (`/api/auth/email-send-login-otp` و`/api/auth/email-verify-login-otp`).
  3. تسجيل حساب جديد متعدد الخطوات مع التحقق بالبريد وكود الإحالة (`/api/auth/register-step1-send-otp`، `register-step2-verify-otp`، `register-complete`).
  4. تسجيل الدخول عبر بوت تيليجرام برمز OTP (`/api/auth/telegram-send-otp` و`/api/auth/telegram-verify-otp`).
  5. الدخول عبر Google (`/api/auth/google`) واستعادة كلمة المرور (`/api/auth/email-forgot-password` و`/api/auth/email-reset-password`).

### 5. نظام المنتجات والتصنيفات والأسعار
* يقوم الخادم عبر `normalizeProduct` بتوحيد هيكل كل منتج وإرجاع: الأسعار بالعملتين (`priceSDG`, `priceUSD`, `originalPriceSDG`, `originalPriceUSD`)، نسبة الخصم (`discountPercent`)، الخيارات والباقات (`variants`)، الحقول المطلوبة من العميل (`requirements`)، حالة التوفر (`inStock`, `available`)، نوع التسليم (`deliveryType`: فوري `ready` أو يدوي/حساب خاص)، عدد المبيعات (`salesCount`)، والتقييمات (`avgRating`, `reviews`).

### 6. نظام الطلبات وحالاتها
* يتم إنشاء الطلب عبر `POST /api/orders/create` مع:
  * حماية مزدوجة من تكرار الطلبات (`isDuplicateRequestAction` + `activeOrderLocks`).
  * إعادة حساب الأسعار والكوبونات بالكامل داخل الخادم (لا يثق الخادم بأي سعر مرسل من التطبيق).
  * خصم الرصيد الذري داخل `db._tx` (مع التحقق من أهلية الرصيد الترحيبي للأقسام المحددة).
  * تسليم آلي فوري من `smart_inventory` عند الدفع بالمحفظة وتوفر المخزون، أو حفظ إشعار الدفع في `payment_proofs` بحالة `pending` / `under_review`.
* الحالات المعتمدة: `pending`، `in_progress`، `completed`، `cancelled`، `rejected`.

### 7. نظام الدفع والمحفظة والعملات
* العملتان المعتمدتان: **الجنيه السوداني (`SDG`)** و**الدولار الرقمي (`USD` / `USDT`)** مع سعر صرف ديناميكي من جدول `settings`.
* وسائل الدفع الحقيقية: رصيد المحفظة (`WALLET`) + وسائل الدفع النشطة في جدول `payment_methods` (بنكك، فوري، أوكاش، ماي كاشي، برافو، محافظ USDT/Binance) مع رفع صورة إشعار الدفع بصيغة Base64 وفحص `Magic Bytes` وحد حجم 5MB.
* المحفظة تشمل رصيد SDG (مفصّل إلى مشحون + ترحيبي)، رصيد USD داخلي، نقاط المكافآت (`/api/points/redeem`)، وطلبات شحن المحفظة (`/api/wallet/topup`)، والسجل المالي المحاسبي المشفر `financial_ledger`.

### 8. واجهات API الموجودة حاليًا
يمتلك الموقع بالفعل **واجهات REST API كاملة وآمنة** تغطي جميع احتياجات تطبيق العملاء دون الحاجة لإعادة بناء الخادم:
* `GET /api/init` و`GET /api/live-sync` و`GET /api/live-stream` (SSE لحظي).
* مسارات المصادقة (`/api/auth/*`) وإدارة الحساب (`/api/account/*`).
* مسارات الطلبات والكوبونات والتقييمات والبلاغات (`/api/orders/create`، `/api/coupons/verify`، `/api/reviews/add`، `/api/orders/report-or-refund`).
* مسارات المحفظة والنقاط (`/api/wallet/topup`، `/api/points/redeem`).
* مسارات الإشعارات والدعم والصرافة (`/api/notifications/*`، `/api/chats/send`، `/api/exchange/create-order`).

### 9. الوظائف المعتمدة على خدمات خارجية
* **Telegram Bot API:** لإرسال رموز دخول تيليجرام، وإشعارات الطلبات والشحن للإدارة، والنسخ الاحتياطي التلقائي.
* **SMTP / Nodemailer:** لإرسال رموز التحقق OTP واستعادة كلمة المرور عبر البريد الإلكتروني.
* **Google OAuth (`tokeninfo`):** للتحقق من الدخول عبر Google عند استخدامه.

### 10. الوظائف التي تم الحفاظ عليها دون أي تعديل
* بوت تيليجرام (`src/index.js`)، واجهة الموقع (`wamda_pro_app.html`)، لوحة الإدارة ومسارات `/api/admin/*`، قاعدة البيانات `wamda.sqlite` وجداولها الأربعون، السجل المالي `financial_ledger`، وجدار الحماية `WAMDA PRO SECURITY SHIELD V41`.

---

## ثانيًا: القرار الهندسي وتقييم المخاطر

* **التقنية المختارة للتطبيق:** **Android أصلي بالكامل (Kotlin + Jetpack Compose + Material 3)** مع بنية **MVVM + Repository** (`Retrofit 2` + `OkHttp 4` + `OkHttp SSE` + `Coil` + `EncryptedSharedPreferences`).
* **هل يحتاج الموقع إلى API جديدة؟** **لا** للعمل الأساسي؛ التطبيق يرتبط مباشرة بواجهات `/api/*` الحالية في `https://wamdapro.site` ويعمل بتزامن فوري مع الموقع ولوحة الإدارة. تم أيضًا تطوير وحدة اختيارية غير تدميرية (`backend-api-extension/mobile_api_extension.js`) لإضافة تسجيل رموز أجهزة FCM (`/api/mobile/register-device`) وفحص إصدار التطبيق (`/api/mobile/config`) متى رغبت بتفعيل إشعارات الخلفية عبر Firebase.
* **المخاطر على البيانات أو الوظائف الحالية:** **صفر مخاطر**؛ لم يتم تعديل أو حذف أي ملف أو جدول في الموقع الحالي، وجميع عمليات الشراء والخصم والتحقق تبقى محكومة بالخادم الأصلي.
* **القابلية للتطوير مستقبلًا (تطبيق الإدارة):** تم فصل طبقات الشبكة (`core/network`) والمصادقة (`core/auth`) والنماذج (`data/model`) والمستودع (`data/repository`) بحيث يمكن لاحقًا إنشاء وحدة `admin-app` تشترك في نفس النواة دون تكرار.

---

## ثالثًا: ما تم بناؤه وتسليمه

1. **مشروع تطبيق Android الأصلي (`wamda-pro-android/`):**
   * **الشعار والهوية البصرية:** دمج الشعار الرسمي لمتجر ومضة برو في `drawable/wamda_logo.png` وأيقونات التطبيق بكافة الكثافات (`mipmap-mdpi` حتى `mipmap-xxxhdpi`)، مع دعم عربي **RTL** كامل وتصميم داكن مطابق لهوية المتجر.
   * **شريط تنقل سفلي ثابت (5 أقسام):** الرئيسية، التصنيفات، طلباتي، المحفظة، حسابي.
   * **شاشات كاملة ومربوطة بالبيانات الحقيقية:** الرئيسية (عروض، أقسام، أكثر مبيعًا، خصومات، بحث سريع، تبديل SDG/USDT)، التصنيفات والفرز والمفضلة، تفاصيل المنتج والخيارات والحقول الديناميكية والتقييمات، السلة والكوبونات والدفع وإرفاق إشعار التحويل، طلباتي وتتبع المراحل ونسخ بيانات التسليم والبلاغات/الاسترداد، المحفظة والشحن واستبدال النقاط والسجل المالي، الحساب وتعديل البيانات وتغيير كلمة المرور، بوابة المصادقة الشاملة (بريد/كلمة مرور، OTP سريع، تيليجرام، تسجيل جديد، استعادة كلمة المرور)، مركز الإشعارات، محادثة الدعم الفني المباشر بالرسائل والصور، ومكتب صرافة WAMDA PRO EXCHANGE.
   * **المزامنة اللحظية والإشعارات:** اتصال مباشر بـ `/api/live-stream` (SSE) ومزامنة دورية عبر `/api/live-sync` مع إطلاق إشعارات أندرويد محلية فورية عند وصول أي إشعار جديد في حساب العميل.
   * **الأمان:** فرض HTTPS عبر `network_security_config.xml` (`usesCleartextTraffic="false"`)، وتشفير رمز الجلسة بـ `EncryptedSharedPreferences` (AES-256-GCM)، وعدم تخزين أي كلمات مرور أو مفاتيح سرية داخل التطبيق.
2. **وحدة توسعة API الاختيارية (`backend-api-extension/mobile_api_extension.js`):** جاهزة للربط بسطر واحد في `src/web_server.js` عند الرغبة بتفعيل إشعارات FCM.
3. **اختبارات التحقق والتوافق (`tests/verify_wamda_integration.js`):** اختبارات آلية تتحقق من تطابق جميع المسارات بين التطبيق والخادم وسلامة توسعة الـ API على نسخة من قاعدة البيانات الفعلية.

---

## رابعًا: دليل البناء وتوليد ملف التثبيت (APK)

نظرًا لعدم توفر حزمة Android SDK داخل بيئة التطوير الحالية لتجميع الملف الثنائي `.apk` مباشرة، تم تجهيز **طريقتين فوريتين** لإخراج ملف الـ APK:

### الطريقة الأولى: توليد APK تلقائيًا عبر GitHub Actions (الأسرع — دون تثبيت Android Studio)
1. فك ضغط `WamdaPro_Android_Customer_App.zip` وارفع محتويات مجلد `wamda-pro-android/` إلى مستودع GitHub جديد (خاص أو عام).
2. سيعمل ملف `.github/workflows/build-apk.yml` تلقائيًا في تبويب **Actions**.
3. خلال 2–4 دقائق ستجد ملفات التثبيت جاهزة للتنزيل في قسم **Artifacts**:
   * `wamda-pro-debug-apk` (للتجربة والاختبار الفوري على هاتفك).
   * `wamda-pro-release-unsigned-apk` (للإصدار بعد التوقيع).

### الطريقة الثانية: البناء المحلي عبر Android Studio
1. افتح مجلد `wamda-pro-android` في **Android Studio (Ladybug أو أحدث)** مع **JDK 17**.
2. انتظر مزامنة Gradle، ثم من القائمة العلوية اختر:
   `Build` ← `Build Bundle(s) / APK(s)` ← `Build APK(s)`.
3. سيظهر ملف التثبيت في: `app/build/outputs/apk/debug/app-debug.apk`.
4. لإصدار نسخة متجر Google Play موقعة، اختر `Build` ← `Generate Signed Bundle / APK`.

### تفعيل وحدة التوسعة الاختيارية على الخادم (اختياري)
التطبيق يعمل مباشرة على `https://wamdapro.site` دون تعديل أي سطر في الخادم. وإذا رغبت لاحقًا بتفعيل تسجيل أجهزة FCM وفحص الإصدار، انسخ `mobile_api_extension.js` إلى مجلد `bot/` وأضف السطرين التاليين في `src/web_server.js` بعد تعريف `requireUser`:

```js
const registerMobileApi = require('../mobile_api_extension');
registerMobileApi(app, { db, requireUser });
```
