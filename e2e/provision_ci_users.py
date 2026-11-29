import os

from selenium import webdriver

from pages.login_page import LoginPage
from pages.users_page import UsersPage


def main():
    if os.getenv("ISMS_ALLOW_MUTATIONS", "").lower() != "true":
        raise RuntimeError("Isolated test environment required.")

    base_url = os.environ["ISMS_BASE_URL"]
    timeout = int(os.getenv("ISMS_TIMEOUT", "30"))

    options = webdriver.ChromeOptions()
    options.add_argument("--headless=new")

    driver = webdriver.Chrome(options=options)

    try:
        driver.set_window_size(1440, 1000)

        login = LoginPage(driver, base_url, timeout)

        login.login(
            os.environ["ISMS_OWNER_USERNAME"],
            os.environ["ISMS_OWNER_PASSWORD"]
        )

        users = UsersPage(driver, base_url, timeout)

        for role in ("MANAGER", "STAFF"):
            users.load()

            username = os.environ[f"ISMS_{role}_USERNAME"]

            users.create_user(
                username,
                f"CI {role.title()}",
                role
            )

            print(f"{role} test account created successfully.")

    finally:
        driver.quit()


if __name__ == "__main__":
    main()
