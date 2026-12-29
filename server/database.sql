-- قاعدة بيانات تطبيق المتجر.
-- الاستعمال: phpMyAdmin > Import > اختر هذا الملف > Go
-- لا تلمس قاعدة البيانات القديمة "store"، بل تنشئ واحدة جديدة.

CREATE DATABASE IF NOT EXISTS store_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE store_app;

CREATE TABLE IF NOT EXISTS users (
    id            INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    email         VARCHAR(190) NOT NULL UNIQUE,
    phone         VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- جلسات الدخول: نحفظ بصمة الرمز (hash) وليس الرمز نفسه
CREATE TABLE IF NOT EXISTS sessions (
    token_hash CHAR(64)     PRIMARY KEY,
    user_id    INT UNSIGNED NOT NULL,
    expires_at DATETIME     NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
    id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    description TEXT          NOT NULL,
    category    VARCHAR(50)   NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    img         VARCHAR(190)  NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    id         INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id    INT UNSIGNED  NOT NULL,
    total      DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- نحفظ السعر وقت الشراء، حتى لا يتغير الطلب القديم إذا تغير سعر المنتج
CREATE TABLE IF NOT EXISTS order_items (
    order_id   INT UNSIGNED  NOT NULL,
    product_id INT UNSIGNED  NOT NULL,
    quantity   INT UNSIGNED  NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
) ENGINE=InnoDB;

-- INSERT IGNORE مع أرقام ثابتة: يمكن استيراد الملف مرتين دون تكرار المنتجات
INSERT IGNORE INTO products (id, name, description, category, price, img) VALUES
(1, 'Wireless Headphones', 'Over-ear headphones with soft cushions and a foldable frame.', 'Audio',       59.90, 'headphones.png'),
(2, 'Smart Watch',         'Tracks steps, sleep and heart rate, with a bright round display.', 'Wearables', 89.00, 'watch.png'),
(3, 'Smartphone',          'Large display, all-day battery and a dual camera.',              'Phones',    299.99, 'phone.png'),
(4, 'Backpack',            'Water-resistant backpack with a padded laptop sleeve.',          'Bags',       45.50, 'backpack.png'),
(5, 'Desk Lamp',           'Adjustable LED lamp with a stable round base.',                  'Home',       24.75, 'lamp.png'),
(6, 'Coffee Mug',          'Ceramic mug that keeps your hands cool and your coffee warm.',   'Home',        9.99, 'mug.png');
