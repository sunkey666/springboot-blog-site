const API_BASE = "http://localhost:8090/api";

async function request(path, options = {}) {
  const headers = {
    ...(options.headers || {})
  };
  if (options.body && !headers["Content-Type"]) {
    headers["Content-Type"] = "application/json";
  }

  const response = await fetch(`${API_BASE}${path}`, {
    credentials: "include",
    headers,
    ...options
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: "请求失败" }));
    throw error;
  }

  if (response.status === 204) {
    return null;
  }

  return response.json().catch(() => null);
}

export function fetchHome() {
  return request("/home");
}

export function fetchPost(id) {
  return request(`/posts/${id}`);
}

export function fetchPosts() {
  return request("/posts");
}

export function createPost(payload) {
  return request("/posts", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function updatePost(id, payload) {
  return request(`/posts/${id}`, {
    method: "PUT",
    body: JSON.stringify(payload)
  });
}

export function movePostToRecycleBin(id) {
  return request(`/posts/${id}`, {
    method: "DELETE"
  });
}

export function fetchRecycleBinPosts() {
  return request("/posts/recycle-bin");
}

export function restorePost(id) {
  return request(`/posts/${id}/restore`, {
    method: "POST"
  });
}

export function permanentDeletePost(id) {
  return request(`/posts/${id}/permanent`, {
    method: "DELETE"
  });
}

export function register(payload) {
  return request("/auth/register", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function login(payload) {
  return request("/auth/login", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function fetchCurrentUser() {
  return request("/auth/me");
}

export function logout() {
  return request("/auth/logout", {
    method: "POST"
  });
}
