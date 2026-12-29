<?php
// تسجيل الدخول
require __DIR__ . '/bootstrap.php';
require_post();

$user = query('SELECT * FROM users WHERE email = ?', [strtolower(field('email'))])->fetch();

// نفس الرسالة في الحالتين، حتى لا يعرف أحد أي بريد مسجل عندنا
if (!$user || !password_verify(raw_field('password'), $user['password_hash'])) {
    respond(true, 'Invalid email or password');
}
respond(false, 'Welcome', ['user' => public_user($user), 'token' => create_session((int) $user['id'])]);
