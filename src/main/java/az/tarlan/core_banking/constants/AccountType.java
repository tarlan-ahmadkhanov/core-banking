package az.tarlan.core_banking.constants;

public enum AccountType {
    ASSET("AS"), 
    LIABILITY("LB"), 
    EQUITY("EQ"), 
    INCOME("IN"), 
    EXPENSE("EX");

    private final String code;

    AccountType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
