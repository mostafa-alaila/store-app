<?php
// إعدادات الاتصال بقاعدة البيانات. القيم الافتراضية هي قيم XAMPP.
// على سيرفر حقيقي استعمل متغيرات البيئة، ولا تكتب كلمة السر هنا.
return [
    'host' => getenv('DB_HOST') ?: '127.0.0.1',
    'name' => getenv('DB_NAME') ?: 'store_app',
    'user' => getenv('DB_USER') ?: 'root',
    'pass' => getenv('DB_PASS') ?: '',
];
