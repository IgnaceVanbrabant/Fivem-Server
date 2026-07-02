package city.horizonrp.api.service.exception;

/**
 * Single generic exception for every login failure mode (unknown user, wrong
 * password, disabled account) so responses cannot be used for user
 * enumeration.
 */
public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException() {
        super("Invalid credentials.");
    }
}
