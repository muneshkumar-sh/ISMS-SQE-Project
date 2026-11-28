import pytest

from pages.login_page import LoginPage


pytestmark = pytest.mark.security


@pytest.fixture
def login_page(driver, base_url, timeout):
    return LoginPage(driver, base_url, timeout)


def test_owner_navigation(login_page, credentials):
    login_page.login_as(credentials, "owner")

    expected = {
        "Dashboard",
        "User Management",
        "Products",
        "Stock Management",
        "Low Stock",
        "New Sale",
        "All Sales",
        "My Sales",
        "Reports"
    }

    assert expected.issubset(
        set(login_page.navigation_links())
    )


def test_manager_navigation(login_page, credentials):
    login_page.login_as(credentials, "manager")

    links = login_page.navigation_links()

    assert "User Management" not in links
    assert "Products" in links
    assert "Stock Management" in links
    assert "All Sales" in links
    assert "Reports" in links


def test_e2e_09_manager_users_restriction(
    login_page, credentials
):
    login_page.login_as(credentials, "manager")

    login_page.open("/users")
    login_page.wait_for_path("/forbidden")


def test_staff_navigation(login_page, credentials):
    login_page.login_as(credentials, "staff")

    links = set(login_page.navigation_links())

    allowed = {
        "Dashboard",
        "Products",
        "Low Stock",
        "New Sale",
        "My Sales"
    }

    restricted = {
        "User Management",
        "Stock Management",
        "All Sales",
        "Reports"
    }

    assert allowed.issubset(links)
    assert restricted.isdisjoint(links)


@pytest.mark.parametrize(
    "path",
    [
        "/users",
        "/stock",
        "/stock/history",
        "/reports",
        "/sales/1"
    ]
)
def test_e2e_24_staff_restricted_routes(
    login_page, credentials, path
):
    login_page.login_as(credentials, "staff")

    login_page.open(path)
    login_page.wait_for_path("/forbidden")


def test_staff_sales_redirect(
    login_page, credentials
):
    login_page.login_as(credentials, "staff")

    login_page.open("/sales")
    login_page.wait_for_path("/sales/my")


def test_e2e_30_unknown_route(
    login_page, credentials
):
    login_page.login_as(credentials, "owner")

    login_page.open("/unknown-e2e-route")

    login_page.wait.until(
        lambda driver:
        "404" in login_page.body_text()
        or "page not found" in login_page.body_text().lower()
    )
