import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { LoginForm } from "@/components/login-form";
import { AuthProvider } from "@/lib/auth";

it("shows validation errors for invalid login input", async () => {
  render(
    <AuthProvider>
      <LoginForm />
    </AuthProvider>,
  );

  await userEvent.click(screen.getByRole("button", { name: /login/i }));

  expect(await screen.findByRole("alert")).toHaveTextContent(/valid email/i);
});
