import Link from "next/link";

const variants = {
  primary: "bg-sky-400 text-slate-950 hover:bg-sky-300",
  secondary: "border border-slate-700 bg-slate-900/70 text-slate-100 hover:border-sky-300",
  ghost: "text-slate-300 hover:bg-slate-900",
};

export function Button({
  children,
  href,
  variant = "primary",
  type,
  disabled,
}: {
  children: React.ReactNode;
  href?: string;
  variant?: keyof typeof variants;
  type?: "button" | "submit";
  disabled?: boolean;
}) {
  const className = `inline-flex items-center justify-center rounded-xl px-4 py-2 text-sm font-semibold transition ${variants[variant]} disabled:cursor-not-allowed disabled:opacity-60`;

  if (href) {
    return (
      <Link className={className} href={href}>
        {children}
      </Link>
    );
  }

  return (
    <button className={className} type={type ?? "button"} disabled={disabled}>
      {children}
    </button>
  );
}
