CREATE TABLE stock_movements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    quantity_change INT NOT NULL,
    previous_quantity INT NOT NULL,
    new_quantity INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_stock_movements_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT chk_stock_movements_type
        CHECK (movement_type IN ('STOCK_IN', 'STOCK_OUT', 'ADJUSTMENT')),

    CONSTRAINT chk_stock_movements_quantity
        CHECK (quantity_change <> 0),

    CONSTRAINT chk_stock_movements_previous
        CHECK (previous_quantity >= 0),

    CONSTRAINT chk_stock_movements_new
        CHECK (new_quantity >= 0),

    CONSTRAINT chk_stock_movements_balance
        CHECK (new_quantity = previous_quantity + quantity_change)
);