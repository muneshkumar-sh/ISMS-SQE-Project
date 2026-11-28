from datetime import date

import pytest

from selenium.webdriver.common.by import By

from pages.products_page import ProductsPage
from pages.sales_page import SalesPage
from pages.reports_page import ReportsPage


pytestmark = [
    pytest.mark.regression,
    pytest.mark.sales
]


@pytest.fixture
def sale_data(owner_session, unique_suffix):
    sku = f"SALE-{unique_suffix}"
    name = f"Sale Product {unique_suffix}"

    products = ProductsPage(
        owner_session.driver,
        owner_session.base_url
    )

    products.load()

    products.create_product(
        sku,
        name,
        price=500,
        quantity=20,
        threshold=5
    )

    sales = SalesPage(
        owner_session.driver,
        owner_session.base_url
    )

    return {
        "sku": sku,
        "name": name,
        "price": 500,
        "initial_stock": 20,
        "sale_quantity": 3,
        "expected_total": 1500,
        "sales": sales
    }


def perform_sale(data):
    sales = data["sales"]

    sales.load()

    sales.add_product(
        data["sku"],
        data["name"]
    )

    sales.set_quantity(
        data["name"],
        data["sale_quantity"]
    )

    return sales.complete_sale()


def test_e2e_20_create_sale(sale_data):
    sales = sale_data["sales"]

    sale_id = perform_sale(sale_data)

    assert sale_id > 0

    sales.wait_for_text("Your cart is empty")

    row = sales.history_row(
        sale_id,
        own=False
    )

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert cells[0] == f"#{sale_id}"
    assert cells[3] == "1"
    assert cells[4] == "3"
    assert "1500.00" in cells[5].replace(",", "")


def test_e2e_21_stock_deduction(
    owner_session, sale_data
):
    reports = ReportsPage(
        owner_session.driver,
        owner_session.base_url
    )

    reports.load()

    before = reports.product_row(
        sale_data["sku"]
    )

    before_cells = before.find_elements(
        By.TAG_NAME, "td"
    )

    assert before_cells[3].text.strip() == "20"

    sale_id = perform_sale(sale_data)

    assert sale_id > 0

    reports.load()

    after = reports.product_row(
        sale_data["sku"]
    )

    after_cells = after.find_elements(
        By.TAG_NAME, "td"
    )

    expected_stock = (
        sale_data["initial_stock"]
        - sale_data["sale_quantity"]
    )

    assert int(
        after_cells[3].text.strip()
    ) == expected_stock

    assert "8500.00" in (
        after_cells[6].text.replace(",", "")
    )


def test_e2e_22_sales_receipt(sale_data):
    sales = sale_data["sales"]

    sale_id = perform_sale(sale_data)

    receipt = sales.open_receipt(sale_id)

    assert "Sales Receipt" in receipt.text
    assert f"#{sale_id}" in receipt.text

    row = sales.receipt_item(
        sale_data["sku"]
    )

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert sale_data["name"] in cells[0]
    assert sale_data["sku"] in cells[0]
    assert cells[1] == "3"
    assert "500.00" in cells[2].replace(",", "")
    assert "1500.00" in cells[3].replace(",", "")

    assert "1500.00" in receipt.text.replace(",", "")

    print_button = sales.visible((
        By.XPATH,
        "//button[contains(normalize-space(.), 'Print')]"
    ))

    assert print_button.is_enabled()


def test_e2e_23_personal_sales_history(
    owner_session, sale_data
):
    sales = sale_data["sales"]

    sale_id = perform_sale(sale_data)

    row = sales.history_row(
        sale_id,
        own=True
    )

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert cells[0] == f"#{sale_id}"
    assert cells[2] == "1"
    assert cells[3] == "3"
    assert "1500.00" in cells[4].replace(",", "")

    receipt_link = row.find_element(
        By.LINK_TEXT, "View Receipt"
    )

    assert receipt_link.get_attribute("href").endswith(
        f"/sales/my/{sale_id}"
    )

    # Verify inclusion in the selected sales report period.
    reports = ReportsPage(
        owner_session.driver,
        owner_session.base_url
    )

    reports.load()
    reports.select_report("Sales Report")

    today = date.today().isoformat()

    reports.generate_sales_report(today, today)
    reports.wait_until_ready()

    report_row = reports.sale_row(sale_id)

    assert f"#{sale_id}" in report_row.text
    assert "1500.00" in report_row.text.replace(",", "")
