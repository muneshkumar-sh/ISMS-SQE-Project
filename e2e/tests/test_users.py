import pytest

from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select

from pages.users_page import UsersPage


pytestmark = pytest.mark.regression


@pytest.fixture
def users_page(owner_session):
    page = UsersPage(
        owner_session.driver,
        owner_session.base_url
    )
    page.load()
    return page


def test_usr_01_create_user(users_page, unique_suffix):
    username = f"e2e_{unique_suffix}"
    full_name = f"Test User {unique_suffix}"

    users_page.create_user(username, full_name)

    users_page.refresh()
    users_page.search(username)

    row = users_page.row(username)
    cells = row.find_elements(By.TAG_NAME, "td")

    assert full_name in cells[0].text
    assert username in cells[0].text
    assert cells[1].text == "STAFF"
    assert cells[2].text == "Active"


def test_usr_02_duplicate_username(users_page, unique_suffix):
    username = f"e2e_{unique_suffix}"

    users_page.create_user(username, "Original User")

    users_page.open_create()
    users_page.submit_create(username, "Duplicate User")

    users_page.wait.until(
        lambda driver: any(
            text in users_page.body_text().lower()
            for text in (
                "already exists",
                "already taken",
                "already in use",
                "duplicate",
                "already registered"
            )
        )
    )

    users_page.refresh()
    users_page.search(username)

    row = users_page.row(username)

    assert "Original User" in row.text
    assert "Duplicate User" not in row.text

    assert len(
        users_page.driver.find_elements(
            By.CSS_SELECTOR, "tbody tr"
        )
    ) == 1


def test_usr_03_update_user(users_page, unique_suffix):
    username = f"e2e_{unique_suffix}"

    users_page.create_user(username, "Original Name")
    users_page.edit_user(username, "Updated Test Name")

    users_page.refresh()
    users_page.search(username)

    row = users_page.row(username)

    assert "Updated Test Name" in row.text
    assert "Original Name" not in row.text


def test_usr_04_account_status(users_page, unique_suffix):
    username = f"e2e_{unique_suffix}"

    users_page.create_user(username, "Status Test User")

    users_page.set_status(username, False)

    users_page.refresh()
    users_page.search(username)

    cells = users_page.row(username).find_elements(
        By.TAG_NAME, "td"
    )

    assert cells[2].text == "Inactive"

    users_page.set_status(username, True)

    users_page.refresh()
    users_page.search(username)

    cells = users_page.row(username).find_elements(
        By.TAG_NAME, "td"
    )

    assert cells[2].text == "Active"


def test_usr_05_search_and_filter(users_page, unique_suffix):
    username = f"e2e_{unique_suffix}"

    users_page.create_user(
        username, "Filter Test User", "STAFF"
    )

    users_page.search(username)

    assert username in users_page.row(username).text

    role_filter = Select(
        users_page.visible((By.ID, "role-filter"))
    )

    role_filter.select_by_value("MANAGER")
    users_page.wait_for_text("No users found")

    role_filter.select_by_value("STAFF")

    assert username in users_page.row(username).text

    users_page.search(f"missing_{unique_suffix}")
    users_page.wait_for_text("No users found")
