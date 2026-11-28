import pytest

from selenium.webdriver.common.by import By

from pages.products_page import ProductsPage
from pages.stock_page import StockPage


pytestmark = [
    pytest.mark.regression,
    pytest.mark.inventory
]


@pytest.fixture
def stock_product(owner_session, unique_suffix):
    sku = f"STK-{unique_suffix}"
    name = f"Stock Test {unique_suffix}"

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

    assert products.quantity(sku) == 20

    stock = StockPage(
        owner_session.driver,
        owner_session.base_url
    )

    stock.load()

    return stock, sku, name


def test_stk_01_stock_in(stock_product):
    stock, sku, name = stock_product

    stock.move_stock(
        "Stock In",
        sku,
        10,
        "Selenium stock-in test",
        30
    )


def test_stk_02_stock_out(stock_product):
    stock, sku, name = stock_product

    stock.move_stock(
        "Stock Out",
        sku,
        3,
        "Selenium stock-out test",
        17
    )


def test_stk_03_insufficient_stock(stock_product):
    stock, sku, name = stock_product

    stock.submit_movement(
        "Stock Out",
        sku,
        25,
        "Selenium insufficient stock test"
    )

    stock.wait_for_text("Insufficient stock")

    quantity_input = stock.visible((
        By.ID,
        "stock-quantity"
    ))

    assert quantity_input.get_attribute(
        "aria-invalid"
    ) == "true"

    assert stock.persisted_quantity(sku) == 20


def test_stk_04_stock_adjustment(stock_product):
    stock, sku, name = stock_product

    stock.move_stock(
        "Stock Adjustment",
        sku,
        -5,
        "Selenium inventory correction",
        15
    )


def test_stk_05_movement_history(stock_product):
    stock, sku, name = stock_product

    reason = f"History verification {sku}"

    stock.move_stock(
        "Stock In",
        sku,
        10,
        reason,
        30
    )

    stock.open_history(sku)

    row = stock.movement_row(reason)

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert "Stock In" in cells
    assert reason in cells
    assert "+10" in cells
    assert "20" in cells
    assert "30" in cells


def test_stk_06_low_stock_alert(stock_product):
    stock, sku, name = stock_product

    stock.move_stock(
        "Stock Out",
        sku,
        15,
        "Selenium low-stock threshold test",
        5
    )

    stock.open_low_stock()

    row = stock.low_stock_row(sku)

    assert sku in row.text
    assert name in row.text

    cells = [
        cell.text.strip()
        for cell in row.find_elements(By.TAG_NAME, "td")
    ]

    assert "5" in cells
    assert "Low Stock" in row.text
