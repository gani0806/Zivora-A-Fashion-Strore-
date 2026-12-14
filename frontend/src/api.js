const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || "").replace(
  /\/+$/,
  "",
);

async function request(path, options = {}) {
  const { headers: requestHeaders, ...requestOptions } = options;
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      Accept: "application/json",
      ...(requestOptions.body ? { "Content-Type": "application/json" } : {}),
      ...requestHeaders,
    },
    ...requestOptions,
  });

  let data;
  try {
    data = await response.json();
  } catch (error) {
    if (!(error instanceof SyntaxError)) throw error;
    if (!response.ok) {
      throw new Error(`Request failed with status ${response.status}.`);
    }
    throw new Error("The server returned an invalid response.");
  }

  if (!response.ok) {
    throw new Error(
      data.message || data.detail || `Request failed with status ${response.status}.`,
    );
  }

  return data;
}

export async function getBackendMessage(signal) {
  const data = await request("/api/status", { signal });
  if (typeof data.message !== "string" || data.message.length === 0) {
    throw new Error("Backend response did not contain a message.");
  }

  return data.message;
}

export function getProducts(signal) {
  return request("/api/products", { signal }).then((products) => {
    if (!Array.isArray(products)) {
      throw new Error("The product catalog response is invalid.");
    }
    return products;
  });
}

export function getProduct(id, signal) {
  return request(`/api/products/${encodeURIComponent(id)}`, { signal });
}

export function authenticate(mode, credentials) {
  return request(`/auth/${mode}`, {
    method: "POST",
    body: JSON.stringify(credentials),
  }).then((response) => {
    if (typeof response.jwt !== "string" || response.jwt.length === 0) {
      throw new Error("Authentication response did not contain a session token.");
    }
    return response;
  });
}

export function getOrders(token, signal) {
  return request("/api/orders", {
    headers: { Authorization: `Bearer ${token}` },
    signal,
  }).then((orders) => {
    if (!Array.isArray(orders)) {
      throw new Error("The order history response is invalid.");
    }
    return orders;
  });
}

export function getOrder(orderNumber, token, signal) {
  return request(`/api/orders/${encodeURIComponent(orderNumber)}`, {
    headers: { Authorization: `Bearer ${token}` },
    signal,
  });
}

export function createOrder(order, token) {
  return request("/api/orders", {
    method: "POST",
    headers: { Authorization: `Bearer ${token}` },
    body: JSON.stringify(order),
  });
}
