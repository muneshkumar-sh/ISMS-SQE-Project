import pytest

from selenium.webdriver.common.by import By

from pages.products_page import ProductsPage
from pages.reports_page import ReportsPage


pytestmark = [
    pytest.mark.regression,
    pytest.mark.reports
]


@pytest.fixture
def reports_page(owner_session):
    return ReportsPage(
        owner_session.driver,
        owner_session.base_url
    )


def create_product(owner_session, sku, quantity):
    products = ProductsPage(
        owner_session.driver,
        owner_session.base_url
    )

    products.load()

    products.create_product(
        sku,
        f"Report Product {sku}",
        price=500,
        quantity=quantity,
        threshold=5
    )


def test_e2e_25_inventory_report(
    owner_session, reports_page, unique_suffix
):
    sku = f"RPT-{unique_suffix}"

    create_product(owner_session, sku, 20)

    reports_page.load()

    row = reports_page.product_row(sku)

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert cells[0] == sku
    assert f"Report Product {sku}" in cells[1]
    assert "500.00" in cells[2]
    assert cells[3] == "20"
    assert cells[4] == "5"
    assert cells[5] == "In Stock"
    assert "10000.00" in cells[6].replace(",", "")

    assert reports_page.visible(
        reports_page.PRINT_BUTTON
    ).is_enabled()


def test_e2e_26_low_stock_report(
    owner_session, reports_page, unique_suffix
):
    low_sku = f"LOW-{unique_suffix}"
    normal_sku = f"NORMAL-{unique_suffix}"

    create_product(owner_session, low_sku, 5)
    create_product(owner_session, normal_sku, 20)

    reports_page.load()
    reports_page.select_report("Low Stock Report")

    row = reports_page.visible((
        By.XPATH,
        f"//*[@id='report-print-area']//tbody/tr"
        f"[contains(., '{low_sku}')]"
    ))

    assert low_sku in row.text
    assert "Low Stock" in row.text

    report = reports_page.visible(
        reports_page.PRINT_AREA
    )

    assert normal_sku not in report.text
    assert "Restocking Required" in report.text


def test_e2e_27_sales_report_date_filter(reports_page):
    reports_page.load()
    reports_page.select_report("Sales Report")

    reports_page.generate_sales_report(
        "2000-01-01",
        "2000-01-02"
    )

    reports_page.wait_until_ready()

    report = reports_page.visible(
        reports_page.PRINT_AREA
    )

    assert "2000-01-01 to 2000-01-02" in report.text

    assert (
        "No sales recorded during the selected period."
        in report.text
    )

    assert not report.find_elements(
        By.CSS_SELECTOR, "tbody tr"
    )


def test_e2e_28_invalid_date_range(reports_page):
    reports_page.load()
    reports_page.select_report("Sales Report")

    original_report = reports_page.visible(
        reports_page.PRINT_AREA
    ).text

    reports_page.generate_sales_report(
        "2026-12-31",
        "2026-01-01"
    )

    reports_page.wait_for_text(
        "Start date cannot be after end date."
    )

    assert not reports_page.visible(
        reports_page.PRINT_BUTTON
    ).is_enabled()

    assert reports_page.visible(
        reports_page.PRINT_AREA
    ).text == original_report
