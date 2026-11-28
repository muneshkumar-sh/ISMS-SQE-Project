from uuid import uuid4

import pytest

from selenium.webdriver.common.by import By

from pages.login_page import LoginPage


pytestmark = pytest.mark.security


@pytest.fixture
def login_page(driver, base_url, timeout):
    return LoginPage(driver, base_url, timeout)


@pytest.mark.smoke
def test_e2e_01_valid_login(login_page, credentials):
    login_page.login_as(credentials, "owner")

    assert "Dashboard" in login_page.navigation_links()


def test_e2e_02_invalid_login(login_page):
    login_page.load()

    login_page.submit(
        f"invalid_{uuid4().hex[:10]}",
        "InvalidPassword123!"
    )

    login_page.wait.until(
        lambda driver: any(
            message in login_page.body_text().lower()
            for message in (
                "invalid",
                "incorrect",
                "bad credentials",
                "login failed",
                "authentication failed",
                "access denied"
            )
        )
    )

    login_page.wait_for_path("/login")

    assert login_page.visible(
        login_page.USERNAME
    ).is_displayed()


def test_e2e_03_session_persistence(
    login_page, credentials
):
    login_page.login_as(credentials, "owner")

    login_page.refresh()

    login_page.wait_for_path("/dashboard")

    assert "Dashboard" in login_page.navigation_links()


def test_e2e_04_logout(login_page, credentials):
    login_page.login_as(credentials, "owner")

    login_page.logout()

    login_page.open("/dashboard")
    login_page.wait_for_path("/login")

    assert login_page.visible(
        login_page.USERNAME
    ).is_displayed()


@pytest.mark.parametrize(
    "path",
    [
        "/dashboard",
        "/products",
        "/users",
        "/stock",
        "/sales/new",
        "/reports"
    ]
)
def test_e2e_05_unauthenticated_route(
    login_page, path
):
    login_page.open(path)
    login_page.wait_for_path("/login")

    assert login_page.visible(
        login_page.USERNAME
    ).is_displayed()
