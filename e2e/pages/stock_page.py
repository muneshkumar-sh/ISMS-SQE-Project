from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select

from pages.base_page import BasePage
from pages.products_page import ProductsPage


class StockPage(BasePage):

    def load(self):
        self.open("/stock")

        self.visible((
            By.CSS_SELECTOR,
            'input[aria-label="Search inventory"]'
        ))

    def select_product(self, element_id, sku):
        dropdown = Select(
            self.visible((By.ID, element_id))
        )

        option = next(
            option for option in dropdown.options
            if sku in option.text
        )

        dropdown.select_by_value(
            option.get_attribute("value")
        )

    def submit_movement(self, operation, sku, quantity, reason):
        self.click((
            By.XPATH,
            f"//button[h2[normalize-space(.)='{operation}']]"
        ))

        self.select_product("stock-product", sku)

        self.fill(
            (By.ID, "stock-quantity"),
            quantity
        )

        self.fill(
            (By.ID, "stock-reason"),
            reason
        )

        self.click((
            By.XPATH,
            f"//button[normalize-space(.)='Confirm {operation}']"
        ))

    def move_stock(
        self, operation, sku, quantity, reason, expected
    ):
        self.submit_movement(
            operation, sku, quantity, reason
        )

        self.wait_for_text(
            f"{operation} completed successfully."
        )

        self.wait_for_text(
            f"New stock: {expected} units."
        )

        assert self.persisted_quantity(sku) == expected

    def persisted_quantity(self, sku):
        products = ProductsPage(
            self.driver,
            self.base_url
        )

        products.load()
        products.search(sku)

        return products.quantity(sku)

    def open_history(self, sku):
        self.open("/stock/history")
        self.select_product("history-product", sku)

    def movement_row(self, reason):
        return self.visible((
            By.XPATH,
            f"//tbody/tr[td[normalize-space(.)='{reason}']]"
        ))

    def open_low_stock(self):
        self.open("/stock/low")

        self.visible((
            By.XPATH,
            "//h1[normalize-space(.)='Low Stock Monitoring']"
        ))

    def low_stock_row(self, sku):
        return self.visible((
            By.XPATH,
            f"//tbody/tr[contains(., '{sku}')]"
        ))
