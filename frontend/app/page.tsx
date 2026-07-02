import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";

export default function Home() {
  return (
    <div className="mx-auto max-w-7xl px-6 py-16">
      <section className="grid items-center gap-10 lg:grid-cols-[1.1fr_0.9fr]">
        <div>
          <p className="text-sm font-bold uppercase tracking-[0.4em] text-sky-300">FiveM Roleplay Template</p>
          <h1 className="mt-5 max-w-4xl text-5xl font-black tracking-tight text-white md:text-7xl">
            A secure city portal clients can actually demo.
          </h1>
          <p className="mt-6 max-w-2xl text-lg leading-8 text-slate-300">
            Redwood RP showcases a Next.js storefront, Spring Boot API, PostgreSQL schema, JWT auth,
            staff support tooling, and BOLA-focused access control.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Button href="/store">Browse store</Button>
            <Button href="/support" variant="secondary">
              Chat with staff
            </Button>
          </div>
        </div>
        <Card className="overflow-hidden p-0">
          <img
            src="https://images.unsplash.com/photo-1514316454349-750a7fd3da3a?auto=format&fit=crop&w=1400&q=80"
            alt="Night city street used as a roleplay server atmosphere preview"
            className="h-80 w-full object-cover"
          />
          <div className="grid grid-cols-3 gap-3 p-5 text-center">
            <div>
              <p className="text-3xl font-black text-white">128</p>
              <p className="text-xs text-slate-400">slots</p>
            </div>
            <div>
              <p className="text-3xl font-black text-emerald-300">76</p>
              <p className="text-xs text-slate-400">players online</p>
            </div>
            <div>
              <p className="text-3xl font-black text-white">24/7</p>
              <p className="text-xs text-slate-400">support</p>
            </div>
          </div>
        </Card>
      </section>

      <section className="mt-16 grid gap-5 md:grid-cols-3">
        {[
          ["Secure accounts", "BCrypt, short-lived JWTs, rotated refresh cookies, CSRF protection, and lockout controls."],
          ["BOLA-safe support", "Ticket and order IDs are checked against server-side ownership, not frontend visibility."],
          ["Client-ready store", "Tebex-style categories, mock checkout, webhook boundary, and non-pay-to-win subscriptions."],
        ].map(([title, body]) => (
          <Card key={title}>
            <h2 className="text-xl font-bold">{title}</h2>
            <p className="mt-3 text-sm leading-6 text-slate-300">{body}</p>
          </Card>
        ))}
      </section>
    </div>
  );
}
