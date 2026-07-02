import Image from "next/image";
import Link from "next/link";
import { Briefcase, Car, MessagesSquare, ShieldCheck, Users, Wrench } from "lucide-react";
import { PlayerCount } from "@/components/player-count";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

const features = [
  {
    icon: Users,
    title: "Serious Roleplay",
    text: "Whitelisted community with character-driven storylines and active staff moderation.",
  },
  {
    icon: Briefcase,
    title: "Player Economy",
    text: "Player-owned businesses, jobs, and a fully scripted market that players control.",
  },
  {
    icon: Car,
    title: "Custom Vehicles",
    text: "A curated import catalog with handling tuned for realistic city driving.",
  },
  {
    icon: ShieldCheck,
    title: "Fair Monetization",
    text: "Cosmetic and queue-priority perks only. No pay-to-win, ever.",
  },
  {
    icon: Wrench,
    title: "Custom Framework",
    text: "In-house scripts: housing, phone, MDT, garages — built for performance.",
  },
  {
    icon: MessagesSquare,
    title: "Responsive Support",
    text: "In-site ticket system with a dedicated staff team and public audit standards.",
  },
];

// Royalty-free Unsplash city/automotive shots (no people portrayed as users).
const screenshots = [
  {
    src: "https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=1200&q=80",
    alt: "Night-time city skyline with neon lights",
  },
  {
    src: "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?w=1200&q=80",
    alt: "Sports car parked on a downtown street",
  },
  {
    src: "https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=1200&q=80",
    alt: "City avenue at dusk with traffic light trails",
  },
];

export default function HomePage() {
  return (
    <>
      {/* Hero */}
      <section className="relative overflow-hidden border-b border-border">
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,rgba(245,158,11,0.15),transparent_60%)]"
        />
        <div className="relative mx-auto flex max-w-6xl flex-col items-start gap-6 px-4 py-24 md:py-32">
          <p className="rounded-full border border-border bg-card px-3 py-1 text-xs text-muted-foreground">
            Fictional demo community — portfolio showcase
          </p>
          <h1 className="max-w-2xl text-4xl font-extrabold tracking-tight md:text-6xl">
            Your story starts in <span className="text-primary">Horizon City</span>
          </h1>
          <p className="max-w-xl text-lg text-muted-foreground">
            A serious-roleplay FiveM server with a player-driven economy, custom scripts, and a
            staff team that actually answers tickets.
          </p>
          <div className="flex flex-wrap items-center gap-4">
            <Link
              href="/register"
              className="inline-flex h-12 items-center rounded-md bg-primary px-8 text-base font-medium text-primary-foreground hover:bg-primary/90"
            >
              Join the city
            </Link>
            <Link
              href="/store"
              className="inline-flex h-12 items-center rounded-md border border-border px-8 text-base font-medium hover:bg-secondary/60"
            >
              Browse the store
            </Link>
          </div>
          <PlayerCount />
        </div>
      </section>

      {/* Features */}
      <section className="mx-auto max-w-6xl px-4 py-16" aria-labelledby="features-heading">
        <h2 id="features-heading" className="mb-8 text-2xl font-bold tracking-tight">
          Why players stay
        </h2>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {features.map((f) => (
            <Card key={f.title}>
              <CardHeader className="flex-row items-center gap-3 space-y-0">
                <f.icon aria-hidden className="h-6 w-6 text-primary" />
                <CardTitle className="text-base">{f.title}</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-sm text-muted-foreground">{f.text}</p>
              </CardContent>
            </Card>
          ))}
        </div>
      </section>

      {/* Screenshots */}
      <section className="mx-auto max-w-6xl px-4 pb-20" aria-labelledby="screens-heading">
        <h2 id="screens-heading" className="mb-8 text-2xl font-bold tracking-tight">
          Life in the city
        </h2>
        <div className="grid gap-4 md:grid-cols-3">
          {screenshots.map((s) => (
            <div key={s.src} className="relative aspect-[4/3] overflow-hidden rounded-lg border border-border">
              <Image
                src={s.src}
                alt={s.alt}
                fill
                sizes="(max-width: 768px) 100vw, 33vw"
                className="object-cover"
              />
            </div>
          ))}
        </div>
        <p className="mt-3 text-xs text-muted-foreground">
          Imagery: royalty-free stock photography standing in for in-game screenshots.
        </p>
      </section>
    </>
  );
}
