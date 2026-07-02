import type { ApiErrorBody } from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL || "/api";

// The access token is kept in memory only (never localStorage) to reduce XSS
// blast radius. The refresh token lives in an httpOnly cookie managed by the
// browser and is used to silently obtain new access tokens.
let accessToken: string | null = null;

export function setAccessToken(token: string | null) {
  accessToken = token;
}

export function getAccessToken() {
  return accessToken;
}

export class ApiError extends Error {
  status: number;
  body?: ApiErrorBody;

  constructor(status: number, message: string, body?: ApiErrorBody) {
    super(message);
    this.status = status;
    this.body = body;
  }
}

function readCookie(name: string): string | null {
  if (typeof document === "undefined") return null;
  const match = document.cookie.match(new RegExp("(^| )" + name + "=([^;]+)"));
  return match ? decodeURIComponent(match[2]) : null;
}

interface RequestOptions extends Omit<RequestInit, "body"> {
  body?: unknown;
  /** Set false to skip the automatic refresh-on-401 retry (used by refresh itself). */
  retryOnUnauthorized?: boolean;
}

async function rawRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { body, headers, retryOnUnauthorized = true, ...rest } = options;
  const requestHeaders: Record<string, string> = {
    Accept: "application/json",
    ...(headers as Record<string, string>),
  };
  if (body !== undefined) {
    requestHeaders["Content-Type"] = "application/json";
  }
  if (accessToken) {
    requestHeaders["Authorization"] = `Bearer ${accessToken}`;
  }
  // Double-submit CSRF token for cookie-based endpoints.
  const csrf = readCookie("rp_csrf");
  if (csrf) {
    requestHeaders["X-CSRF-Token"] = csrf;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...rest,
    headers: requestHeaders,
    credentials: "include",
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 401 && retryOnUnauthorized && path !== "/auth/refresh") {
    const refreshed = await tryRefresh();
    if (refreshed) {
      return rawRequest<T>(path, { ...options, retryOnUnauthorized: false });
    }
  }

  if (!response.ok) {
    let errorBody: ApiErrorBody | undefined;
    try {
      errorBody = (await response.json()) as ApiErrorBody;
    } catch {
      // no JSON body
    }
    throw new ApiError(response.status, errorBody?.message || response.statusText, errorBody);
  }

  if (response.status === 204) {
    return undefined as T;
  }
  const text = await response.text();
  return (text ? JSON.parse(text) : undefined) as T;
}

async function tryRefresh(): Promise<boolean> {
  try {
    const data = await rawRequest<{ accessToken: string }>("/auth/refresh", {
      method: "POST",
      retryOnUnauthorized: false,
    });
    setAccessToken(data.accessToken);
    return true;
  } catch {
    setAccessToken(null);
    return false;
  }
}

export const api = {
  get: <T>(path: string) => rawRequest<T>(path, { method: "GET" }),
  post: <T>(path: string, body?: unknown) => rawRequest<T>(path, { method: "POST", body }),
  put: <T>(path: string, body?: unknown) => rawRequest<T>(path, { method: "PUT", body }),
  patch: <T>(path: string, body?: unknown) => rawRequest<T>(path, { method: "PATCH", body }),
  del: <T>(path: string) => rawRequest<T>(path, { method: "DELETE" }),
};
