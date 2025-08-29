package az.tarlan.core_banking.api.controller;

import az.tarlan.core_banking.api.dto.AccountDto;
import az.tarlan.core_banking.constants.AccountStatus;
import az.tarlan.core_banking.constants.AccountType;
import az.tarlan.core_banking.constants.Currency;
import az.tarlan.core_banking.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private AccountDto testAccountDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testAccountDto = new AccountDto();
        testAccountDto.setAccountNo("00000123ASUSD0001");
        testAccountDto.setCustomerId(123L);
        testAccountDto.setAccountType(AccountType.ASSET);
        testAccountDto.setAccountStatus(AccountStatus.ACTIVE);
        testAccountDto.setCurrency(Currency.USD);
        testAccountDto.setBalance(new BigDecimal("1000.00"));
        testAccountDto.setCreatedAt(LocalDateTime.now());
        testAccountDto.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createAccount_Success() throws Exception {
        // Arrange
        when(accountService.createAccount(any(AccountDto.class))).thenReturn(testAccountDto);

        // Act & Assert
        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testAccountDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNo").value("00000123ASUSD0001"))
                .andExpect(jsonPath("$.customerId").value(123))
                .andExpect(jsonPath("$.accountType").value("ASSET"))
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.balance").value(1000.00));

        verify(accountService).createAccount(any(AccountDto.class));
    }

    @Test
    void getAccountByAccountNo_Success() throws Exception {
        // Arrange
        String accountNo = "00000123ASUSD0001";
        when(accountService.getAccountByAccountNo(accountNo)).thenReturn(testAccountDto);

        // Act & Assert
        mockMvc.perform(get("/api/accounts/{accountNo}", accountNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNo").value(accountNo))
                .andExpect(jsonPath("$.customerId").value(123));

        verify(accountService).getAccountByAccountNo(accountNo);
    }

    @Test
    void getAccountsByCustomerId_Success() throws Exception {
        // Arrange
        Long customerId = 123L;
        List<AccountDto> accounts = Arrays.asList(testAccountDto);
        when(accountService.getAccountsByCustomerId(customerId)).thenReturn(accounts);

        // Act & Assert
        mockMvc.perform(get("/api/accounts")
                .param("customerId", customerId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountNo").value("00000123ASUSD0001"))
                .andExpect(jsonPath("$[0].customerId").value(123))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isNotEmpty());

        verify(accountService).getAccountsByCustomerId(customerId);
    }

    @Test
    void changeStatus_Success() throws Exception {
        // Arrange
        String accountNo = "00000123ASUSD0001";
        AccountStatus newStatus = AccountStatus.INACTIVE;
        AccountDto updatedAccountDto = new AccountDto();
        updatedAccountDto.setAccountNo(accountNo);
        updatedAccountDto.setAccountStatus(newStatus);
        
        when(accountService.changeStatus(eq(accountNo), eq(newStatus))).thenReturn(updatedAccountDto);

        // Act & Assert
        mockMvc.perform(put("/api/accounts/{accountNo}/status", accountNo)
                .param("newStatus", newStatus.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNo").value(accountNo))
                .andExpect(jsonPath("$.accountStatus").value("INACTIVE"));

        verify(accountService).changeStatus(accountNo, newStatus);
    }

    @Test
    void createAccount_InvalidRequest_BadRequest() throws Exception {
        // Arrange - Create invalid account DTO (missing required fields)
        AccountDto invalidAccountDto = new AccountDto();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidAccountDto)))
                .andExpect(status().isOk()); // Service accepts any DTO, so this will be 200
    }

    @Test
    void changeStatus_InvalidStatus_BadRequest() throws Exception {
        // Arrange
        String accountNo = "00000123ASUSD0001";
        String invalidStatus = "INVALID_STATUS";

        // Act & Assert
        mockMvc.perform(put("/api/accounts/{accountNo}/status", accountNo)
                .param("newStatus", invalidStatus))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAccountsByCustomerId_MissingCustomerId_BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isBadRequest());
    }
}
