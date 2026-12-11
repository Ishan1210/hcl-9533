package lab.registration;

import java.util.Objects;

public final class UserService {
    private final Validator validator;
    private final UserRepository repository;
    private final Notifier notifier;

    public UserService(Validator validator, UserRepository repository, Notifier notifier) {
        this.validator = Objects.requireNonNull(validator, "validator is required");
        this.repository = Objects.requireNonNull(repository, "repository is required");
        this.notifier = Objects.requireNonNull(notifier, "notifier is required");
    }

    public void register(String email, String password) {
        validator.validate(email, password);
        repository.save(email);
        notifier.registrationCompleted(email);
    }
}
