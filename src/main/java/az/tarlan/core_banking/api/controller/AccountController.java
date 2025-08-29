package az.tarlan.core_banking.api.controller;

import az.tarlan.core_banking.api.dto.AccountDto;
import az.tarlan.core_banking.service.AccountService;
import az.tarlan.core_banking.constants.AccountStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@RequestBody AccountDto accountDto) {
        AccountDto account = accountService.createAccount(accountDto);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{accountNo}")
    public ResponseEntity<AccountDto> getAccountByAccountNo(@PathVariable String accountNo) {
        AccountDto account = accountService.getAccountByAccountNo(accountNo);
        return ResponseEntity.ok(account);
    }

    @GetMapping
    public ResponseEntity<List<AccountDto>> getAccountsByCustomerId(@RequestParam Long customerId) {
        List<AccountDto> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(accounts);
    }

    @PutMapping("/{accountNo}/status")
    public ResponseEntity<AccountDto> changeStatus(@PathVariable String accountNo, @RequestParam AccountStatus newStatus) {
        AccountDto updatedAccount = accountService.changeStatus(accountNo, newStatus);
        return ResponseEntity.ok(updatedAccount);
    }
}
