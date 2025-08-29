package az.tarlan.core_banking.utility;

import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {

    /**
     * Generates a unique account number based on customerId, accountType, currency, and count
     * Format: {CUSTOMER_ID}{ACCOUNT_TYPE_CODE}{CURRENCY_CODE}{SEQUENTIAL_COUNT}
     * 
     * @param customerId The customer ID
     * @param accountType The type of account
     * @param currency The currency of the account
     * @param count The number of existing accounts for this customer, type, and currency
     * @return Generated account number
     */
    public String generateAccountNumber(Long customerId, AccountType accountType, Currency currency, int count) {
        StringBuilder accountNumber = new StringBuilder();
        
        // Add customer ID (padded to 8 digits)
        String paddedCustomerId = String.format("%08d", customerId);
        accountNumber.append(paddedCustomerId);
        
        // Add account type code (2 characters)
        String accountTypeCode = accountType.getCode();
        accountNumber.append(accountTypeCode);
        
        // Add currency code (3 characters)
        accountNumber.append(currency.name());
        
        // Add sequential count (padded to 4 digits)
        String paddedCount = String.format("%04d", count + 1);
        accountNumber.append(paddedCount);
        
        return accountNumber.toString();
    }
}
