from selenium.webdriver.common.by import By

from pages.base_page import BasePage


class ReportsPage(BasePage):

    PRINT_AREA = (By.ID, "report-print-area")

    PRINT_BUTTON = (
        By.XPATH,
        "//button[normalize-space(.)='Print Report']"
    )

    def load(self):
        self.open("/reports")
        self.wait_until_ready()

    def wait_until_ready(self):
        self.visible(self.PRINT_AREA)
        self.clickable(self.PRINT_BUTTON)

    def select_report(self, title):
        self.click((
            By.XPATH,
            f"//button[h2[normalize-space(.)='{title}']]"
        ))
        self.wait_until_ready()

    def product_row(self, sku):
        return self.visible((
            By.XPATH,
            f"//*[@id='report-print-area']//tbody/tr"
            f"[td[normalize-space(.)='{sku}']]"
        ))

    def set_date(self, element_id, value):
        element = self.visible((By.ID, element_id))

        self.driver.execute_script(
            """
            const input = arguments[0];
            const setter = Object.getOwnPropertyDescriptor(
                HTMLInputElement.prototype, 'value'
            ).set;

            setter.call(input, arguments[1]);

            input.dispatchEvent(
                new Event('input', {bubbles: true})
            );

            input.dispatchEvent(
                new Event('change', {bubbles: true})
            );
            """,
            element,
            value
        )

        assert element.get_attribute("value") == value

    def generate_sales_report(self, start_date, end_date):
        self.set_date("report-start-date", start_date)
        self.set_date("report-end-date", end_date)

        self.click((
            By.XPATH,
            "//button[normalize-space(.)='Generate Report']"
        ))

    def sale_row(self, sale_id):
        return self.visible((
            By.XPATH,
            f"//*[@id='report-print-area']//tbody/tr"
            f"[td[normalize-space(.)='#{sale_id}']]"
        ))
