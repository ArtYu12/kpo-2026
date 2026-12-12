package vyshmarket.shared.service;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import vyshmarket.shared.exception.ApplicationException;

// Checks data passed to the services
@Service
public final class InputValidator {

    private static final int USER_ID_LENGTH = 100;
    private static final int MONEY_SCALE = 2;
    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("99999999999999999.99");

    public void checkUserId(final String userId) {
        if (userId == null || userId.isBlank()
                || userId.length() > USER_ID_LENGTH
                || !userId.equals(userId.strip())) {
            throw new ApplicationException(HttpStatus.BAD_REQUEST,
                    "Invalid user_id");
        }
    }

    public void checkAmount(final BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
                || amount.compareTo(MAX_AMOUNT) > 0
                || amount.stripTrailingZeros().scale() > MONEY_SCALE) {
            throw new ApplicationException(HttpStatus.BAD_REQUEST,
                    "Amount must be positive with up to two decimal places");
        }
    }
}
