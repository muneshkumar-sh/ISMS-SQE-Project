CREATE TABLE sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    total_amount DECIMAL(18, 2) NOT NULL,
    sale_date DATETIME(6) NOT NULL,
    sold_by BIGINT NOT NULL,

    CONSTRAINT chk_sales_total
        CHECK (total_amount >= 0)
);

CREATE TABLE sale_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(18, 2) NOT NULL,

    CONSTRAINT fk_sale_items_sale
        FOREIGN KEY (sale_id) REFERENCES sales(id),

    CONSTRAINT chk_sale_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_sale_items_price
        CHECK (unit_price >= 0),

    CONSTRAINT chk_sale_items_subtotal
        CHECK (subtotal >= 0)
);

CREATE INDEX idx_sales_sale_date ON sales(sale_date);
CREATE INDEX idx_sales_sold_by ON sales(sold_by);
CREATE INDEX idx_sale_items_product ON sale_items(product_id);