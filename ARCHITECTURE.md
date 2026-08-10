# معماری SmartAgroTransport (کامل)

## نام‌گذاری
| مورد | مقدار |
|------|--------|
| پکیج / applicationId | `ir.smartagro.transport` |
| نام پروژه Gradle | `SmartAgroTransport` |

## لایه‌ها

```
ui/                  Activity و Fragment (فقط نمایش و رویداد)
ui/viewmodel/        InvoiceViewModel (state فاکتور + LiveData)
data/repository/     AppRepository (ورود یکپارچه) + Repositoryهای تخصصی
data/dao/            InvoiceDao, ShipmentDao, ClearanceDao, DeliveryDao, AttachmentDao, UserDao
data/db/             AppDatabase (Singleton + اسکیما), DbContract
model/               مدل‌های دامنه
```

## DatabaseHelper
**حذف شد.** تمام دسترسی داده از طریق `AppRepository.getInstance(context)` انجام می‌شود.

## جریان ثبت فاکتور
```
MainActivity → InvoiceViewModel → InvoiceRepository/InvoiceDao → AppDatabase
MainActivity → AppRepository (ذخیره نهایی / پیوست)
```

## DAOها
| DAO | مسئولیت |
|-----|---------|
| InvoiceDao | فاکتور و آیتم |
| ShipmentDao | بارگیری |
| ClearanceDao | ترخیص ایرانی + تحویل عراقی |
| DeliveryDao | تحویل به خریدار |
| AttachmentDao | پیوست فایل |
| UserDao | کاربر و رمز |

## الگوی استفاده در UI
```java
AppRepository repo = AppRepository.getInstance(this);
List<Invoice> list = repo.getReadyInvoices();
```
