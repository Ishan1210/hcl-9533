package lab.registration;

import java.util.HashSet;
import java.util.Set;

public final class UserRepository {
    private final Set<String> registeredEmails = new HashSet<>();

    public void save(String email) {
        boolean added = registeredEmails.add(email);
        if (!added) {
            throw new IllegalArgumentException("Email is already registered");
        }
    }

    public boolean exists(String email) {
        return registeredEmails.contains(email);
    }
}
