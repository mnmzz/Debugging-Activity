package com.example.appdev_debugging;

import com.example.appdev_debugging.auth.AuthManager;
import com.example.appdev_debugging.auth.AuthResult;
import com.example.appdev_debugging.data.InMemoryUserRepository;
import com.example.appdev_debugging.data.UserRepository;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AuthManagerTest {

    private AuthManager authManager;

    @Before
    public void setUp() {
        UserRepository userRepository = new InMemoryUserRepository();
        authManager = new AuthManager(userRepository);
    }

    @Test
    public void testRegisterAndLogin_withUppercasePassword_succeeds() {
        AuthResult regResult = authManager.register("John Doe", "john@example.com", "Secret123", "Secret123");
        assertTrue(regResult.isSuccess());

        AuthResult loginResult = authManager.login("john@example.com", "Secret123");
        assertTrue(loginResult.isSuccess());
        assertNotNull(loginResult.getUser());
    }

    @Test
    public void testEmailMatching_isCaseInsensitive() {
        AuthResult regResult = authManager.register("Juan Cruz", "Juan.DelaCruz@Mail.com", "Pass1234", "Pass1234");
        assertTrue(regResult.isSuccess());

        // Login with lowercase email
        AuthResult loginLower = authManager.login("juan.delacruz@mail.com", "Pass1234");
        assertTrue(loginLower.isSuccess());

        // Login with uppercase email
        AuthResult loginUpper = authManager.login("JUAN.DELACRUZ@MAIL.COM", "Pass1234");
        assertTrue(loginUpper.isSuccess());

        // Registering again with different case should fail (email already taken)
        AuthResult regDuplicate = authManager.register("Juan Cruz", "juan.delacruz@mail.com", "Pass1234", "Pass1234");
        assertFalse(regDuplicate.isSuccess());
        assertEquals(AuthResult.Field.EMAIL, regDuplicate.getField());
    }

    @Test
    public void testRegister_withPhDomain_succeeds() {
        AuthResult regResult = authManager.register("Juan School", "juan@school.ph", "Pass1234", "Pass1234");
        assertTrue(regResult.isSuccess());
    }
}
