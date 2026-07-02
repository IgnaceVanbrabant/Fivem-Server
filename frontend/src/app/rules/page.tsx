import type { Metadata } from "next";

export const metadata: Metadata = { title: "Server Rules" };

const sections = [
  {
    title: "1. General Conduct",
    rules: [
      "Treat every player and staff member with respect. Harassment, hate speech and discrimination result in permanent removal.",
      "Do not exploit bugs. Report them via a support ticket for a finder's reward.",
      "One account per player. Ban evasion doubles the original penalty.",
    ],
  },
  {
    title: "2. Roleplay Standards",
    rules: [
      "Stay in character at all times in the city. Use /ooc sparingly for genuine out-of-character needs.",
      "No RDM (random deathmatch) or VDM (vehicle deathmatch). All hostility needs roleplay build-up.",
      "Value your life (NVL rule): act as your character realistically would under threat.",
      "No metagaming: information your character did not learn in-game does not exist.",
      "No powergaming: forcing outcomes on others without giving them a chance to respond.",
    ],
  },
  {
    title: "3. Crime & Police",
    rules: [
      "Major heists require a minimum police presence — check the in-game MDT before starting.",
      "Hostage situations must involve real negotiation; no scripted 'demands or death' loops.",
      "Combat logging during an active scene is a bannable offence.",
    ],
  },
  {
    title: "4. New Life Rule",
    rules: [
      "If you are downed and respawn at the hospital, your character forgets the events leading to their death.",
      "You may not return to the scene of your death for 30 minutes.",
    ],
  },
  {
    title: "5. Staff & Appeals",
    rules: [
      "Staff decisions are final in the moment. Disagreements go through a support ticket, never an argument in-game.",
      "All staff actions are logged and auditable. Abuse of staff powers can be reported to administration.",
    ],
  },
];

export default function RulesPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-12">
      <h1 className="text-3xl font-bold tracking-tight">Server Rules</h1>
      <p className="mt-2 text-muted-foreground">
        Breaking these rules can lead to warnings, temporary bans, or permanent removal, at staff
        discretion.
      </p>
      <div className="mt-8 space-y-8">
        {sections.map((s) => (
          <section key={s.title} aria-labelledby={s.title}>
            <h2 id={s.title} className="text-xl font-semibold text-primary">
              {s.title}
            </h2>
            <ul className="mt-3 list-disc space-y-2 pl-6 text-sm leading-relaxed text-foreground/90">
              {s.rules.map((r) => (
                <li key={r}>{r}</li>
              ))}
            </ul>
          </section>
        ))}
      </div>
    </div>
  );
}
