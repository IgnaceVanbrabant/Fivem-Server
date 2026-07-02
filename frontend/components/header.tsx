import Link from "next/link";
import { Button } from "@/components/ui/button";

const nav = [
  { href: "/", label: "Home" },
  { href: "/store", label: "Store" },
  { href: "/rules", label: "Rules" },
  { href: "/about", label: "About" },
  { href: "/support", label: "Support" },
  { href: "/staff/tickets", label: "Staff" },
];

export function Header() {
  return (
    <header className="sticky top-0 z-20 border-b border-slate-800 bg-slate-950/90 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
        <Link href="/" className="text-lg font-black tracking-tight text-white">
          Redwood<span className="text-sky-300">RP</span>
        </Link>
        <nav aria-label="Primary navigation" className="hidden items-center gap-4 text-sm text-slate-300 md:flex">
          {nav.map((item) => (
            <Link key={item.href} href={item.href} className="rounded-lg px-2 py-1 hover:bg-slate-900 hover:text-white">
              {item.label}
            </Link>
          ))}
        </nav>
        <div className="flex gap-2">
          <Button href="/login" variant="secondary">
            Login
          </Button>
          <Button href="/register">Join</Button>
        </div>
      </div>
    </header>
  );
}
