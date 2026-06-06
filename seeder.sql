-- ==========================================================
-- SELS - Sample Seeder
-- ==========================================================

-- ----------------------------------------------------------
-- Products
-- ----------------------------------------------------------
INSERT INTO products (
    name,
    price,
    stock,
    category,
    product_type,
    weight_kg,
    warranty_months,
    file_size_mb,
    license_key
) VALUES
(
    'Mechanical Keyboard RK61',
    650000.00,
    25,
    'Accessories',
    'PHYSICAL',
    0.80,
    12,
    NULL,
    NULL
),
(
    'Gaming Mouse Logitech G102',
    275000.00,
    40,
    'Accessories',
    'PHYSICAL',
    0.20,
    24,
    NULL,
    NULL
),
(
    'SSD NVMe 1TB',
    950000.00,
    15,
    'Storage',
    'PHYSICAL',
    0.10,
    36,
    NULL,
    NULL
),
(
    'Windows 11 Pro License',
    2200000.00,
    999,
    'Software',
    'DIGITAL',
    NULL,
    NULL,
    0.01,
    'WIN11-PRO-001'
),
(
    'Microsoft Office 2024',
    1500000.00,
    999,
    'Software',
    'DIGITAL',
    NULL,
    NULL,
    0.01,
    'OFFICE-2024-001'
),
(
    'Cyber Security E-Book',
    99000.00,
    999,
    'E-Book',
    'DIGITAL',
    NULL,
    NULL,
    25.50,
    'EBOOK-CYBER-001'
);

-- ----------------------------------------------------------
-- Customers
-- ----------------------------------------------------------
INSERT INTO customers (
    name,
    email,
    phone
) VALUES
(
    'Andi Saputra',
    'andi@example.com',
    '081234567890'
),
(
    'Budi Santoso',
    'budi@example.com',
    '081298765432'
),
(
    'Citra Lestari',
    'citra@example.com',
    '082112223333'
);
