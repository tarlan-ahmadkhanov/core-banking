package az.tarlan.core_banking.service;

import az.tarlan.core_banking.api.dto.AccountDto;
import az.tarlan.core_banking.api.mapper.AccountMapper;
import az.tarlan.core_banking.constants.AccountStatus;
import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import az.tarlan.core_banking.model.Account;
import az.tarlan.core_banking.repository.AccountRepository;
import az.tarlan.core_banking.utility.AccountNumberGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    @InjectMocks
    private AccountService accountService;

    private Account testAccount;
    private AccountDto testAccountDto;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setAccountNo("ACC001");
        testAccount.setCustomerId(1L);
        testAccount.setAccountType(AccountType.ASSET);
        testAccount.setAccountStatus(AccountStatus.ACTIVE);
        testAccount.setCurrency(Currency.USD);
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setCreatedAt(LocalDateTime.now());
        testAccount.setUpdatedAt(LocalDateTime.now());

        testAccountDto = new AccountDto();
        testAccountDto.setAccountNo("ACC001");
        testAccountDto.setCustomerId(1L);
        testAccountDto.setAccountType(AccountType.ASSET);
        testAccountDto.setAccountStatus(AccountStatus.ACTIVE);
        testAccountDto.setCurrency(Currency.USD);
        testAccountDto.setBalance(new BigDecimal("1000.00"));
        testAccountDto.setCreatedAt(LocalDateTime.now());
        testAccountDto.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createAccount_Success() {
        // Arrange
        when(accountNumberGenerator.generateAccountNumber(any(), any(), any(), anyInt())).thenReturn("ACC001");
        when(accountMapper.toEntity(testAccountDto)).thenReturn(testAccount);
        when(accountRepository.save(testAccount)).thenReturn(testAccount);
        when(accountMapper.toDto(testAccount)).thenReturn(testAccountDto);

        // Act
        AccountDto result = accountService.createAccount(testAccountDto);

        // Assert
        assertNotNull(result);
        assertEquals(testAccountDto.getAccountNo(), result.getAccountNo());
        verify(accountNumberGenerator).generateAccountNumber(any(), any(), any(), anyInt());
        verify(accountMapper).toEntity(testAccountDto);
        verify(accountRepository).save(testAccount);
        verify(accountMapper).toDto(testAccount);
    }

    @Test
    void getAccountByAccountNo_Success() {
        // Arrange
        String accountNo = "ACC001";
        when(accountRepository.findById(accountNo)).thenReturn(Optional.of(testAccount));
        when(accountMapper.toDto(testAccount)).thenReturn(testAccountDto);

        // Act
        AccountDto result = accountService.getAccountByAccountNo(accountNo);

        // Assert
        assertNotNull(result);
        assertEquals(testAccountDto.getAccountNo(), result.getAccountNo());
        verify(accountRepository).findById(accountNo);
        verify(accountMapper).toDto(testAccount);
    }

    @Test
    void getAccountByAccountNo_AccountNotFound_ThrowsException() {
        // Arrange
        String accountNo = "NONEXISTENT";
        when(accountRepository.findById(accountNo)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.getAccountByAccountNo(accountNo));
        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository).findById(accountNo);
        verify(accountMapper, never()).toDto(any());
    }

    @Test
    void getAccountsByCustomerId_Success() {
        // Arrange
        Long customerId = 1L;
        List<Account> accounts = Arrays.asList(testAccount);
        List<AccountDto> accountDtos = Arrays.asList(testAccountDto);
        when(accountRepository.findByCustomerId(customerId)).thenReturn(accounts);
        when(accountMapper.toDtoList(accounts)).thenReturn(accountDtos);

        // Act
        List<AccountDto> result = accountService.getAccountsByCustomerId(customerId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testAccountDto.getAccountNo(), result.get(0).getAccountNo());
        verify(accountRepository).findByCustomerId(customerId);
        verify(accountMapper).toDtoList(accounts);
    }

    @Test
    void changeStatus_Success() {
        // Arrange
        String accountNo = "ACC001";
        AccountStatus newStatus = AccountStatus.INACTIVE;
        Account updatedAccount = new Account();
        updatedAccount.setAccountNo(accountNo);
        updatedAccount.setAccountStatus(newStatus);
        updatedAccount.setUpdatedAt(LocalDateTime.now());
        
        AccountDto updatedAccountDto = new AccountDto();
        updatedAccountDto.setAccountNo(accountNo);
        updatedAccountDto.setAccountStatus(newStatus);

        when(accountRepository.findById(accountNo)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);
        when(accountMapper.toDto(updatedAccount)).thenReturn(updatedAccountDto);

        // Act
        AccountDto result = accountService.changeStatus(accountNo, newStatus);

        // Assert
        assertNotNull(result);
        assertEquals(newStatus, result.getAccountStatus());
        verify(accountRepository).findById(accountNo);
        verify(accountRepository).save(any(Account.class));
        verify(accountMapper).toDto(updatedAccount);
    }

    @Test
    void changeStatus_AccountNotFound_ThrowsException() {
        // Arrange
        String accountNo = "NONEXISTENT";
        AccountStatus newStatus = AccountStatus.INACTIVE;
        when(accountRepository.findById(accountNo)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.changeStatus(accountNo, newStatus));
        assertEquals("Account not found", exception.getMessage());
        verify(accountRepository).findById(accountNo);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void changeStatus_ClosedAccountCannotBeReopened_ThrowsException() {
        // Arrange
        String accountNo = "ACC001";
        AccountStatus newStatus = AccountStatus.ACTIVE;
        testAccount.setAccountStatus(AccountStatus.CLOSED);
        
        when(accountRepository.findById(accountNo)).thenReturn(Optional.of(testAccount));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.changeStatus(accountNo, newStatus));
        assertEquals("CLOSED accounts cannot be reopened", exception.getMessage());
        verify(accountRepository).findById(accountNo);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void changeStatus_ClosedAccountToClosed_Allowed() {
        // Arrange
        String accountNo = "ACC001";
        AccountStatus newStatus = AccountStatus.CLOSED;
        testAccount.setAccountStatus(AccountStatus.CLOSED);
        
        when(accountRepository.findById(accountNo)).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(accountMapper.toDto(testAccount)).thenReturn(testAccountDto);

        // Act
        AccountDto result = accountService.changeStatus(accountNo, newStatus);

        // Assert
        assertNotNull(result);
        verify(accountRepository).findById(accountNo);
        verify(accountRepository).save(any(Account.class));
        verify(accountMapper).toDto(testAccount);
    }
}
