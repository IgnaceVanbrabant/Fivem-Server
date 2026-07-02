"use client";

import { useState, type FormEvent } from "react";
import { ApiError } from "@/lib/api";
import { ticketReplySchema } from "@/lib/schemas";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";

interface ReplyFormProps {
  onSend: (body: string) => Promise<unknown>;
  disabled?: boolean;
  label?: string;
}

export function ReplyForm({ onSend, disabled, label = "Reply" }: ReplyFormProps) {
  const [error, setError] = useState<string | null>(null);
  const [sending, setSending] = useState(false);

  async function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError(null);
    const form = e.currentTarget;
    const body = String(new FormData(form).get("body") ?? "");

    const parsed = ticketReplySchema.safeParse({ body });
    if (!parsed.success) {
      setError(parsed.error.issues[0]?.message ?? "Invalid message");
      return;
    }

    setSending(true);
    try {
      await onSend(parsed.data.body);
      form.reset();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : "Could not send. Try again.");
    } finally {
      setSending(false);
    }
  }

  return (
    <form onSubmit={onSubmit} className="space-y-3" noValidate aria-label={`${label} form`}>
      {error && <Alert variant="destructive">{error}</Alert>}
      <div className="space-y-1.5">
        <Label htmlFor="body">{label}</Label>
        <Textarea
          id="body"
          name="body"
          placeholder="Write your message…"
          disabled={disabled || sending}
          data-testid="reply-input"
        />
      </div>
      <Button type="submit" disabled={disabled || sending} data-testid="reply-send">
        {sending ? "Sending…" : "Send"}
      </Button>
    </form>
  );
}
