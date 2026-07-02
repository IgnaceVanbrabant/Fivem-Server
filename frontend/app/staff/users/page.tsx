import { Card } from "@/components/ui/card";

export default function StaffUsersPage() {
  return (
    <div className="mx-auto max-w-6xl px-6 py-12">
      <h1 className="text-4xl font-black">User management</h1>
      <Card className="mt-8">
        <p className="text-slate-300">
          Optional admin view placeholder. Production implementations should expose UserAdminDTO only,
          never full user entities or password/token fields.
        </p>
      </Card>
    </div>
  );
}
