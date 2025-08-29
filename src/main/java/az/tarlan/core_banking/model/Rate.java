package az.tarlan.core_banking.model;

import az.tarlan.core_banking.constants.Currency;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rates")
public class Rate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_ccy", nullable = false)
    private Currency fromCcy;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_ccy", nullable = false)
    private Currency toCcy;

    @Column(name = "rate", nullable = false)
    private BigDecimal rate;

    @Column(name = "effective_date", nullable = false)
    private LocalDateTime date;

    public Rate() {
    }

    public Rate(Currency fromCcy, Currency toCcy, BigDecimal rate, LocalDateTime date) {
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
