from selenium.webdriver.common.by import By

from pages.base_page import BasePage


class LoginPage(BasePage):

    USERNAME = (
        By.CSS_SELECTOR,
        'input[name="username"], input[id="username"], '
        'form input[type="text"]'
    )

    PASSWORD = (
        By.CSS_SELECTOR,
        'form input[type="password"]'
    )

    SUBMIT = (
        By.CSS_SELECTOR,
        'form button[type="submit"]'
    )

    NAVIGATION = (
        By.CSS_SELECTOR,
        'nav[aria-label="Main navigation"]'
    )

    def load(self):
        self.open("/login")
        self.visible(self.USERNAME)
        self.visible(self.PASSWORD)

    def submit(self, username, password):
        self.fill(self.USERNAME, username)
        self.fill(self.PASSWORD, password)
        self.click(self.SUBMIT)

    def login(self, username, password):
        self.load()
        self.submit(username, password)
        self.wait_for_path("/dashboard")
        self.visible(self.NAVIGATION)

    def login_as(self, credentials, role):
        account = credentials[role]

        assert account["username"], (
            f"Missing {role} username in .env"
        )

        assert account["password"], (
            f"Missing {role} password in .env"
        )

        self.login(
            account["username"],
            account["password"]
        )

    def logout(self):
        buttons = self.driver.find_elements(
            By.XPATH,
            '//button[contains('
            'translate(normalize-space(.),'
            '"ABCDEFGHIJKLMNOPQRSTUVWXYZ",'
            '"abcdefghijklmnopqrstuvwxyz"),'
            '"logout")]'
        )

        visible_buttons = [
            button for button in buttons
            if button.is_displayed()
        ]

        if not visible_buttons:
            menu_buttons = self.driver.find_elements(
                By.XPATH,
                '//header//button | '
                '//button[@aria-haspopup="menu"]'
            )

            for button in menu_buttons:
                if not button.is_displayed():
                    continue

                label = (
                    button.get_attribute("aria-label") or ""
                ).lower()

                if "navigation" in label or "sidebar" in label:
                    continue

                button.click()

                candidates = self.driver.find_elements(
                    By.XPATH,
                    '//button[contains(normalize-space(.), "Logout") '
                    'or contains(normalize-space(.), "Sign Out") '
                    'or contains(normalize-space(.), "Log out")]'
                )

                visible_buttons = [
                    candidate for candidate in candidates
                    if candidate.is_displayed()
                ]

                if visible_buttons:
                    break

        assert visible_buttons, "Logout button not found"

        visible_buttons[0].click()

        self.wait_for_path("/login")
        self.visible(self.USERNAME)
