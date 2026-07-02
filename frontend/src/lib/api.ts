import type { ApiErrorBody, AuthResponse } from "./types";

/**
 * Minimal fetch client for the Spring Boot API.
 *
 * Token model:
 *  - The ACCESS token lives only in memory (module scope). It is short-lived
 *    (15 min) and never written to localStorage/sessionStorage, which keeps
 *    it out of reach of XSS-persisted theft.
 *  - The REFRESH token is an httpOnly SameSite=Strict cookie set by the
 *    backend; this code never sees its value. `credentials: "include"` sends
 *    it only to /api/auth/* endpoints.
 *  - On a 401, the client attempts one silent refresh and retries the
 *    original request.
 */

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

let accessToken: string | null = null;
let onSessionExpired: (() => void) | null = null;

export function setAccessToken(token: string | null) {
  accessToken = token;
}

export function getAccessToken(): string | null {
  return accessToken;
}

/** Registered by the AuthProvider so an unrecoverable 401 logs the UI out. */
export function setSessionExpiredHandler(handler: (() => void) | null) {
  onSessionExpired = handler;
}

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors?: Record<string, string>;

  constructor(body: ApiErrorBody) {
    super(body.message || "Request failed");
    this.status = body.status;
    this.fieldErrors = body.fieldErrors;
  }
}

async function parseError(res: Response): Promise<ApiError> {
  try {
    const body = (await res.json()) as ApiErrorBody;
    return new ApiError({ ...body, status: body.status ?? res.status });
  } catch {
    return new ApiError({ status: res.status, error: res.statusText, message: "Request failed" });
  }
}

/** One in-flight refresh at a time; concurrent 401s share the same promise. */
let refreshPromise: Promise<boolean> | null = null;

export async function tryRefreshSession(): Promise<boolean> {
  refreshPromise ??= (async () => {
    try {
      const res = await fetch(`${API_BASE}/api/auth/refresh`, {
        method: "POST",
        credentials: "include",
      });
      if (!res.ok) return false;
      const body = (await res.json()) as AuthResponse;
      setAccessToken(body.accessToken);
      return true;
    } catch {
      return false;
    } finally {
      refreshPromise = null;
    }
  })();
  return refreshPromise;
}

export interface ApiFetchOptions extends Omit<RequestInit, "body"> {
  body?: unknown;
  /** Set false for endpoints that must not trigger a refresh-retry loop. */
  retryOn401?: boolean;
}

export async function apiFetch<T>(path: string, options: ApiFetchOptions = {}): Promise<T> {
  const { body, retryOn401 = true, headers, ...rest } = options;

  const doFetch = () =>
    fetch(`${API_BASE}${path}`, {
      ...rest,
      credentials: "include",
      headers: {
        ...(body !== undefined ? { "Content-Type": "application/json" } : {}),
        ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}),
        ...headers,
      },
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });

  let res = await doFetch();

  if (res.status === 401 && retryOn401) {
    const refreshed = await tryRefreshSession();
    if (refreshed) {
      res = await doFetch();
    } else {
      setAccessToken(null);
      onSessionExpired?.();
    }
  }

  if (!res.ok) {
    throw await parseError(res);
  }
  if (res.status === 204) {
    return undefined as T;
  }
  return (await res.json()) as T;
}

// ---------------------------------------------------------------------------
// Auth endpoints (cookie-involving, no bearer retry loops)
// ---------------------------------------------------------------------------

export async function apiLogin(usernameOrEmail: string, password: string): Promise<AuthResponse> {
  const body = await apiFetch<AuthResponse>("/api/auth/login", {
    method: "POST",
    body: { usernameOrEmail, password },
    retryOn401: false,
  });
  setAccessToken(body.accessToken);
  return body;
}

export async function apiRegister(
  username: string,
  email: string,
  password: string,
): Promise<AuthResponse> {
  const body = await apiFetch<AuthResponse>("/api/auth/register", {
    method: "POST",
    body: { username, email, password },
    retryOn401: false,
  });
  setAccessToken(body.accessToken);
  return body;
}

export async function apiLogout(): Promise<void> {
  try {
    await apiFetch<void>("/api/auth/logout", { method: "POST", retryOn401: false });
  } finally {
    setAccessToken(null);
  }
}
