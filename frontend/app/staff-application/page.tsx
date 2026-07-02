import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";

export default function StaffApplicationPage() {
  return (
    <div className="mx-auto max-w-4xl px-6 py-12">
      <Card>
        <p className="text-sm font-bold uppercase tracking-[0.35em] text-sky-300">Volunteer team</p>
        <h1 className="mt-4 text-4xl font-black">Staff Application</h1>
        <p className="mt-4 text-slate-300">
          This optional page can be connected to support tickets or a moderation workflow. Staff imagery
          should use illustrations, initials, or silhouettes instead of fabricated realistic people.
        </p>
        <form className="mt-8 grid gap-4">
          <input className="rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" placeholder="Discord handle" />
          <textarea className="min-h-36 rounded-xl border border-slate-700 bg-slate-950 px-3 py-2" placeholder="Why do you want to help?" />
          <Button type="submit">Submit demo application</Button>
        </form>
      </Card>
    </div>
  );
}
