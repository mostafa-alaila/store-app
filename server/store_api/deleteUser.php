<?php
// حذف حساب صاحب الرمز، ومعه جلساته وطلباته
require __DIR__ . '/bootstrap.php';
require_post();
$user = require_user();

query('DELETE FROM users WHERE id = ?', [$user['id']]);
respond(false, 'Account deleted');
