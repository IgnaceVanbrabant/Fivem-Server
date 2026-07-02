import type { Metadata } from "next";

export const metadata: Metadata = { title: "About" };

// Staff are represented with illustrated initials avatars (not AI-generated
// realistic faces) to avoid implying these are real people.
const staff = [
  { name: "Alex Owner", role: "Founder", initials: "AO" },
  { name: "Casey Mod", role: "Head of Staff", initials: "CM" },
  { name: "Riley Dev", role: "Developer", initials: "RD" },
];

export default function AboutPage() {
  return (
    <div className="mx-auto max-w-3xl space-y-10">
      <section className="space-y-4">
        <h1 className="text-3xl font-bold">About Los Santos Roleplay</h1>
        <p className="text-muted-foreground">
          Founded by a small group of roleplay enthusiasts, Los Santos Roleplay is a fictional
          FiveM community focused on immersive, story-driven play. This site is a portfolio
          template demonstrating a secure full-stack build — the server, staff, and testimonials
          here are illustrative.
        </p>
      </section>

      <section aria-labelledby="staff-heading" className="space-y-4">
        <h2 id="staff-heading" className="text-2xl font-bold">
          The team
        </h2>
        <ul className="grid gap-4 sm:grid-cols-3">
          {staff.map((member) => (
            <li key={member.name} className="rounded-lg border border-border bg-card p-5 text-center">
              <div
                className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-secondary text-lg font-semibold"
                aria-hidden
              >
                {member.initials}
              </div>
              <p className="mt-3 font-medium">{member.name}</p>
              <p className="text-sm text-muted-foreground">{member.role}</p>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}
