async function requestNetwork(path, options) {
  try {
    return await fetch(path, options);
  } catch (error) {
    if (error instanceof TypeError) {
      throw new Error(
        "Không thể kết nối máy chủ. Vui lòng kiểm tra kết nối và thử lại.",
      );
    }
    throw error;
  }
}

export async function api(path, options = {}) {
  const method = options.method || "GET";
  const headers = { "X-Requested-With": "XMLHttpRequest", ...options.headers };
  if (!["GET", "HEAD"].includes(method)) {
    const response = await requestNetwork("/api/v1/csrf", {
      credentials: "same-origin",
    });
    if (!response.ok)
      throw new Error("Không thể xác thực yêu cầu. Vui lòng tải lại trang.");
    const csrf = await response.json();
    headers[csrf.headerName] = csrf.token;
  }
  if (
    options.body &&
    !(options.body instanceof FormData) &&
    typeof options.body !== "string"
  ) {
    headers["Content-Type"] = "application/json";
    options = { ...options, body: JSON.stringify(options.body) };
  }
  const response = await requestNetwork(path, {
    ...options,
    method,
    headers,
    credentials: "same-origin",
  });
  if (!response.ok) {
    let error;
    try {
      error = await response.json();
    } catch {
      /* not a JSON error */
    }
    const message =
      error?.fieldErrors && Object.keys(error.fieldErrors).length
        ? Object.values(error.fieldErrors).join(". ")
        : error?.message;
    throw new Error(
      message ||
        (response.status === 401
          ? "Vui lòng đăng nhập."
          : `Không thể xử lý yêu cầu (${response.status}).`),
    );
  }
  if (
    response.status === 204 ||
    (response.status === 201 && !response.headers.get("content-type"))
  )
    return null;
  const type = response.headers.get("content-type") || "";
  return type.includes("application/json") ? response.json() : null;
}

export async function login(email, password) {
  const csrf = await api("/api/v1/csrf");
  const body = new URLSearchParams({ username: email, password });
  const res = await requestNetwork("/login", {
    method: "POST",
    body,
    headers: {
      [csrf.headerName]: csrf.token,
      "X-Requested-With": "XMLHttpRequest",
    },
    credentials: "same-origin",
  });
  if (res.status === 429)
    throw new Error("Bạn đã đăng nhập sai nhiều lần. Vui lòng thử lại sau.");
  if (!res.ok || res.url.includes("error"))
    throw new Error("Email hoặc mật khẩu không chính xác.");
  return api("/api/v1/session");
}
