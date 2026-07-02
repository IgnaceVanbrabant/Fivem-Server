"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useAuth } from "@/lib/auth-context";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

const publicLinks = [
  { href: "/store", label: "Store" },
  { href: "/rules", label: "Rules" },
  { href: "/about", label: "About" },
];

export function Navbar() {
  const { user, isStaff, logout, loading } = useAuth();
  const pathname = usePathname();
  const router = useRouter();

  async function handleLogout() {
    await logout();
    router.push("/");
  }

  return (
    <header className="sticky top-0 z-40 border-b border-border bg-background/80 backdrop-blur">
      <nav className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4" aria-label="Main">
        <Link href="/" className="flex items-center gap-2 font-bold tracking-tight">
          <span className="rounded bg-primary px-2 py-1 text-primary-foreground">LS:RP</span>
          <span className="hidden sm:inline">Los Santos Roleplay</span>
        </Link>

        <div className="flex items-center gap-1">
          {publicLinks.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              className={cn(
                "rounded-md px-3 py-2 text-sm font-medium text-muted-foreground hover:text-foreground",
                pathname.startsWith(link.href) && "text-foreground",
              )}
            >
              {link.label}
            </Link>
          ))}

          {user && (
            <>
              <Link href="/dashboard" className="rounded-md px-3 py-2 text-sm font-medium text-muted-foreground hover:text-foreground">
                Dashboard
              </Link>
              <Link href="/support" className="rounded-md px-3 py-2 text-sm font-medium text-muted-foreground hover:text-foreground">
                Support
              </Link>
            </>
          )}
          {isStaff && (
            <Link href="/staff/tickets" className="rounded-md px-3 py-2 text-sm font-medium text-primary hover:text-primary/80">
              Staff
            </Link>
          )}
        </div>

        <div className="flex items-center gap-2">
          {loading ? null : user ? (
            <>
              <span className="hidden text-sm text-muted-foreground sm:inline">
                {user.displayName || user.username}
              </span>
              <Button variant="outline" size="sm" onClick={handleLogout}>
                Log out
              </Button>
            </>
          ) : (
            <>
              <Button variant="ghost" size="sm" onClick={() => router.push("/login")}>
                Log in
              </Button>
              <Button size="sm" onClick={() => router.push("/register")}>
                Register
              </Button>
            </>
          )}
        </div>
      </nav>
    </header>
  );
}
