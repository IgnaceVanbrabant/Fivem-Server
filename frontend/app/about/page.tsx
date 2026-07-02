import { Card } from "@/components/ui/card";

export default function AboutPage() {
  return (
    <div className="mx-auto max-w-6xl px-6 py-12">
      <div className="grid gap-8 lg:grid-cols-2">
        <div>
          <p className="text-sm font-bold uppercase tracking-[0.35em] text-sky-300">Server lore</p>
          <h1 className="mt-4 text-4xl font-black">A coastal city rebuilding trust.</h1>
          <p className="mt-5 text-lg leading-8 text-slate-300">
            Redwood RP is a fictional FiveM city built around neighborhood stories, fair economies,
            civic jobs, and staff transparency. The template is designed for client presentations
            and can be reskinned for different communities.
          </p>
        </div>
        <img
          src="https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80"
          alt="Scenic coastal city atmosphere for roleplay server lore"
          className="h-96 rounded-3xl object-cover"
        />
      </div>
      <section className="mt-12 grid gap-5 md:grid-cols-3">
        {[
          ["Economy", "Player businesses and mock storefronts prioritize roleplay hooks over power."],
          ["Support", "Users can open tickets while staff see a role-gated global queue."],
          ["Security", "Object ownership checks are documented and tested as a core portfolio feature."],
        ].map(([title, body]) => (
          <Card key={title}>
            <h2 className="font-bold">{title}</h2>
            <p className="mt-2 text-sm leading-6 text-slate-300">{body}</p>
          </Card>
        ))}
      </section>
    </div>
  );
}
