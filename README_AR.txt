مشروع تطبيق أندرويد لنظام الفواتير.
يتم بناء APK تلقائياً عبر GitHub Actions بعد رفع المشروع إلى مستودع GitHub.
ملف النظام موجود في app/src/main/assets/index.html ويعمل داخل WebView مع JavaScript وDOM Storage.
تنبيه: بيانات LocalStorage من المتصفح لا تنتقل تلقائياً إلى التطبيق؛ صدّر نسخة JSON احتياطية من النظام القديم قبل الانتقال.
