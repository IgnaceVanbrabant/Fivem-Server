"use client";

import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { ApiError } from "@/lib/api";
import { useAuth } from "@/lib/auth-context";
import { fieldErrors, loginSchema } from "@/lib/schemas";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

export function LoginForm() {
  const { login } = useAuth();
  const router = useRouter();
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setFormError(null);
    setErrors({});

    const data = Object.fromEntries(new FormData(e.currentTarget));
    const parsed = loginSchema.safeParse(data);
    if (!parsed.success) {
      setErrors(fieldErrors(parsed.error));
      return;
    }

    setSubmitting(true);
    try {
      await login(parsed.data.usernameOrEmail, parsed.data.password);
      router.push("/dashboard");
    } catch (err) {
      // The API intentionally returns a generic message for all failure modes.
      setFormError(err instanceof ApiError ? err.message : "Something went wrong. Try again.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={onSubmit} className="space-y-4" noValidate aria-label="Sign in form">
      {formError && <Alert variant="destructive">{formError}</Alert>}

      <div className="space-y-1.5">
        <Label htmlFor="usernameOrEmail">Username or email</Label>
        <Input
          id="usernameOrEmail"
          name="usernameOrEmail"
          autoComplete="username"
          aria-invalid={!!errors.usernameOrEmail}
          aria-describedby={errors.usernameOrEmail ? "usernameOrEmail-error" : undefined}
        />
        {errors.usernameOrEmail && (
          <p id="usernameOrEmail-error" className="type-small text-danger">
            {errors.usernameOrEmail}
          </p>
        )}
      </div>

      <div className="space-y-1.5">
        <Label htmlFor="password">Password</Label>
        <Input
          id="password"
          name="password"
          type="password"
          autoComplete="current-password"
          aria-invalid={!!errors.password}
          aria-describedby={errors.password ? "password-error" : undefined}
        />
        {errors.password && (
          <p id="password-error" className="type-small text-danger">
            {errors.password}
          </p>
        )}
      </div>

      <Button type="submit" className="w-full" disabled={submitting}>
        {submitting ? "Signing in…" : "Sign in"}
      </Button>
    </form>
  );
}
