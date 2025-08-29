package az.tarlan.core_banking.utility;

import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AccountNumberGeneratorTest {

    private AccountNumberGenerator accountNumberGenerator;

    @BeforeEach
    void setUp() {
        accountNumberGenerator = new AccountNumberGenerator();
    }

    @Test
    void generateAccountNumber_FirstAccount_Success() {
        // Arrange
        Long customerId = 123L;
        AccountType accountType = AccountType.ASSET;
        Currency currency = Currency.USD;
        int count = 0;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertNotNull(result);
        assertEquals(17, result.length()); // 8 + 2 + 3 + 4 = 17 characters
        assertTrue(result.startsWith("00000123")); // Customer ID padded to 8 digits
        assertTrue(result.contains("AS")); // Account type code
        assertTrue(result.contains("USD")); // Currency code
        assertTrue(result.endsWith("0001")); // Sequential count
        assertEquals("00000123ASUSD0001", result);
    }

    @Test
    void generateAccountNumber_SecondAccount_Success() {
        // Arrange
        Long customerId = 123L;
        AccountType accountType = AccountType.ASSET;
        Currency currency = Currency.USD;
        int count = 1;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertNotNull(result);
        assertEquals("00000123ASUSD0002", result);
        assertTrue(result.endsWith("0002")); // Sequential count incremented
    }

    @Test
    void generateAccountNumber_DifferentAccountType_Success() {
        // Arrange
        Long customerId = 456L;
        AccountType accountType = AccountType.LIABILITY;
        Currency currency = Currency.EUR;
        int count = 0;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertEquals("00000456LBEUR0001", result);
        assertTrue(result.contains("LB")); // LIABILITY code
        assertTrue(result.contains("EUR")); // EUR currency
    }

    @Test
    void generateAccountNumber_DifferentCurrency_Success() {
        // Arrange
        Long customerId = 789L;
        AccountType accountType = AccountType.EQUITY;
        Currency currency = Currency.RUB;
        int count = 0;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertEquals("00000789EQRUB0001", result);
        assertTrue(result.contains("EQ")); // EQUITY code
        assertTrue(result.contains("RUB")); // RUB currency
    }

    @Test
    void generateAccountNumber_LargeCustomerId_Success() {
        // Arrange
        Long customerId = 99999999L;
        AccountType accountType = AccountType.INCOME;
        Currency currency = Currency.USD;
        int count = 0;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertEquals("99999999INUSD0001", result);
        assertEquals(17, result.length());
    }

    @Test
    void generateAccountNumber_HighCount_Success() {
        // Arrange
        Long customerId = 100L;
        AccountType accountType = AccountType.EXPENSE;
        Currency currency = Currency.USD;
        int count = 9999;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        assertEquals("00000100EXUSD10000", result);
        assertTrue(result.endsWith("10000")); // Count incremented to 10000
    }

    @Test
    void generateAccountNumber_AllAccountTypes_Success() {
        // Test all account types
        Long customerId = 1L;
        Currency currency = Currency.USD;
        int count = 0;

        assertEquals("00000001ASUSD0001", accountNumberGenerator.generateAccountNumber(customerId, AccountType.ASSET, currency, count));
        assertEquals("00000001LBUSD0001", accountNumberGenerator.generateAccountNumber(customerId, AccountType.LIABILITY, currency, count));
        assertEquals("00000001EQUSD0001", accountNumberGenerator.generateAccountNumber(customerId, AccountType.EQUITY, currency, count));
        assertEquals("00000001INUSD0001", accountNumberGenerator.generateAccountNumber(customerId, AccountType.INCOME, currency, count));
        assertEquals("00000001EXUSD0001", accountNumberGenerator.generateAccountNumber(customerId, AccountType.EXPENSE, currency, count));
    }

    @Test
    void generateAccountNumber_FormatConsistency_Success() {
        // Arrange
        Long customerId = 12345L;
        AccountType accountType = AccountType.ASSET;
        Currency currency = Currency.USD;
        int count = 42;

        // Act
        String result = accountNumberGenerator.generateAccountNumber(customerId, accountType, currency, count);

        // Assert
        // Customer ID should be 8 digits (padded with zeros)
        assertTrue(result.substring(0, 8).matches("\\d{8}"));
        assertEquals("00012345", result.substring(0, 8));
        
        // Account type should be 2 characters
        assertEquals("AS", result.substring(8, 10));
        
        // Currency should be 3 characters
        assertEquals("USD", result.substring(10, 13));
        
        // Count should be 4 digits (padded with zeros)
        assertTrue(result.substring(13, 17).matches("\\d{4}"));
        assertEquals("0043", result.substring(13, 17)); // count + 1 = 43
    }
}
