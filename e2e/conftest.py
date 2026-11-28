import os
from pathlib import Path

import pytest
from dotenv import load_dotenv
from selenium import webdriver

ROOT = Path(__file__).resolve().parent

load_dotenv(ROOT / ".env")


@pytest.fixture(scope="session")
def base_url():
    return os.getenv(
        "ISMS_BASE_URL",
        "http://localhost:5173"
    ).rstrip("/")


@pytest.fixture(scope="session")
def timeout():
    return int(os.getenv("ISMS_TIMEOUT", "15"))


@pytest.fixture(scope="session")
def credentials():
    accounts = {}

    for role in ("owner", "manager", "staff"):
        prefix = f"ISMS_{role.upper()}"

        accounts[role] = {
            "username": os.getenv(f"{prefix}_USERNAME", ""),
            "password": os.getenv(f"{prefix}_PASSWORD", "")
        }

    return accounts


def pytest_addoption(parser):
    parser.addoption(
        "--browser",
        action="store",
        default=None,
        choices=["chrome", "firefox"]
    )

    parser.addoption(
        "--headless",
        action="store_true",
        default=False
    )


@pytest.fixture
def driver(request):
    browser = (
        request.config.getoption("--browser")
        or os.getenv("ISMS_BROWSER", "chrome")
    ).lower()

    headless = (
        request.config.getoption("--headless")
        or os.getenv("ISMS_HEADLESS", "false").lower() == "true"
    )

    if browser == "chrome":
        options = webdriver.ChromeOptions()

        if headless:
            options.add_argument("--headless=new")

        browser_driver = webdriver.Chrome(options=options)

    elif browser == "firefox":
        options = webdriver.FirefoxOptions()

        if headless:
            options.add_argument("-headless")

        browser_driver = webdriver.Firefox(options=options)

    else:
        pytest.fail(f"Unsupported browser: {browser}")

    browser_driver.set_window_size(1440, 1000)
    browser_driver.set_page_load_timeout(30)

    yield browser_driver

    browser_driver.quit()


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    outcome = yield
    report = outcome.get_result()

    if report.when == "call" and report.failed:
        browser_driver = item.funcargs.get("driver")

        if browser_driver:
            directory = ROOT / "screenshots"
            directory.mkdir(exist_ok=True)

            filename = "".join(
                c if c.isalnum() or c in "-_" else "_"
                for c in item.nodeid
            )

            try:
                browser_driver.save_screenshot(
                    str(directory / f"{filename}.png")
                )
            except Exception:
                pass
