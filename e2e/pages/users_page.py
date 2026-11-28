from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select

from pages.base_page import BasePage


class UsersPage(BasePage):

    def load(self):
        self.open("/users")
        self.visible((By.ID, "user-search"))

    def button(self, text):
        self.click((
            By.XPATH,
            f"//button[normalize-space(.)='{text}']"
        ))

    def search(self, value):
        self.fill((By.ID, "user-search"), value)

    def row(self, username):
        return self.visible((
            By.XPATH,
            f"//tbody/tr[td//p[normalize-space(.)='{username}']]"
        ))

    def open_create(self):
        self.button("Add User")
        self.visible((By.ID, "user-username"))

    def submit_create(self, username, full_name, role="STAFF"):
        self.fill((By.ID, "user-full-name"), full_name)
        self.fill((By.ID, "user-username"), username)

        Select(
            self.visible((By.ID, "user-role"))
        ).select_by_value(role)

        self.fill(
            (By.ID, "user-password"),
            "E2eTestPassword123!"
        )

        self.button("Create User")

    def create_user(self, username, full_name, role="STAFF"):
        self.open_create()
        self.submit_create(username, full_name, role)
        self.wait_for_text("User created successfully.")
        self.search(username)
        return self.row(username)

    def edit_user(self, username, full_name):
        self.click((
            By.CSS_SELECTOR,
            f'button[aria-label="Edit {username}"]'
        ))

        self.fill((By.ID, "user-full-name"), full_name)
        self.button("Save Changes")
        self.wait_for_text("User updated successfully.")

    def set_status(self, username, active):
        action = "Activate" if active else "Deactivate"

        self.click((
            By.CSS_SELECTOR,
            f'button[aria-label="{action} {username}"]'
        ))

        self.accept_confirmation()

        expected = (
            "User activated successfully."
            if active
            else "User deactivated successfully."
        )

        self.wait_for_text(expected)

        status = "Active" if active else "Inactive"

        self.wait.until(
            lambda driver: self.row(username)
            .find_elements(By.TAG_NAME, "td")[2].text == status
        )
