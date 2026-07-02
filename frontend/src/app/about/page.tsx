import Image from "next/image";
import type { Metadata } from "next";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

export const metadata: Metadata = { title: "About" };

// Staff are represented with generic illustrated initials — deliberately no
// stock photos of real people, to avoid implying real user identities.
const staffTeam = [
  { handle: "Northwind", role: "Community Director", blurb: "Founded Horizon in 2021. Sets the lore and the tone." },
  { handle: "Marrow", role: "Head of Staff", blurb: "Runs the moderation team and the appeals process." },
  { handle: "Circuit", role: "Lead Developer", blurb: "Builds the custom framework, phone and MDT." },
  { handle: "Juniper", role: "Events Lead", blurb: "Designs city-wide story arcs and seasonal events." },
];

export default function AboutPage() {
  return (
    <div className="mx-auto max-w-4xl px-4 py-12">
      <p className="text-sm font-semibold uppercase tracking-[0.25em] text-primary">Our lore</p>
      <h1 className="mt-2 text-4xl font-black tracking-tight">The story of Horizon City</h1>

      <div className="prose-invert mt-6 space-y-4 text-foreground/90">
        <p>
          Horizon City sits on a stretch of coast that the rest of the state forgot. When the port
          modernised and the freight jobs left, the city reinvented itself — part glittering
          tourist strip, part working-class sprawl, part something darker after sundown.
        </p>
        <p>
          Our server picks up that story. Every business on the strip is player-run. The police
          department, the hospital, the tow yard, the courts — all staffed by real players with
          real schedules. Story arcs are seasonal and shaped by what the city&apos;s players actually
          do, not by a script.
        </p>
        <p>
          HorizonRP launched in 2021 as a fictional showcase community. This website is a
          portfolio demonstration: the accounts, characters and purchases here are all part of the
          demo.
        </p>
      </div>

      <div className="relative mt-10 aspect-[21/9] overflow-hidden rounded-lg border border-border">
        <Image
          src="https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?w=1600&q=80"
          alt="Coastal city skyline at night"
          fill
          sizes="(max-width: 1024px) 100vw, 1024px"
          className="object-cover"
        />
      </div>

      <h2 className="mt-12 text-2xl font-bold tracking-tight">The team</h2>
      <p className="mt-2 text-sm text-muted-foreground">
        Avatars are illustrative monograms — we don&apos;t publish staff photos.
      </p>
      <div className="mt-6 grid gap-4 sm:grid-cols-2">
        {staffTeam.map((s) => (
          <Card key={s.handle}>
            <CardHeader className="flex-row items-center gap-4 space-y-0">
              <span
                aria-hidden
                className="flex h-12 w-12 items-center justify-center rounded-full bg-secondary text-lg font-bold text-primary"
              >
                {s.handle[0]}
              </span>
              <div>
                <CardTitle className="text-base">{s.handle}</CardTitle>
                <p className="text-sm text-muted-foreground">{s.role}</p>
              </div>
            </CardHeader>
            <CardContent>
              <p className="text-sm text-muted-foreground">{s.blurb}</p>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
