from urllib.parse import urlparse

from selenium.webdriver.common.by import By

from pages.base_page import BasePage


class SalesPage(BasePage):

    SEARCH = (
        By.CSS_SELECTOR,
        'input[aria-label="Search products by name or SKU"]'
    )

    COMPLETE_SALE = (
        By.XPATH,
        "//button[normalize-space(.)='Complete Sale']"
    )

    RECEIPT_LINK = (
        By.XPATH,
        "//a[normalize-space(.)='View Receipt']"
    )

    RECEIPT = (By.ID, "sale-receipt")

    def load(self):
        self.open("/sales/new")
        self.visible(self.SEARCH)

    def add_product(self, sku, name):
        self.fill(self.SEARCH, sku)

        self.click((
            By.CSS_SELECTOR,
            f'button[aria-label="Add {name} to cart"]'
        ))

        self.visible((
            By.CSS_SELECTOR,
            f'input[aria-label="{name} quantity"]'
        ))

    def set_quantity(self, name, quantity):
        locator = (
            By.CSS_SELECTOR,
            f'input[aria-label="{name} quantity"]'
        )

        current = int(
            self.visible(locator).get_attribute("value")
        )

        while current < quantity:
            self.click((
                By.CSS_SELECTOR,
                f'button[aria-label="Increase {name} quantity"]'
            ))
            current += 1

        while current > quantity:
            self.click((
                By.CSS_SELECTOR,
                f'button[aria-label="Decrease {name} quantity"]'
            ))
            current -= 1

        assert int(
            self.visible(locator).get_attribute("value")
        ) == quantity

    def complete_sale(self):
        self.click(self.COMPLETE_SALE)
        self.accept_confirmation()

        self.wait_for_text(
            "Sale completed successfully"
        )

        receipt = self.visible(self.RECEIPT_LINK)

        path = urlparse(
            receipt.get_attribute("href")
        ).path

        return int(path.rstrip("/").split("/")[-1])

    def open_receipt(self, sale_id):
        self.click(self.RECEIPT_LINK)
        self.wait_for_path(f"/sales/my/{sale_id}")
        return self.visible(self.RECEIPT)

    def history_row(self, sale_id, own=True):
        self.open("/sales/my" if own else "/sales")

        return self.visible((
            By.XPATH,
            f"//tbody/tr[td[normalize-space(.)='#{sale_id}']]"
        ))

    def receipt_item(self, sku):
        return self.visible((
            By.XPATH,
            f"//*[@id='sale-receipt']//tbody/tr"
            f"[contains(., '{sku}')]"
        ))
