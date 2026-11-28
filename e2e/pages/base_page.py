from urllib.parse import urlparse

from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC


class BasePage:

    def __init__(self, driver, base_url, timeout=15):
        self.driver = driver
        self.base_url = base_url
        self.wait = WebDriverWait(driver, timeout)

    def open(self, path):
        self.driver.get(f"{self.base_url}{path}")

    def visible(self, locator):
        return self.wait.until(
            EC.visibility_of_element_located(locator)
        )

    def clickable(self, locator):
        return self.wait.until(
            EC.element_to_be_clickable(locator)
        )

    def click(self, locator):
        self.clickable(locator).click()

    def fill(self, locator, value):
        element = self.visible(locator)
        element.clear()
        element.send_keys(str(value))

    def wait_for_path(self, path):
        self.wait.until(
            lambda driver:
            urlparse(driver.current_url).path == path
        )

    def wait_for_text(self, text):
        self.wait.until(
            lambda driver:
            text.lower() in driver.find_element(
                By.TAG_NAME, "body"
            ).text.lower()
        )

    def body_text(self):
        return self.driver.find_element(
            By.TAG_NAME, "body"
        ).text

    def accept_confirmation(self):
        self.wait.until(
            EC.alert_is_present()
        ).accept()

    def refresh(self):
        self.driver.refresh()

    def navigation_links(self):
        navigation = self.visible(
            (By.CSS_SELECTOR, 'nav[aria-label="Main navigation"]')
        )

        return [
            link.text.strip()
            for link in navigation.find_elements(
                By.TAG_NAME, "a"
            )
            if link.is_displayed()
        ]
