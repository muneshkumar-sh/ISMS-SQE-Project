import pytest

from selenium.webdriver.common.by import By

from pages.products_page import ProductsPage


pytestmark = [
    pytest.mark.regression,
    pytest.mark.inventory
]


@pytest.fixture
def products_page(owner_session):
    page = ProductsPage(
        owner_session.driver,
        owner_session.base_url
    )
    page.load()
    return page


def test_prd_01_create_product(products_page, unique_suffix):
    sku = f"E2E-{unique_suffix}"
    name = f"Test Product {unique_suffix}"

    products_page.create_product(
        sku, name, price=500, quantity=20, threshold=5
    )

    products_page.refresh()
    products_page.search(sku)

    row = products_page.row(sku)
    cells = row.find_elements(By.TAG_NAME, "td")

    assert name in cells[0].text
    assert "500.00" in cells[1].text
    assert cells[2].text == "20"
    assert cells[3].text == "5"


def test_prd_02_search_product(products_page, unique_suffix):
    sku = f"E2E-{unique_suffix}"
    name = f"Search Product {unique_suffix}"

    products_page.create_product(sku, name)

    products_page.search(name)
    assert name in products_page.row(sku).text

    products_page.search(sku)
    assert sku in products_page.row(sku).text

    products_page.search(f"MISSING-{unique_suffix}")
    products_page.wait_for_text("No products found")


def test_prd_03_update_product(products_page, unique_suffix):
    sku = f"E2E-{unique_suffix}"
    name = f"Original Product {unique_suffix}"
    new_name = f"Updated Product {unique_suffix}"

    products_page.create_product(sku, name)

    products_page.edit_product(
        name, new_name, new_price=750
    )

    products_page.refresh()
    products_page.search(sku)

    row = products_page.row(sku)
    cells = row.find_elements(By.TAG_NAME, "td")

    assert new_name in cells[0].text
    assert "750.00" in cells[1].text
    assert products_page.quantity(sku) == 20


def test_prd_04_duplicate_sku(products_page, unique_suffix):
    sku = f"E2E-{unique_suffix}"

    products_page.create_product(sku, "Original Product")

    products_page.open_create()
    products_page.submit_create(sku, "Duplicate Product")

    products_page.wait.until(
        lambda driver: any(
            text in products_page.body_text().lower()
            for text in (
                "already exists",
                "already in use",
                "duplicate",
                "already taken"
            )
        )
    )

    products_page.refresh()
    products_page.search(sku)

    row = products_page.row(sku)

    assert "Original Product" in row.text
    assert "Duplicate Product" not in row.text

    assert len(
        products_page.driver.find_elements(
            By.CSS_SELECTOR, "tbody tr"
        )
    ) == 1


def test_prd_05_invalid_product(products_page, unique_suffix):
    sku = f"E2E-{unique_suffix}"

    products_page.open_create()

    products_page.submit_create(
        sku,
        "Invalid Price Product",
        price=-100,
        quantity=20
    )

    products_page.wait.until(
        lambda driver: driver.execute_script(
            """
            const input = document.getElementById(
                'product-price'
            );

            return input && (
                !input.validity.valid ||
                input.getAttribute('aria-invalid') === 'true'
            );
            """
        )
    )

    products_page.refresh()
    products_page.search(sku)

    products_page.wait_for_text("No products found")
