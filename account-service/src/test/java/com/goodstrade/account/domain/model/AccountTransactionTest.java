package com.goodstrade.account.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTransactionTest {

    @Test
    void ofUserAndMerchant() {
        AccountTransaction userTx = AccountTransaction.ofUser(1L, 2L, 3L, TransactionType.DEBIT, new BigDecimal("5.50"));
        assertThat(userTx.getAccountType()).isEqualTo("USER");
        assertThat(userTx.getAmount()).isEqualByComparingTo("5.50");

        AccountTransaction merchantTx = AccountTransaction.ofMerchant(2L, 3L, TransactionType.CREDIT, new BigDecimal("5.50"));
        assertThat(merchantTx.getAccountType()).isEqualTo("MERCHANT");
        assertThat(merchantTx.getMerchantId()).isEqualTo(2L);
    }

    @Test
    void builderCoversFields() {
        var now = java.time.LocalDateTime.now();
        var tx = AccountTransaction.builder()
                .id(1L)
                .accountType("USER")
                .accountOwnerId(2L)
                .merchantId(3L)
                .orderId(4L)
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("1.00"))
                .createdAt(now)
                .build();
        assertThat(tx.getId()).isEqualTo(1L);
        assertThat(tx.getAccountOwnerId()).isEqualTo(2L);
        assertThat(tx.getOrderId()).isEqualTo(4L);
        assertThat(tx.getType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(tx.getCreatedAt()).isEqualTo(now);
        assertThat(tx.toString()).isNotBlank();
    }

    @Test
    void ofUserExposesAllGetters() {
        AccountTransaction tx = AccountTransaction.ofUser(1L, 2L, 3L, TransactionType.DEBIT, new BigDecimal("2.00"));
        assertThat(tx.getAccountOwnerId()).isEqualTo(1L);
        assertThat(tx.getOrderId()).isEqualTo(3L);
        assertThat(tx.getType()).isEqualTo(TransactionType.DEBIT);
        assertThat(tx.getCreatedAt()).isNotNull();
    }
}
