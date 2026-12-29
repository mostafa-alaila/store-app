<?php
// إلغاء رمز الدخول الحالي
require __DIR__ . '/bootstrap.php';
require_post();

query('DELETE FROM sessions WHERE token_hash = ?', [current_token_hash()]);
respond(false, 'Signed out');
