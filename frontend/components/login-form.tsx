"use client";

import { useState } from "react";
import type { FormEvent } from "react";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { useAuth } from "@/lib/auth";

const loginSchema = z.object({
  email: z.string().email(),
  password: z.string().min(12),
});

export function LoginForm({ mode = "login" }: { mode?: "login" | "register" }) {
  const auth = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    const formData = new FormData(event.currentTarget);
    const parsed = loginSchema.safeParse({
      email: formData.get("email"),
      password: formData.get("password"),
    });

    if (!parsed.success) {
      setSubmitting(false);
      setError("Use a valid email and a password with at least 12 characters.");
      return;
    }

    const displayName = String(formData.get("displayName") ?? "Demo Citizen");
    try {
      const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"}/api/auth/${mode}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify(mode === "register" ? { ...parsed.data, displayName } : parsed.data),
      });

      if (!response.ok) {
        throw new Error("Authentication failed");
      }
      const payload = (await response.json()) as {
        accessToken: string;
        user: { id: string; email: string; displayName: string; roles: string[] };
      };
      auth.setSession(payload.accessToken, payload.user);
      window.location.href = "/dashboard";
    } catch {
      setError("Demo API unavailable or credentials rejected. Try the mocked pages without logging in.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Card className="mx-auto max-w-md">
      <h1 className="text-2xl font-black">{mode === "register" ? "Create your account" : "Welcome back"}</h1>
      <p className="mt-2 text-sm text-slate-300">
        Custom JWT auth backed by Spring Boot, BCrypt passwords, and rotated refresh cookies.
      </p>
      <form onSubmit={onSubmit} className="mt-6 space-y-4">
        {mode === "register" && (
          <label className="block text-sm font-medium text-slate-200">
            Display name
            <input name="displayName" className="mt-2 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" />
          </label>
        )}
        <label className="block text-sm font-medium text-slate-200">
          Email
          <input name="email" type="email" className="mt-2 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" />
        </label>
        <label className="block text-sm font-medium text-slate-200">
          Password
          <input name="password" type="password" className="mt-2 w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" />
        </label>
        {error && <p role="alert" className="rounded-xl border border-red-500/40 bg-red-500/10 p-3 text-sm text-red-200">{error}</p>}
        <Button type="submit" disabled={submitting}>
          {submitting ? "Submitting..." : mode === "register" ? "Register" : "Login"}
        </Button>
      </form>
    </Card>
  );
}
