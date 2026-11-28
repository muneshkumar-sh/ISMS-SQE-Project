-- Preserve historical sales and prevent orphaned seller/product references.
ALTER TABLE sales
    ADD CONSTRAINT fk_sales_seller FOREIGN KEY (sold_by) REFERENCES users(id);

ALTER TABLE sale_items
    ADD CONSTRAINT fk_sale_items_product FOREIGN KEY (product_id) REFERENCES products(id);
