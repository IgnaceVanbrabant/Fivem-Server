import Image from "next/image";
import Link from "next/link";
import {
  ArrowRight,
  Briefcase,
  Car,
  MessagesSquare,
  ShieldCheck,
  UserPlus,
  Users,
  Wrench,
} from "lucide-react";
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
    caption: "Downtown after dark",
  },
  {
    src: "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?w=1200&q=80",
    alt: "Sports car parked on a downtown street",
    caption: "Import scene meets",
  },
  {
    src: "https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=1200&q=80",
    alt: "City avenue at dusk with traffic light trails",
    caption: "Rush hour on Horizon Ave",
  },
];

const joinSteps = [
  {
    step: "01",
    title: "Create your account",
    text: "Register on the site, then link your FiveM licence and Discord from the dashboard.",
  },
  {
    step: "02",
    title: "Pass the whitelist",
    text: "A short application keeps the city serious. Most reviews are done within a day.",
  },
  {
    step: "03",
    title: "Write your story",
    text: "Spawn in, meet the city, pick up a job — or start something less legal.",
  },
];

export default function HomePage() {
  return (
    <>
      {/* Hero */}
      <section className="relative overflow-hidden border-b border-border">
        <Image
          src="https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=2000&q=80"
          alt=""
          aria-hidden
          fill
          priority
          sizes="100vw"
          className="object-cover object-center opacity-25"
        />
        <div
          aria-hidden
          className="absolute inset-0 bg-gradient-to-b from-background/60 via-background/80 to-background"
        />
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,rgba(245,158,11,0.18),transparent_55%)]"
        />

        <div className="relative mx-auto flex max-w-6xl flex-col items-start gap-7 px-4 py-28 md:py-40">
          <p className="glass animate-fade-up rounded-full px-4 py-1.5 text-xs font-medium tracking-wide text-muted-foreground">
            Fictional demo community — portfolio showcase
          </p>
          <h1 className="animate-fade-up animation-delay-100 max-w-3xl text-5xl font-black leading-[1.05] tracking-tight md:text-7xl">
            Your story starts in <span className="text-gradient">Horizon City</span>
          </h1>
          <p className="animate-fade-up animation-delay-200 max-w-xl text-lg leading-relaxed text-muted-foreground">
            A serious-roleplay FiveM server with a player-driven economy, custom scripts, and a
            staff team that actually answers tickets.
          </p>
          <div className="animate-fade-up animation-delay-300 flex flex-wrap items-center gap-4">
            <Link
              href="/register"
              className="glow-primary inline-flex h-12 items-center gap-2 rounded-md bg-gradient-to-b from-amber-400 to-amber-500 px-8 text-base font-semibold text-primary-foreground transition-all hover:shadow-[0_0_36px_rgba(245,158,11,0.5)]"
            >
              Join the city
              <ArrowRight aria-hidden className="h-4 w-4" />
            </Link>
            <Link
              href="/store"
              className="glass inline-flex h-12 items-center rounded-md px-8 text-base font-medium transition-colors hover:border-primary/40 hover:text-primary"
            >
              Browse the store
            </Link>
          </div>
          <div className="glass animate-fade-up animation-delay-300 flex items-center gap-3 rounded-full px-4 py-2">
            <span aria-hidden className="relative flex h-2.5 w-2.5">
              <span className="animate-ping-soft absolute inline-flex h-full w-full rounded-full bg-emerald-400" />
              <span className="relative inline-flex h-2.5 w-2.5 rounded-full bg-emerald-500" />
            </span>
            <PlayerCount />
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="mx-auto max-w-6xl px-4 py-20" aria-labelledby="features-heading">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">
          Life in Horizon
        </p>
        <h2 id="features-heading" className="mt-2 text-3xl font-bold tracking-tight md:text-4xl">
          Why players stay
        </h2>
        <div className="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {features.map((f) => (
            <Card key={f.title} className="card-hover group">
              <CardHeader className="flex-row items-center gap-3 space-y-0">
                <span className="flex h-11 w-11 items-center justify-center rounded-lg border border-primary/20 bg-primary/10 transition-colors group-hover:bg-primary/20">
                  <f.icon aria-hidden className="h-5 w-5 text-primary" />
                </span>
                <CardTitle className="text-base">{f.title}</CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-sm leading-relaxed text-muted-foreground">{f.text}</p>
              </CardContent>
            </Card>
          ))}
        </div>
      </section>

      {/* Screenshots */}
      <section className="mx-auto max-w-6xl px-4 pb-20" aria-labelledby="screens-heading">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">Gallery</p>
        <h2 id="screens-heading" className="mt-2 text-3xl font-bold tracking-tight md:text-4xl">
          Life in the city
        </h2>
        <div className="mt-10 grid gap-5 md:grid-cols-3">
          {screenshots.map((s) => (
            <figure
              key={s.src}
              className="group relative aspect-[4/3] overflow-hidden rounded-xl border border-border"
            >
              <Image
                src={s.src}
                alt={s.alt}
                fill
                sizes="(max-width: 768px) 100vw, 33vw"
                className="object-cover transition-transform duration-500 group-hover:scale-105"
              />
              <figcaption className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/85 to-transparent px-4 pb-3 pt-10 text-sm font-medium">
                {s.caption}
              </figcaption>
            </figure>
          ))}
        </div>
        <p className="mt-3 text-xs text-muted-foreground">
          Imagery: royalty-free stock photography standing in for in-game screenshots.
        </p>
      </section>

      {/* How to join */}
      <section className="border-y border-border bg-[#0a0c11]" aria-labelledby="join-heading">
        <div className="mx-auto max-w-6xl px-4 py-20">
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">
            Getting in
          </p>
          <h2 id="join-heading" className="mt-2 text-3xl font-bold tracking-tight md:text-4xl">
            Three steps to your first scene
          </h2>
          <ol className="mt-10 grid gap-5 md:grid-cols-3">
            {joinSteps.map((s) => (
              <li
                key={s.step}
                className="card-hover relative rounded-lg border border-border bg-card p-6"
              >
                <span aria-hidden className="text-gradient text-4xl font-black">
                  {s.step}
                </span>
                <h3 className="mt-3 text-lg font-semibold">{s.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-muted-foreground">{s.text}</p>
              </li>
            ))}
          </ol>
        </div>
      </section>

      {/* Final CTA */}
      <section className="relative overflow-hidden" aria-labelledby="cta-heading">
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(ellipse_at_bottom,rgba(245,158,11,0.14),transparent_60%)]"
        />
        <div className="relative mx-auto flex max-w-6xl flex-col items-center gap-6 px-4 py-24 text-center">
          <h2 id="cta-heading" className="max-w-2xl text-3xl font-bold tracking-tight md:text-5xl">
            The city doesn&apos;t sleep. <span className="text-gradient">Neither do we.</span>
          </h2>
          <p className="max-w-xl text-muted-foreground">
            Create an account to link your FiveM licence, track purchases and reach staff — then
            come write your chapter of Horizon City.
          </p>
          <Link
            href="/register"
            className="glow-primary inline-flex h-12 items-center gap-2 rounded-md bg-gradient-to-b from-amber-400 to-amber-500 px-8 text-base font-semibold text-primary-foreground transition-all hover:shadow-[0_0_36px_rgba(245,158,11,0.5)]"
          >
            <UserPlus aria-hidden className="h-4 w-4" />
            Create your account
          </Link>
        </div>
      </section>
    </>
  );
}
