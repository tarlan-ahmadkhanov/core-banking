package az.tarlan.core_banking.repository;

import az.tarlan.core_banking.model.Account;
import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    
    @Query("SELECT COUNT(a) FROM Account a WHERE a.customerId = :customerId AND a.accountType = :accountType AND a.currency = :currency")
    int countByCustomerIdAndAccountTypeAndCurrency(@Param("customerId") Long customerId, 
                                                   @Param("accountType") AccountType accountType, 
                                                   @Param("currency") Currency currency);
    
    List<Account> findByCustomerId(Long customerId);
}
