package com.example.appdev_debugging.auth;

import com.example.appdev_debugging.data.UserRepository;
import com.example.appdev_debugging.data.model.User;
import com.example.appdev_debugging.util.PasswordHasher;
import com.example.appdev_debugging.util.Validator;


public class AuthManager {
    /** Deliberately vague so attackers can't tell whether an email is registered. */
    static final String INVALID_CREDENTIALS = "Invalid email or password";
    static final String EMAIL_TAKEN = "An account with this email already exists";

    private final UserRepository repository;

    public AuthManager(UserRepository repository) {
        this.repository = repository;
    }

    public AuthResult login(String email, String password) {
        String emailError = Validator.validateEmail(email);
        if (emailError != null) return AuthResult.failure(AuthResult.Field.EMAIL, emailError);

        String passwordError = Validator.validateLoginPassword(password);
        if (passwordError != null) return AuthResult.failure(AuthResult.Field.PASSWORD, passwordError);

        User user = repository.findByEmail(email);
        if (user == null || !PasswordHasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            return AuthResult.failure(AuthResult.Field.GENERAL, INVALID_CREDENTIALS);
        }
        return AuthResult.success(user);
    }

    public AuthResult register(String fullName, String email, String password, String confirmPassword) {
        String fullNameError = Validator.validateFullName(fullName);
        if (fullNameError != null) return AuthResult.failure(AuthResult.Field.FULL_NAME, fullNameError);

        String emailError = Validator.validateEmail(email);
        if (emailError != null) return AuthResult.failure(AuthResult.Field.EMAIL, emailError);

        String passwordError = Validator.validateNewPassword(password);
        if (passwordError != null) return AuthResult.failure(AuthResult.Field.PASSWORD, passwordError);

        String confirmPasswordError = Validator.validatePasswordConfirmation(password, confirmPassword);
        if (confirmPasswordError != null) return AuthResult.failure(AuthResult.Field.CONFIRM_PASSWORD, confirmPasswordError);

        if (repository.exists(email))
            return AuthResult.failure(AuthResult.Field.EMAIL, EMAIL_TAKEN);

        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash(password, salt);
        User user = new User(fullName.trim(), email.trim(), hash, salt);

        if (!repository.add(user)) {
            // Race condition safety net: someone registered the same email in between.
            return AuthResult.failure(AuthResult.Field.EMAIL, EMAIL_TAKEN);
        }
        return AuthResult.success(user);
    }

    /** @return the user for an email (used to validate a restored session), or null. */
    public User getUser(String email) {
        return repository.findByEmail(email);
    }
}


