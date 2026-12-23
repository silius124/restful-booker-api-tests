package io.github.silius124.booker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.*;

public class PasswordValidatorTest {
    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
    }

    @ParameterizedTest(name = "длина {0} -> валидно: {1}")
    @CsvSource({
            "7,  false",
            "8,  true",
            "9,  true",
            "49, true",
            "50, true",
            "51, false"
    })
    void passwordLengthBoundaries(int length, boolean expected) {
        String password = "a".repeat(length);

        boolean result = validator.isValid(password);

        assertThat(result).as("Password длиной %d символов", length).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void nullAndEmptyPasswordIsInvalid(String password) {
        assertThat(validator.isValid(password)).isFalse();
    }
}
