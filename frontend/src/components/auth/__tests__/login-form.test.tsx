import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { LoginForm } from "../login-form";
import { ApiError } from "@/lib/api";

const mockLogin = jest.fn();
const mockPush = jest.fn();

jest.mock("@/lib/auth-context", () => ({
  useAuth: () => ({ login: mockLogin }),
}));

jest.mock("next/navigation", () => ({
  useRouter: () => ({ push: mockPush, replace: jest.fn() }),
}));

describe("LoginForm", () => {
  beforeEach(() => jest.clearAllMocks());

  it("shows validation errors and does not call the API for empty input", async () => {
    const user = userEvent.setup();
    render(<LoginForm />);

    await user.click(screen.getByRole("button", { name: /sign in/i }));

    expect(await screen.findAllByText("Required")).toHaveLength(2);
    expect(mockLogin).not.toHaveBeenCalled();
  });

  it("submits credentials and redirects to the dashboard on success", async () => {
    mockLogin.mockResolvedValueOnce(undefined);
    const user = userEvent.setup();
    render(<LoginForm />);

    await user.type(screen.getByLabelText(/username or email/i), "alice");
    await user.type(screen.getByLabelText(/password/i), "CorrectHorse9!");
    await user.click(screen.getByRole("button", { name: /sign in/i }));

    await waitFor(() => expect(mockLogin).toHaveBeenCalledWith("alice", "CorrectHorse9!"));
    expect(mockPush).toHaveBeenCalledWith("/dashboard");
  });

  it("surfaces the generic API error message on failure", async () => {
    mockLogin.mockRejectedValueOnce(
      new ApiError({ status: 401, error: "Unauthorized", message: "Invalid credentials." }),
    );
    const user = userEvent.setup();
    render(<LoginForm />);

    await user.type(screen.getByLabelText(/username or email/i), "alice");
    await user.type(screen.getByLabelText(/password/i), "wrong-password");
    await user.click(screen.getByRole("button", { name: /sign in/i }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Invalid credentials.");
    expect(mockPush).not.toHaveBeenCalled();
  });

  it("never renders the password value anywhere in the DOM as text", async () => {
    const user = userEvent.setup();
    render(<LoginForm />);
    const passwordInput = screen.getByLabelText(/password/i);
    await user.type(passwordInput, "SuperSecret123");

    expect(passwordInput).toHaveAttribute("type", "password");
    expect(screen.queryByText("SuperSecret123")).not.toBeInTheDocument();
  });
});
