package entity;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WalletValidationTest {
    @Test void requiresBalance() {
        assertThrows(IllegalArgumentException.class, () -> new Wallet(null));
    }

    @Test void runningBalanceMayBeNegativeOrAboveTheInputLimit() {
        for (String value : new String[]{"-12.50", "0.00", "100000.25"}) {
            BigDecimal amount = new BigDecimal(value);
            assertEquals(amount, new Wallet(amount).getBalance());
        }
    }
}
