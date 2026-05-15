package com.jsonview.model;

import com.jsonview.model.entity.User;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void userWithValidFields_ShouldHaveNoViolations() {
        User user = new User();
        user.setName("Иван Петров");
        user.setEmail("ivan@example.com");

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertTrue(violations.isEmpty());
    }

    @Test
    void userWithBlankName_ShouldHaveViolation() {
        User user = new User();
        user.setName("");
        user.setEmail("ivan@example.com");

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
        assertEquals("Имя обязательно", violations.iterator().next().getMessage());
    }

    @Test
    void userWithNullName_ShouldHaveViolation() {
        User user = new User();
        user.setName(null);
        user.setEmail("ivan@example.com");

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    @Test
    void userWithInvalidEmail_ShouldHaveViolation() {
        User user = new User();
        user.setName("Иван Петров");
        user.setEmail("invalid-email");

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
        assertEquals("Введите корректный email", violations.iterator().next().getMessage());
    }

    @Test
    void userWithBlankEmail_ShouldHaveViolation() {
        User user = new User();
        user.setName("Иван Петров");
        user.setEmail("");

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    @Test
    void userWithNullEmail_ShouldHaveViolation() {
        User user = new User();
        user.setName("Иван Петров");
        user.setEmail(null);

        Set<ConstraintViolation<User>> violations = validator.validate(user);

        assertFalse(violations.isEmpty());
    }
}