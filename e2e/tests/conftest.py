import os
from uuid import uuid4

import pytest

from pages.login_page import LoginPage


@pytest.fixture
def owner_session(driver, base_url, timeout, credentials):
    if os.getenv("ISMS_ALLOW_MUTATIONS", "").lower() != "true":
        pytest.fail(
            "Functional testing requires an isolated database "
            "and ISMS_ALLOW_MUTATIONS=true."
        )

    page = LoginPage(driver, base_url, timeout)
    page.login_as(credentials, "owner")

    return page


@pytest.fixture
def unique_suffix():
    return uuid4().hex[:10]
