ALTER TABLE products
    ADD COLUMN sku VARCHAR(255);

UPDATE products
SET sku = 'STN-010'
WHERE name = 'Blue Pen' AND sku IS NULL;

ALTER TABLE products
    ALTER COLUMN sku SET NOT NULL;

ALTER TABLE products
    ADD CONSTRAINT products_sku_key UNIQUE (sku);
