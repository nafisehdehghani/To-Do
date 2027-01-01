# To Do List — داستان‌های ۱ تا ۱۲

پیاده‌سازی با جاوا (۱۷ به بالا)، رابط خط فرمان و ذخیره‌سازی درون‌حافظه‌ای. با بستن برنامه داده‌ها پاک می‌شوند.

## اجرا (Linux / macOS)

    javac -encoding UTF-8 -d out $(find src -name "*.java")
    java -cp out todo.Main

## اجرا (Windows PowerShell)

    chcp 65001
    javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out todo.Main

کنسول ویندوز ممکن است متن فارسی را درست نشان ندهد یا نخواند؛ ترمینال داخلی IntelliJ گزینه‌ی دیگری است.

## تست

    javac -encoding UTF-8 -d out $(find src test -name "*.java")
    java -cp out todo.StoryTests

## ساختار

| بسته | مسئولیت |
|---|---|
| `todo.model` | موجودیت‌ها، اشیای مقداری و قواعد دامنه |
| `todo.repository` | واسط‌های مخزن و پیاده‌سازی درون‌حافظه‌ای |
| `todo.service` | قواعد داستان‌ها، نشست کاربر، هش رمز |
| `todo.cli` | منو، ورودی و خروجی |
| `todo.Main` | راه‌اندازی و اتصال وابستگی‌ها |

## تصمیم‌ها

- نام کاربری و نام فهرست به بزرگی و کوچکی حروف حساس‌اند (`Ali` و `ali` متفاوت‌اند).
- رمز عبور با PBKDF2 و salt هش می‌شود. رمز هنگام تایپ روی صفحه دیده می‌شود.
- مهلت با قالب `YYYY-MM-DD` (میلادی) وارد می‌شود و «امروز» از ساعت سیستم خوانده می‌شود.
- در ویرایش، مهلتِ گذشته‌ی قبلی می‌تواند بدون تغییر بماند؛ فقط مقدار جدید بررسی می‌شود.

## نمودارها

- `docs/diagrams/domain-stories/`: برای هر داستان یک تصویر مسیر اصلی و یک تصویر مسیرهای جایگزین 
- `docs/diagrams/domain-model/`: مدل دامنه

