import { Card } from "@/components/ui/card";

const rules = [
  "Value roleplay and avoid fail-RP shortcuts.",
  "No harassment, hate speech, doxxing, or real-world threats.",
  "Combat and crime scenes must have story context.",
  "No exploit abuse, duping, or external advantage tools.",
  "Staff decisions are audited and appealable through support tickets.",
];

export default function RulesPage() {
  return (
    <div className="mx-auto max-w-5xl px-6 py-12">
      <h1 className="text-4xl font-black">Server Rules</h1>
      <p className="mt-4 text-slate-300">A concise sample ruleset for client demos and onboarding flows.</p>
      <div className="mt-8 space-y-4">
        {rules.map((rule, index) => (
          <Card key={rule}>
            <h2 className="text-lg font-bold">Rule {index + 1}</h2>
            <p className="mt-2 text-slate-300">{rule}</p>
          </Card>
        ))}
      </div>
    </div>
  );
}
