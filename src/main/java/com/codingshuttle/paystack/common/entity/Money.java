package com.codingshuttle.paystack.common.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Getter
@EqualsAndHashCode
public class Money {
    private long amountUnits;
    private String currency;

    public static Money of(long amountUnits, String currency) {
        return new Money(amountUnits, currency);
    }

    public static Money ngn(long amountUnits) {
        return new Money(amountUnits, "NGN");
    }

    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.amountUnits + other.amountUnits, this.currency);
    }

    public Money subtract(Money other) {
        assertSameCurrency(other);
        return new Money(this.amountUnits - other.amountUnits, this.currency);
    }

    private void assertSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + this.currency + " vs " + other.currency);
        }
    }
}
