package az.tarlan.core_banking.api.dto;

import az.tarlan.core_banking.constants.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RateDto {
    private Long id;
    private Currency fromCcy;
    private Currency toCcy;
    private BigDecimal rate;
    private LocalDateTime date;

    public RateDto() {
    }

    public RateDto(Long id, Currency fromCcy, Currency toCcy, BigDecimal rate, LocalDateTime date) {
        this.id = id;
        this.fromCcy = fromCcy;
        this.toCcy = toCcy;
        this.rate = rate;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Currency getFromCcy() {
        return fromCcy;
    }

    public void setFromCcy(Currency fromCcy) {
        this.fromCcy = fromCcy;
    }

    public Currency getToCcy() {
        return toCcy;
    }

    public void setToCcy(Currency toCcy) {
        this.toCcy = toCcy;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
