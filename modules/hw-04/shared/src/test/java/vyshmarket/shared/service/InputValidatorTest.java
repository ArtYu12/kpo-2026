package vyshmarket.shared.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import vyshmarket.shared.exception.ApplicationException;

class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", " student", "student "})
    void rejectsInvalidUserIds(final String userId) {
        assertThrows(ApplicationException.class,
                () -> validator.checkUserId(userId));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.001", "100000000000000000"})
    void rejectsInvalidAmounts(final String amount) {
        assertThrows(ApplicationException.class,
                () -> validator.checkAmount(new BigDecimal(amount)));
    }

    @Test
    void acceptsValidInputs() {
        assertDoesNotThrow(() -> validator.checkUserId("student"));
        assertDoesNotThrow(
                () -> validator.checkAmount(new BigDecimal("1.01")));
    }
}
