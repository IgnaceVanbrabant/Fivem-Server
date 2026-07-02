"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import { Menu, X } from "lucide-react";
import { useAuth } from "@/lib/auth-context";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";

const publicLinks = [
  { href: "/store", label: "Store" },
  { href: "/rules", label: "Rules" },
  { href: "/about", label: "About" },
  { href: "/staff-application", label: "Join the Team" },
];

export function SiteHeader() {
  const pathname = usePathname();
  const { user, staff, loading, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  const navLink = (href: string, label: string) => (
    <Link
      key={href}
      href={href}
      onClick={() => setMobileOpen(false)}
      className={cn(
        "rounded-md px-3 py-2 text-sm font-medium transition-colors hover:text-primary",
        pathname === href || pathname.startsWith(`${href}/`)
          ? "text-primary"
          : "text-muted-foreground",
      )}
    >
      {label}
    </Link>
  );

  return (
    <header className="sticky top-0 z-50 border-b border-border bg-background/90 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
        <Link href="/" className="flex items-center gap-2 font-bold tracking-tight">
          <span aria-hidden className="inline-block h-3 w-3 rounded-full bg-primary" />
          Horizon<span className="text-primary">RP</span>
        </Link>

        <nav aria-label="Main navigation" className="hidden items-center gap-1 md:flex">
          {publicLinks.map((l) => navLink(l.href, l.label))}
          {user && navLink("/dashboard", "Dashboard")}
          {user && navLink("/support", "Support")}
          {staff && navLink("/staff/tickets", "Staff")}
        </nav>

        <div className="hidden items-center gap-2 md:flex">
          {loading ? null : user ? (
            <>
              <span className="text-sm text-muted-foreground" data-testid="header-username">
                {user.username}
              </span>
              <Button variant="outline" size="sm" onClick={() => logout()}>
                Sign out
              </Button>
            </>
          ) : (
            <>
              <Link
                href="/login"
                className="inline-flex h-8 items-center rounded-md px-3 text-xs font-medium text-muted-foreground hover:bg-secondary/60 hover:text-foreground"
              >
                Sign in
              </Link>
              <Link
                href="/register"
                className="inline-flex h-8 items-center rounded-md bg-primary px-3 text-xs font-medium text-primary-foreground hover:bg-primary/90"
              >
                Create account
              </Link>
            </>
          )}
        </div>

        <button
          type="button"
          className="rounded-md p-2 md:hidden"
          aria-expanded={mobileOpen}
          aria-label="Toggle navigation menu"
          onClick={() => setMobileOpen((v) => !v)}
        >
          {mobileOpen ? <X aria-hidden size={20} /> : <Menu aria-hidden size={20} />}
        </button>
      </div>

      {mobileOpen && (
        <nav aria-label="Mobile navigation" className="flex flex-col gap-1 border-t border-border px-4 py-3 md:hidden">
          {publicLinks.map((l) => navLink(l.href, l.label))}
          {user && navLink("/dashboard", "Dashboard")}
          {user && navLink("/support", "Support")}
          {staff && navLink("/staff/tickets", "Staff")}
          {user ? (
            <Button variant="outline" size="sm" className="mt-2 w-fit" onClick={() => logout()}>
              Sign out
            </Button>
          ) : (
            <div className="mt-2 flex gap-2">
              <Link href="/login" className="text-sm text-muted-foreground hover:text-primary">
                Sign in
              </Link>
              <Link href="/register" className="text-sm text-primary">
                Create account
              </Link>
            </div>
          )}
        </nav>
      )}
    </header>
  );
}
