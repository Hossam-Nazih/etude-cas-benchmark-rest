-- 2 000 catégories, 100 000 produits (50 par catégorie en moyenne)
INSERT INTO category(code, name)
SELECT 'CAT' || g, 'Category ' || g FROM generate_series(1, 2000) g;

INSERT INTO item(sku, name, price, stock, category_id)
SELECT 'SKU' || g, 'Item ' || g, round((random() * 1000)::numeric, 2), (random() * 500)::int, ((g - 1) % 2000) + 1
FROM generate_series(1, 100000) g;
