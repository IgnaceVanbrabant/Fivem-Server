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

function LogoMark() {
  return (
    <span
      aria-hidden
      className="relative flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-amber-400 to-orange-600 shadow-[0_0_16px_rgba(245,158,11,0.45)]"
    >
      <span className="text-sm font-black tracking-tighter text-black">H</span>
    </span>
  );
}

export function SiteHeader() {
  const pathname = usePathname();
  const { user, staff, loading, logout } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);

  const navLink = (href: string, label: string) => {
    const active = pathname === href || pathname.startsWith(`${href}/`);
    return (
      <Link
        key={href}
        href={href}
        onClick={() => setMobileOpen(false)}
        className={cn(
          "group relative rounded-md px-3 py-2 text-sm font-medium transition-colors hover:text-foreground",
          active ? "text-primary" : "text-muted-foreground",
        )}
      >
        {label}
        <span
          aria-hidden
          className={cn(
            "absolute inset-x-3 -bottom-px h-px bg-gradient-to-r from-transparent via-primary to-transparent transition-opacity",
            active ? "opacity-100" : "opacity-0 group-hover:opacity-50",
          )}
        />
      </Link>
    );
  };

  return (
    <header className="sticky top-0 z-50 border-b border-border/70 bg-background/80 shadow-[0_4px_24px_rgba(0,0,0,0.35)] backdrop-blur-xl">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
        <Link href="/" className="flex items-center gap-2.5 text-lg font-bold tracking-tight">
          <LogoMark />
          <span>
            Horizon<span className="text-gradient">RP</span>
          </span>
        </Link>

        <nav aria-label="Main navigation" className="hidden items-center gap-1 md:flex">
          {publicLinks.map((l) => navLink(l.href, l.label))}
          {user && navLink("/dashboard", "Dashboard")}
          {user && navLink("/support", "Support")}
          {staff && navLink("/staff/tickets", "Staff")}
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          {loading ? null : user ? (
            <>
              <span className="flex items-center gap-2 rounded-full border border-border bg-secondary/40 py-1 pl-1 pr-3 text-sm">
                <span
                  aria-hidden
                  className="flex h-6 w-6 items-center justify-center rounded-full bg-gradient-to-br from-amber-400 to-orange-600 text-[11px] font-bold text-black"
                >
                  {user.username[0]?.toUpperCase()}
                </span>
                <span data-testid="header-username">{user.username}</span>
              </span>
              <Button variant="outline" size="sm" onClick={() => logout()}>
                Sign out
              </Button>
            </>
          ) : (
            <>
              <Link
                href="/login"
                className="inline-flex h-9 items-center rounded-md px-3 text-sm font-medium text-muted-foreground transition-colors hover:bg-secondary/60 hover:text-foreground"
              >
                Sign in
              </Link>
              <Link
                href="/register"
                className="inline-flex h-9 items-center rounded-md bg-gradient-to-b from-amber-400 to-amber-500 px-4 text-sm font-semibold text-primary-foreground shadow-[0_0_16px_rgba(245,158,11,0.3)] transition-all hover:shadow-[0_0_24px_rgba(245,158,11,0.45)]"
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
        <nav
          aria-label="Mobile navigation"
          className="flex flex-col gap-1 border-t border-border bg-background/95 px-4 py-3 backdrop-blur-xl md:hidden"
        >
          {publicLinks.map((l) => navLink(l.href, l.label))}
          {user && navLink("/dashboard", "Dashboard")}
          {user && navLink("/support", "Support")}
          {staff && navLink("/staff/tickets", "Staff")}
          {user ? (
            <Button variant="outline" size="sm" className="mt-2 w-fit" onClick={() => logout()}>
              Sign out
            </Button>
          ) : (
            <div className="mt-2 flex gap-4 px-3 pb-1">
              <Link href="/login" className="text-sm text-muted-foreground hover:text-primary">
                Sign in
              </Link>
              <Link href="/register" className="text-sm font-semibold text-primary">
                Create account
              </Link>
            </div>
          )}
        </nav>
      )}
    </header>
  );
}
