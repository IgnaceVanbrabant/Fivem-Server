import Link from "next/link";
import { Button, buttonVariants } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { ServerStatusPill } from "@/components/server-status";
import { cn } from "@/lib/utils";

const features = [
  {
    title: "Serious, story-driven RP",
    body: "Whitelisted community with active admins, custom jobs, and player-run businesses.",
  },
  {
    title: "Custom scripts & economy",
    body: "A balanced, non pay-to-win economy where effort and roleplay are rewarded.",
  },
  {
    title: "Responsive staff",
    body: "In-game support tickets and a dedicated staff team to keep the city fair.",
  },
];

export default function HomePage() {
  return (
    <div className="space-y-16">
      <section className="relative overflow-hidden rounded-2xl border border-border bg-gradient-to-br from-secondary to-background p-8 sm:p-14">
        <div className="max-w-2xl space-y-6">
          <ServerStatusPill />
          <h1 className="text-4xl font-extrabold tracking-tight sm:text-5xl">
            Live your story in <span className="text-primary">Los Santos</span>
          </h1>
          <p className="text-lg text-muted-foreground">
            A fictional FiveM roleplay server built as a portfolio template. Browse the store,
            open a support ticket, and see how a secure full-stack app fits together.
          </p>
          <div className="flex flex-wrap gap-3">
            <Link href="/store" className={cn(buttonVariants({ size: "lg" }))}>
              Browse the store
            </Link>
            <Link href="/about" className={cn(buttonVariants({ variant: "outline", size: "lg" }))}>
              Learn more
            </Link>
          </div>
        </div>
      </section>

      <section aria-labelledby="features-heading" className="space-y-6">
        <h2 id="features-heading" className="text-2xl font-bold">
          Why players stay
        </h2>
        <div className="grid gap-4 sm:grid-cols-3">
          {features.map((f) => (
            <Card key={f.title}>
              <CardHeader>
                <CardTitle>{f.title}</CardTitle>
              </CardHeader>
              <CardContent className="text-sm text-muted-foreground">{f.body}</CardContent>
            </Card>
          ))}
        </div>
      </section>

      <section aria-labelledby="cta-heading" className="rounded-2xl border border-border p-8 text-center">
        <h2 id="cta-heading" className="text-2xl font-bold">
          Ready to join the city?
        </h2>
        <p className="mx-auto mt-2 max-w-xl text-muted-foreground">
          Create an account to link your Discord/FiveM ID, track purchases, and reach staff.
        </p>
        <div className="mt-6 flex justify-center gap-3">
          <Link href="/register" className={cn(buttonVariants({ size: "lg" }))}>
            Create account
          </Link>
          <Link href="/login" className={cn(buttonVariants({ variant: "outline", size: "lg" }))}>
            Log in
          </Link>
        </div>
      </section>
    </div>
  );
}
