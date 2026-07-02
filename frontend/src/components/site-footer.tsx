import Link from "next/link";

export function SiteFooter() {
  return (
    <footer className="border-t border-border bg-card">
      <div className="mx-auto flex max-w-6xl flex-col gap-4 px-4 py-8 text-sm text-muted-foreground sm:flex-row sm:items-center sm:justify-between">
        <p>
          HorizonRP — a fictional FiveM roleplay community.{" "}
          <span className="block sm:inline">
            This is a portfolio demo site; no real payments are processed.
          </span>
        </p>
        <nav aria-label="Footer" className="flex gap-4">
          <Link href="/rules" className="hover:text-primary">
            Rules
          </Link>
          <Link href="/about" className="hover:text-primary">
            About
          </Link>
          <Link href="/store" className="hover:text-primary">
            Store
          </Link>
        </nav>
      </div>
    </footer>
  );
}
