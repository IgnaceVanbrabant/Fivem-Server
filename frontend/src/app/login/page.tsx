import type { Metadata } from "next";
import { LoginForm } from "@/components/login-form";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";

export const metadata: Metadata = { title: "Log in" };

export default function LoginPage() {
  return (
    <div className="mx-auto max-w-md py-8">
      <Card>
        <CardHeader>
          <CardTitle>Welcome back</CardTitle>
          <CardDescription>Sign in to manage your account and tickets.</CardDescription>
        </CardHeader>
        <CardContent>
          <LoginForm />
          <p className="mt-6 rounded-md border border-border bg-secondary/40 p-3 text-xs text-muted-foreground">
            Demo accounts — player / staff / admin (passwords: <code>Player#1234</code>,{" "}
            <code>Staff#1234</code>, <code>Admin#1234</code>).
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
