package az.tarlan.core_banking.service;

import org.springframework.stereotype.Service;
import az.tarlan.core_banking.api.dto.AccountDto;
import az.tarlan.core_banking.repository.AccountRepository;
import az.tarlan.core_banking.model.Account;
import az.tarlan.core_banking.api.mapper.AccountMapper;
import java.util.List;
import az.tarlan.core_banking.constants.AccountStatus;
import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import java.time.LocalDateTime;
import az.tarlan.core_banking.utility.AccountNumberGenerator;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final AccountNumberGenerator accountNumberGenerator;
    
    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper, AccountNumberGenerator accountNumberGenerator) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.accountNumberGenerator = accountNumberGenerator;
    }
    
    public AccountDto createAccount(AccountDto accountDto) {
        // Generate unique account number
        String accountNo = accountNumberGenerator.generateAccountNumber(
            accountDto.getCustomerId(), 
            accountDto.getAccountType(), 
            accountDto.getCurrency(), 
            getAccountCount(accountDto.getCustomerId(), accountDto.getAccountType(), accountDto.getCurrency())
        );
        
        // Set the generated account number
        accountDto.setAccountNo(accountNo);
        
        Account account = accountRepository.save(accountMapper.toEntity(accountDto));
        return accountMapper.toDto(account);
    }

    private int getAccountCount(Long customerId, AccountType accountType, Currency currency) {
        return accountRepository.countByCustomerIdAndAccountTypeAndCurrency(customerId, accountType, currency);
    }

    public AccountDto getAccountByAccountNo(String accountNo) {
        Account account = accountRepository.findById(accountNo)
            .orElseThrow(() -> new RuntimeException("Account not found"));
        return accountMapper.toDto(account);
    }

    public List<AccountDto> getAccountsByCustomerId(Long customerId) {
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        return accountMapper.toDtoList(accounts);
    }

    public AccountDto changeStatus(String accountId, AccountStatus newStatus) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Account not found"));
        
        // Prevent CLOSED accounts from being reopened
        if (account.getAccountStatus() == AccountStatus.CLOSED && newStatus != AccountStatus.CLOSED) {
            throw new RuntimeException("CLOSED accounts cannot be reopened");
        }
        
        account.setAccountStatus(newStatus);
        account.setUpdatedAt(LocalDateTime.now());
        
        Account savedAccount = accountRepository.save(account);
        return accountMapper.toDto(savedAccount);
    }
}
