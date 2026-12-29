<?php
// دوال مشتركة يستعملها كل ملف في الـ API.

ini_set('display_errors', '0');           // لا نعرض تفاصيل الأخطاء للمستخدم
header('Content-Type: application/json; charset=utf-8');

set_exception_handler(function (Throwable $e) {
    error_log($e->getMessage());          // التفاصيل تذهب إلى سجل السيرفر فقط
    respond(true, 'Server error, please try again', [], 500);
});

// كل الردود لها نفس الشكل: error و message وبيانات إضافية
function respond(bool $error, string $message, array $extra = [], int $status = 200): void
{
    http_response_code($status);
    echo json_encode(array_merge(['error' => $error, 'message' => $message], $extra), JSON_UNESCAPED_UNICODE);
    exit;
}

function db(): PDO
{
    static $pdo = null;
    if ($pdo === null) {
        $c = require __DIR__ . '/config.php';
        $pdo = new PDO("mysql:host={$c['host']};dbname={$c['name']};charset=utf8mb4", $c['user'], $c['pass'], [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]);
    }
    return $pdo;
}

// ينفّذ استعلاماً بمعاملات منفصلة، وهذا يمنع SQL Injection
function query(string $sql, array $params = []): PDOStatement
{
    $st = db()->prepare($sql);
    $st->execute($params);
    return $st;
}

function require_post(): void
{
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        respond(true, 'POST required', [], 405);
    }
}

function field(string $name): string
{
    $value = $_POST[$name] ?? '';
    return is_string($value) ? trim($value) : '';
}

// كلمة السر لا نحذف منها المسافات
function raw_field(string $name): string
{
    $value = $_POST[$name] ?? '';
    return is_string($value) ? $value : '';
}

// يتأكد من بيانات المستخدم في التسجيل والتعديل
function check_user_fields(string $name, string $email, string $phone): void
{
    if ($name === '' || preg_match_all('/./us', $name) > 50) {
        respond(true, 'Enter a name of up to 50 characters');
    }
    if (strlen($email) > 190 || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
        respond(true, 'Enter a valid email');
    }
    if (!preg_match('/^\+?[0-9]{7,15}$/', $phone)) {
        respond(true, 'Enter a valid phone number');
    }
}

function check_password(string $password): void
{
    // bcrypt يقرأ أول 72 بايت فقط
    if (strlen($password) < 8 || strlen($password) > 72) {
        respond(true, 'Password must be 8 to 72 characters');
    }
}

function public_user(array $row): array
{
    return [
        'id'    => (int) $row['id'],
        'name'  => $row['name'],
        'email' => $row['email'],
        'phone' => $row['phone'],
    ];
}

// ينشئ رمز دخول عشوائياً. التطبيق يحفظ الرمز، وقاعدة البيانات تحفظ بصمته
function create_session(int $userId): string
{
    query('DELETE FROM sessions WHERE expires_at < NOW()');
    $token = bin2hex(random_bytes(32));
    query('INSERT INTO sessions (token_hash, user_id, expires_at) VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 30 DAY))',
        [hash('sha256', $token), $userId]);
    return $token;
}

function current_token_hash(): string
{
    return hash('sha256', $_SERVER['HTTP_X_AUTH_TOKEN'] ?? '');
}

// يعرف المستخدم من الرمز، وليس من رقم id يرسله التطبيق
function require_user(): array
{
    $user = query('SELECT u.* FROM sessions s JOIN users u ON u.id = s.user_id
                   WHERE s.token_hash = ? AND s.expires_at > NOW()', [current_token_hash()])->fetch();
    if (!$user) {
        respond(true, 'Please sign in again', [], 401);
    }
    return $user;
}

function is_duplicate(PDOException $e): bool
{
    return ($e->errorInfo[1] ?? 0) === 1062;
}
