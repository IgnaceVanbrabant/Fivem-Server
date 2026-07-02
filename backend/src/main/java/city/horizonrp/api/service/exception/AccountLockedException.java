package city.horizonrp.api.service.exception;

public class AccountLockedException extends RuntimeException {

    public AccountLockedException() {
        super("Account temporarily locked due to repeated failed logins. Try again later.");
    }
}
