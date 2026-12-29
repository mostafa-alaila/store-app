<?php
// إنشاء حساب جديد
require __DIR__ . '/bootstrap.php';
require_post();

$name = field('name');
$email = strtolower(field('email'));
$phone = field('phone');
$password = raw_field('password');

check_user_fields($name, $email, $phone);
check_password($password);

try {
    query('INSERT INTO users (name, email, phone, password_hash) VALUES (?, ?, ?, ?)',
        [$name, $email, $phone, password_hash($password, PASSWORD_BCRYPT)]);
} catch (PDOException $e) {
    if (is_duplicate($e)) {
        respond(true, 'This email is already registered');
    }
    throw $e;
}
respond(false, 'Account created, you can sign in now');
