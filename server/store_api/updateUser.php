<?php
// تعديل بيانات صاحب الحساب
require __DIR__ . '/bootstrap.php';
require_post();
$user = require_user();

$name = field('name');
$email = strtolower(field('email'));
$phone = field('phone');
$password = raw_field('password');

check_user_fields($name, $email, $phone);

// كلمة السر اختيارية: إذا كانت فارغة تبقى القديمة
$hash = $user['password_hash'];
if ($password !== '') {
    check_password($password);
    $hash = password_hash($password, PASSWORD_BCRYPT);
}

try {
    query('UPDATE users SET name = ?, email = ?, phone = ?, password_hash = ? WHERE id = ?',
        [$name, $email, $phone, $hash, $user['id']]);
} catch (PDOException $e) {
    if (is_duplicate($e)) {
        respond(true, 'This email is already registered');
    }
    throw $e;
}

// تغيير كلمة السر يخرج الأجهزة الأخرى
if ($password !== '') {
    query('DELETE FROM sessions WHERE user_id = ? AND token_hash <> ?', [$user['id'], current_token_hash()]);
}
respond(false, 'Profile updated', [
    'user' => public_user(['id' => $user['id'], 'name' => $name, 'email' => $email, 'phone' => $phone]),
]);
