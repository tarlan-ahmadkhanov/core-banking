package az.tarlan.core_banking.api.mapper;

import az.tarlan.core_banking.api.dto.AccountDto;
import az.tarlan.core_banking.model.Account;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AccountMapper {

    /**
     * Map Account entity to AccountDto
     * @param account The Account entity
     * @return The AccountDto
     */
    public AccountDto toDto(Account account) {
        if (account == null) {
            return null;
        }

        AccountDto dto = new AccountDto();
        dto.setAccountNo(account.getAccountNo());
        dto.setCustomerId(account.getCustomerId());
        dto.setAccountType(account.getAccountType());
        dto.setAccountStatus(account.getAccountStatus());
        dto.setCurrency(account.getCurrency());
        dto.setBalance(account.getBalance());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());
        
        return dto;
    }

    /**
     * Map AccountDto to Account entity
     * @param dto The AccountDto
     * @return The Account entity
     */
    public Account toEntity(AccountDto dto) {
        if (dto == null) {
            return null;
        }

        Account account = new Account();
        account.setAccountNo(dto.getAccountNo());
        account.setCustomerId(dto.getCustomerId());
        account.setAccountType(dto.getAccountType());
        account.setAccountStatus(dto.getAccountStatus());
        account.setCurrency(dto.getCurrency());
        account.setBalance(dto.getBalance());
        account.setCreatedAt(dto.getCreatedAt());
        account.setUpdatedAt(dto.getUpdatedAt());
        
        return account;
    }

    /**
     * Map list of Account entities to list of AccountDtos
     * @param accounts The list of Account entities
     * @return The list of AccountDtos
     */
    public List<AccountDto> toDtoList(List<Account> accounts) {
        if (accounts == null) {
            return null;
        }

        return accounts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Map list of AccountDtos to list of Account entities
     * @param dtos The list of AccountDtos
     * @return The list of Account entities
     */
    public List<Account> toEntityList(List<AccountDto> dtos) {
        if (dtos == null) {
            return null;
        }

        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
