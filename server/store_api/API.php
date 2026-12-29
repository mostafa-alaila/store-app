<?php
// قائمة المنتجات
require __DIR__ . '/bootstrap.php';

$products = query('SELECT id, name, description, category, price, img FROM products ORDER BY id')->fetchAll();
foreach ($products as &$p) {
    $p['id'] = (int) $p['id'];
    $p['price'] = (float) $p['price'];
}
echo json_encode($products, JSON_UNESCAPED_UNICODE);
