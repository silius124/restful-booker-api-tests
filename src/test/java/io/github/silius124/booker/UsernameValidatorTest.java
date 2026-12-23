package io.github.silius124.booker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.*;

public class UsernameValidatorTest {
    private UsernameValidator usernameValidator;

    @BeforeEach
    void init(){
        usernameValidator = new UsernameValidator();
    }

    @ParameterizedTest
    @CsvSource({
            "2, false",
            "3, true",
            "4, true",
            "19, true",
            "20, true",
            "21, false"
    })
    void usernameLengthBoundaries(int length, boolean expected){
        String username = "s".repeat(length);

        boolean result = usernameValidator.isValid(username);

        assertThat(result).as("Username длиной %d символов", length).isEqualTo(expected);
    }


    @ParameterizedTest
    @NullAndEmptySource
    void nullAndEmptyUsernameIsInvalid(String username){
        assertThat(usernameValidator.isValid(username)).isFalse();
    }
}
