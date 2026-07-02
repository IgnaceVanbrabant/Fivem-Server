import type { Metadata } from "next";

export const metadata: Metadata = { title: "Server Rules" };

const rules = [
  { title: "Roleplay in good faith", body: "Stay in character. No metagaming or powergaming. Value your character's life (NVL/RVL)." },
  { title: "No cheating or exploits", body: "Mods that grant an unfair advantage, exploiting bugs, or money duplication result in a permanent ban." },
  { title: "Respect other players", body: "No harassment, hate speech, or discrimination. OOC conflicts belong in a support ticket, not in-game." },
  { title: "No RDM / VDM", body: "Random deathmatch and vehicle deathmatch break immersion and are not tolerated." },
  { title: "Keep it fair", body: "Purchases are cosmetic or quality-of-life only. Nothing on the store gives a combat/economy advantage." },
];

export default function RulesPage() {
  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <h1 className="text-3xl font-bold">Server Rules</h1>
      <p className="text-muted-foreground">
        These rules keep Los Santos fair and immersive. Breaking them may result in warnings,
        kicks, or bans depending on severity.
      </p>
      <ol className="space-y-4">
        {rules.map((rule, i) => (
          <li key={rule.title} className="rounded-lg border border-border bg-card p-5">
            <h2 className="font-semibold">
              {i + 1}. {rule.title}
            </h2>
            <p className="mt-1 text-sm text-muted-foreground">{rule.body}</p>
          </li>
        ))}
      </ol>
    </div>
  );
}
