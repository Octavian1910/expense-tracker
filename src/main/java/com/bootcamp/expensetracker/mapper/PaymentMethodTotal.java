package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record PaymentMethodTotal(
        String paymentMethod,
        BigDecimal totalSpent,
        Long transactionCount,
        BigDecimal averageAmount
) {
    public PaymentMethodTotal(
            Object paymentMethod,
            BigDecimal totalSpent,
            Long transactionCount,
            Double averageAmount) {
        this(
                paymentMethod != null ? paymentMethod.toString() : "UNKNOWN",
                totalSpent != null ? totalSpent : BigDecimal.ZERO,
                transactionCount != null ? transactionCount : 0L,
                averageAmount != null ? BigDecimal.valueOf(averageAmount).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO
        );
    }
}

