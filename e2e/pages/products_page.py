from selenium.webdriver.common.by import By

from pages.base_page import BasePage


class ProductsPage(BasePage):

    def load(self):
        self.open("/products")
        self.visible((By.ID, "product-search"))

    def button(self, text):
        self.click((
            By.XPATH,
            f"//button[normalize-space(.)='{text}']"
        ))

    def search(self, value):
        self.fill((By.ID, "product-search"), value)

    def row(self, sku):
        return self.visible((
            By.XPATH,
            f"//tbody/tr[td//p[normalize-space(.)='SKU: {sku}']]"
        ))

    def open_create(self):
        self.button("Add Product")
        self.visible((By.ID, "product-sku"))

    def submit_create(
        self, sku, name, price=500, quantity=20, threshold=5
    ):
        self.fill((By.ID, "product-name"), name)
        self.fill((By.ID, "product-sku"), sku)
        self.fill(
            (By.ID, "product-description"),
            "Automated Selenium test product"
        )
        self.fill((By.ID, "product-price"), price)
        self.fill((By.ID, "product-quantity"), quantity)
        self.fill((By.ID, "product-threshold"), threshold)

        self.button("Create Product")

    def create_product(
        self, sku, name, price=500, quantity=20, threshold=5
    ):
        self.open_create()

        self.submit_create(
            sku, name, price, quantity, threshold
        )

        self.wait_for_text("created successfully")
        self.search(sku)
        return self.row(sku)

    def edit_product(self, name, new_name, new_price):
        self.click((
            By.CSS_SELECTOR,
            f'button[aria-label="Edit {name}"]'
        ))

        self.fill((By.ID, "product-name"), new_name)
        self.fill((By.ID, "product-price"), new_price)
        self.button("Save Changes")

        self.wait_for_text("updated successfully")

    def quantity(self, sku):
        cells = self.row(sku).find_elements(
            By.TAG_NAME, "td"
        )

        return int(cells[2].text.replace(",", ""))
