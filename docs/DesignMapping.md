# DesignMapping.md — نگاشت فیگما به پیاده‌سازی

طرح تمرین: [Figma Community — تقسیم هزینه](https://www.figma.com/community/file/1714242173389916229)
(لینک Copy-link-to-selection هر فریم را از فیگما به همین فایل اضافه کنید.)

| بخش در فیگما | کامپوننت پیاده‌سازی | فایل |
|---|---|---|
| هدر «تقسیم هزینه» | `Text` با `titleLarge` در بالای اسکرول | `GroupScreen.kt` |
| کارت «گروه» (افزودن عضو) | `SectionCard` + `OutlinedTextField` + `Button` + `FilterChip` اعضا | `GroupScreen.kt` |
| فرم «ثبت هزینه» (عنوان/پرداخت‌کننده/مبلغ/سهیم‌ها) | `OutlinedTextField` + `FilterChip` تک‌انتخابی و چندانتخابی | `GroupScreen.kt` |
| پیام‌های خطای فیلد | `FieldError` با `colorScheme.error` کنار همان فیلد | `GroupScreen.kt` |
| لیست هزینه‌های ثبت‌شده | کارت با `HorizontalDivider` بین ردیف‌ها | `GroupScreen.kt` |
| بخش «رسید» | `ReceiptSection`: جمع کل، مانده اعضا، تسویه‌ها | `GroupScreen.kt` |
| حالت بدون هزینه | نمایش نام اعضا با مبلغ «۰ تومان» | `ReceiptSection` |

## قوانین نگاشت
- هر فیلد خطا: پیام درست **زیر همان فیلد** نمایش داده می‌شود و هزینه ثبت نمی‌شود (مطابق PDF).
- مبلغ فقط عدد صحیح مثبت `Long` به تومان؛ ورودی نامعتبر → خطای فیلد، نه crash.
- پرداخت‌کننده و سهیم‌ها فقط از اعضای گروه انتخاب می‌شوند.
- رنگ/فاصله/فونت از تم Material3 (`ui/theme/`) می‌آید؛ متن فارسی راست‌به‌چپ.