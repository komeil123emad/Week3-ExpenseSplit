# AGENTS.md — راهنمای ایجنت (تمرین هفته ۳: تقسیم هزینه)

## پروژه
- اپ Android Jetpack Compose به نام **ExpenseSplit (تقسیم هزینه)** — تمرین هفته سوم دوره Modern Software Development (`W3-RECEIPT-26`).
- گروهی از افراد با هم سفر می‌روند و هر بار یکی از آن‌ها هزینه‌ای را پرداخت می‌کند. اپ باید ثبت کند که در سفر آخر چه کسی چقدر به چه کسی بدهکار است.

## دستورها
- بیلد: `./gradlew assembleDebug` → خروجی: `app/build/outputs/apk/debug/app-debug.apk`
- تست‌ها: `./gradlew test`
- نصب روی دستگاه: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

## معماری
- `app/src/main/java/com/example/myapplication/model/ExpenseSplit.kt` — مدل دامنه (`Member`, `Expense`, `Transfer`) و منطق تسویه (`balances`, `transfers`, `splitAmount`). بدون وابستگی به Android.
- `app/src/main/java/com/example/myapplication/GroupScreen.kt` — تنها صفحهٔ اپ: افزودن عضو، فرم ثبت هزینه با اعتبارسنجی، و رسید (جمع هزینه‌ها + چه کسی به چه کسی چقدر بدهد).
- `MainActivity.kt` — میزبانی `GroupScreen` با چیدمان راست‌به‌چپ (فارسی).
- `docs/DesignMapping.md` — نگاشت کامپوننت‌های طرح فیگما به کامپوننت‌های پیاده‌سازی.
- تست: `app/src/test/java/com/example/myapplication/SettlementTest.kt`

## محدودیت کار (فقط فایل‌های مشخص‌شده)
- برای تغییر ظاهر فقط `GroupScreen.kt` و تم در `ui/theme/` را ویرایش کنید.
- منطق تسویه را در `model/ExpenseSplit.kt` نگه دارید و با تست پوشش دهید.
- متن‌های فارسی UI را مطابق طرح فیگما نگه دارید؛ فقط سلیقه‌ای تغییر دهید.

## سناریوی دموی الزامی
گروه علی/نیما/سارا → هزینهٔ «تاکسی» ۹۰٬۰۰۰ تومان، پرداخت‌کننده سارا، سهیم‌ها هر سه نفر →
رسید باید نشان دهد: جمع ۹۰٬۰۰۰ تومان، و علی و نیما هر کدام ۳۰٬۰۰۰ تومان به سارا بدهکارند.