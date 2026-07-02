import { z } from "zod";

/**
 * Client-side form validation with Zod. These mirror the backend's Jakarta
 * Validation constraints for fast feedback, but the SERVER remains the
 * authority — every rule here is re-checked server-side.
 */

export const registerSchema = z
  .object({
    username: z
      .string()
      .regex(/^[A-Za-z0-9_]{3,32}$/, "3-32 characters: letters, digits, underscore"),
    email: z.string().email("Enter a valid email address").max(255),
    password: z.string().min(10, "At least 10 characters").max(128),
    confirmPassword: z.string(),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: "Passwords do not match",
    path: ["confirmPassword"],
  });

export type RegisterInput = z.infer<typeof registerSchema>;

export const loginSchema = z.object({
  usernameOrEmail: z.string().min(1, "Required").max(255),
  password: z.string().min(1, "Required").max(128),
});

export type LoginInput = z.infer<typeof loginSchema>;

export const newTicketSchema = z.object({
  subject: z.string().min(3, "At least 3 characters").max(200),
  message: z.string().min(1, "Required").max(4000),
});

export type NewTicketInput = z.infer<typeof newTicketSchema>;

export const ticketReplySchema = z.object({
  body: z.string().min(1, "Message cannot be empty").max(4000),
});

export const profileSchema = z.object({
  fivemId: z
    .string()
    .max(64)
    .regex(/^[A-Za-z0-9:_-]*$/, "Letters, digits, colon, dash, underscore only"),
  discordId: z
    .string()
    .max(64)
    .regex(/^[A-Za-z0-9#._-]*$/, "Invalid Discord ID"),
});

export const staffApplicationSchema = z.object({
  characterName: z.string().min(2, "Required").max(64),
  age: z.coerce.number().min(16, "Must be 16+").max(99),
  experience: z.string().min(20, "Tell us a bit more (20+ characters)").max(2000),
  motivation: z.string().min(20, "Tell us a bit more (20+ characters)").max(2000),
});

/** Formats zod errors into a { fieldName: message } map for form rendering. */
export function fieldErrors(error: z.ZodError): Record<string, string> {
  const out: Record<string, string> = {};
  for (const issue of error.issues) {
    const key = issue.path.join(".");
    if (!out[key]) out[key] = issue.message;
  }
  return out;
}
