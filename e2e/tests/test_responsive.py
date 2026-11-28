import pytest

from selenium.webdriver.common.by import By

from pages.base_page import BasePage
from pages.login_page import LoginPage


pytestmark = pytest.mark.regression


def test_e2e_29_responsive_ui(
    driver, base_url, credentials, timeout
):
    driver.set_window_size(390, 844)

    login = LoginPage(driver, base_url, timeout)
    login.load()

    assert login.visible(login.USERNAME).is_displayed()
    assert login.visible(login.PASSWORD).is_displayed()
    assert login.visible(login.SUBMIT).is_enabled()

    owner = credentials["owner"]

    login.submit(
        owner["username"],
        owner["password"]
    )

    login.wait_for_path("/dashboard")

    page = BasePage(driver, base_url, timeout)

    routes = [
        ("/dashboard", "Total Stock Alerts"),
        ("/products", "Products"),
        ("/stock", "Stock Management"),
        ("/sales/new", "Create New Sale"),
        ("/reports", "Reports and Analytics")
    ]

    for path, expected_text in routes:
        page.open(path)
        page.wait_for_path(path)
        page.wait_for_text(expected_text)

        dimensions = driver.execute_script("""
            return {
                viewport: document.documentElement.clientWidth,
                content: document.documentElement.scrollWidth
            };
        """)

        print(f"{path}: {dimensions}")

        assert dimensions["viewport"] < 768, (
            "Browser is not using a mobile-sized viewport"
        )

        assert dimensions["content"] <= (
            dimensions["viewport"] + 2
        ), f"Horizontal page overflow on {path}: {dimensions}"

    driver.set_window_size(1440, 1000)

    page.open("/dashboard")
    page.wait_for_text("Total Stock Alerts")

    navigation = page.visible((
        By.CSS_SELECTOR,
        'nav[aria-label="Main navigation"]'
    ))

    assert navigation.is_displayed()
