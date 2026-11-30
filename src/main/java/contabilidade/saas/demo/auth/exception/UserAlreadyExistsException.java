package contabilidade.saas.demo.auth.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException() {
        super("An account with this email already exists");
    }
}
