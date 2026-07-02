export function Card({
  children,
  className = "",
}: {
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <section className={`rounded-3xl border border-slate-800 bg-slate-900/70 p-6 shadow-2xl shadow-black/20 ${className}`}>
      {children}
    </section>
  );
}
