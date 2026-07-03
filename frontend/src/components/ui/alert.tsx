import type { HTMLAttributes } from "react";
import { AlertTriangle, CheckCircle2, Info, XCircle } from "lucide-react";
import { cn } from "@/lib/utils";

interface AlertProps extends HTMLAttributes<HTMLDivElement> {
  variant?: "default" | "destructive" | "success" | "warning" | "info";
}

const icons = {
  default: Info,
  info: Info,
  success: CheckCircle2,
  warning: AlertTriangle,
  destructive: XCircle,
} as const;

export function Alert({ className, variant = "default", children, ...props }: AlertProps) {
  const Icon = icons[variant];
  return (
    <div
      role="alert"
      className={cn(
        "flex items-start gap-3 rounded-md border px-4 py-3 text-sm leading-relaxed",
        variant === "destructive" && "border-danger-strong/50 bg-danger-strong/10 text-danger",
        variant === "success" && "border-success-strong/50 bg-success-strong/10 text-success",
        variant === "warning" && "border-warning-strong/50 bg-warning-strong/10 text-warning",
        variant === "info" && "border-info-strong/50 bg-info-strong/10 text-info",
        variant === "default" && "border-border bg-muted text-foreground",
        className,
      )}
      {...props}
    >
      <Icon aria-hidden className="mt-0.5 h-4 w-4 shrink-0" />
      <div className="min-w-0 flex-1">{children}</div>
    </div>
  );
}
