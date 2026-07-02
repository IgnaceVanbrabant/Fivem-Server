import Link from "next/link";

const columns = [
  {
    heading: "The City",
    links: [
      { href: "/about", label: "About Horizon" },
      { href: "/rules", label: "Server Rules" },
      { href: "/staff-application", label: "Join the Team" },
    ],
  },
  {
    heading: "Shop",
    links: [
      { href: "/store", label: "All items" },
      { href: "/store/vehicles", label: "Vehicles" },
      { href: "/store/subscriptions", label: "Subscriptions" },
    ],
  },
  {
    heading: "Account",
    links: [
      { href: "/dashboard", label: "Dashboard" },
      { href: "/support", label: "Support tickets" },
      { href: "/register", label: "Create account" },
    ],
  },
];

export function SiteFooter() {
  return (
    <footer className="border-t border-border bg-[#0a0c11]">
      <div className="mx-auto grid max-w-6xl gap-10 px-4 py-14 sm:grid-cols-2 lg:grid-cols-5">
        <div className="lg:col-span-2">
          <p className="flex items-center gap-2.5 text-lg font-bold tracking-tight">
            <span
              aria-hidden
              className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-amber-400 to-orange-600"
            >
              <span className="text-sm font-black tracking-tighter text-black">H</span>
            </span>
            Horizon<span className="text-gradient">RP</span>
          </p>
          <p className="mt-4 max-w-sm text-sm leading-relaxed text-muted-foreground">
            A serious-roleplay FiveM community with a player-driven economy, custom scripts and a
            staff team that actually answers tickets.
          </p>
          <p className="mt-4 text-xs text-muted-foreground/70">
            Fictional demo community — this is a portfolio showcase and no real payments are
            processed. Not affiliated with Rockstar Games or Tebex.
          </p>
        </div>

        {columns.map((col) => (
          <nav key={col.heading} aria-label={col.heading}>
            <h2 className="text-sm font-semibold uppercase tracking-wider text-foreground/80">
              {col.heading}
            </h2>
            <ul className="mt-4 space-y-2.5">
              {col.links.map((l) => (
                <li key={l.href + l.label}>
                  <Link
                    href={l.href}
                    className="text-sm text-muted-foreground transition-colors hover:text-primary"
                  >
                    {l.label}
                  </Link>
                </li>
              ))}
            </ul>
          </nav>
        ))}
      </div>

      <div className="border-t border-border/60">
        <div className="mx-auto flex max-w-6xl flex-col gap-2 px-4 py-5 text-xs text-muted-foreground/70 sm:flex-row sm:items-center sm:justify-between">
          <p>© {new Date().getFullYear()} HorizonRP. All city stories belong to their players.</p>
          <p>
            connect <span className="font-mono text-foreground/60">play.horizonrp.city</span>
          </p>
        </div>
      </div>
    </footer>
  );
}
