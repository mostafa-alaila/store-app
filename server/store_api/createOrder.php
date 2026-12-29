<?php
// إنشاء طلب من السلة. items نص JSON مثل: [{"id":1,"quantity":2}]
require __DIR__ . '/bootstrap.php';
require_post();
$user = require_user();

$items = json_decode(raw_field('items'), true);
if (!is_array($items) || count($items) === 0 || count($items) > 50) {
    respond(true, 'Your cart is empty');
}

$quantities = [];
foreach ($items as $item) {
    $id = $item['id'] ?? null;
    $quantity = $item['quantity'] ?? null;
    if (!is_int($id) || !is_int($quantity) || $quantity < 1 || $quantity > 99 || isset($quantities[$id])) {
        respond(true, 'Invalid cart');
    }
    $quantities[$id] = $quantity;
}

// السعر من قاعدة البيانات دائماً، ولا نثق بسعر يرسله التطبيق
$marks = implode(',', array_fill(0, count($quantities), '?'));
$prices = query("SELECT id, price FROM products WHERE id IN ($marks)", array_keys($quantities))
    ->fetchAll(PDO::FETCH_KEY_PAIR);
if (count($prices) !== count($quantities)) {
    respond(true, 'A product in your cart is no longer available');
}

// نحسب بالسنتات حتى لا تظهر أخطاء الكسور
$cents = 0;
foreach ($quantities as $id => $quantity) {
    $cents += (int) round($prices[$id] * 100) * $quantity;
}
$total = number_format($cents / 100, 2, '.', '');

// transaction: إما يُحفظ الطلب كاملاً أو لا يُحفظ منه شيء
db()->beginTransaction();
query('INSERT INTO orders (user_id, total) VALUES (?, ?)', [$user['id'], $total]);
$orderId = (int) db()->lastInsertId();
foreach ($quantities as $id => $quantity) {
    query('INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)',
        [$orderId, $id, $quantity, $prices[$id]]);
}
db()->commit();

respond(false, "Order #$orderId placed, total \$$total");
