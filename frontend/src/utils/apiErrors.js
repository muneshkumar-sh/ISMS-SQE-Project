
export function getErrorMessage(
  error,
  fallback = "Something went wrong. Please try again."
) {
  if (error?.code === "ECONNABORTED") {
    return "Request timed out. Please try again.";
  }

  if (!error?.response) {
    return "Unable to connect to the server. Please check your connection.";
  }

  const { status, data } = error.response;

  if (status >= 500) {
    return "A server error occurred. Please try again.";
  }

  if (typeof data?.message === "string" && data.message) {
    return data.message;
  }

  switch (status) {
    case 400:
      return "Invalid request. Please check your input.";

    case 401:
      return "Authentication required. Please login.";

    case 403:
      return "Access denied.";

    case 404:
      return "Requested record was not found.";

    case 409:
      return "The request conflicts with existing data.";

    default:
      return fallback;
  }
}

export function getFieldErrors(error) {
  const errors = error?.response?.data?.errors;

  if (
    errors &&
    typeof errors === "object" &&
    !Array.isArray(errors)
  ) {
    return errors;
  }

  return {};
}

export function isSessionExpired(error) {
  const status = error?.response?.status;
  const message = error?.response?.data?.message;

  return (
    status === 401 ||
    (
      status === 403 &&
      [
        "Authentication required. Please login.",
        "Session expired. Please login again.",
      ].includes(message)
    )
  );
}
