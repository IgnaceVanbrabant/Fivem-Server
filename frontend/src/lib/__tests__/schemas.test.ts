import { fieldErrors, loginSchema, newTicketSchema, registerSchema } from "../schemas";

describe("registerSchema", () => {
  const valid = {
    username: "new_citizen",
    email: "citizen@example.com",
    password: "longenoughpassword",
    confirmPassword: "longenoughpassword",
  };

  it("accepts a valid registration", () => {
    expect(registerSchema.safeParse(valid).success).toBe(true);
  });

  it("rejects short usernames and disallowed characters", () => {
    expect(registerSchema.safeParse({ ...valid, username: "ab" }).success).toBe(false);
    expect(registerSchema.safeParse({ ...valid, username: "bad name!" }).success).toBe(false);
  });

  it("rejects passwords under 10 characters", () => {
    const result = registerSchema.safeParse({ ...valid, password: "short", confirmPassword: "short" });
    expect(result.success).toBe(false);
  });

  it("rejects mismatched password confirmation with a field-level error", () => {
    const result = registerSchema.safeParse({ ...valid, confirmPassword: "different-pass" });
    expect(result.success).toBe(false);
    if (!result.success) {
      expect(fieldErrors(result.error).confirmPassword).toBe("Passwords do not match");
    }
  });
});

describe("loginSchema", () => {
  it("requires both fields", () => {
    const result = loginSchema.safeParse({ usernameOrEmail: "", password: "" });
    expect(result.success).toBe(false);
    if (!result.success) {
      const errors = fieldErrors(result.error);
      expect(errors.usernameOrEmail).toBe("Required");
      expect(errors.password).toBe("Required");
    }
  });
});

describe("newTicketSchema", () => {
  it("bounds subject and message lengths", () => {
    expect(newTicketSchema.safeParse({ subject: "ab", message: "hello" }).success).toBe(false);
    expect(newTicketSchema.safeParse({ subject: "Need help", message: "" }).success).toBe(false);
    expect(
      newTicketSchema.safeParse({ subject: "Need help", message: "x".repeat(4001) }).success,
    ).toBe(false);
    expect(newTicketSchema.safeParse({ subject: "Need help", message: "hello" }).success).toBe(true);
  });
});
