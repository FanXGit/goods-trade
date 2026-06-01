package com.goodstrade.account.application.service;

import com.goodstrade.account.application.command.DepositCommand;
import com.goodstrade.account.application.command.PaymentCommand;
import com.goodstrade.account.application.dto.AccountDto;
import com.goodstrade.account.domain.model.*;
import com.goodstrade.account.domain.repository.AccountTransactionRepository;
import com.goodstrade.account.domain.repository.MerchantAccountRepository;
import com.goodstrade.account.domain.repository.UserAccountRepository;
import com.goodstrade.account.infrastructure.idempotency.IdempotencyService;
import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AccountApplicationService {

    private final UserAccountRepository userAccountRepository;
    private final MerchantAccountRepository merchantAccountRepository;
    private final AccountTransactionRepository transactionRepository;
    private final IdempotencyService idempotencyService;

    @Transactional
    public AccountDto deposit(Long userId, DepositCommand command, String idempotencyKey) {
        if (idempotencyKey != null) {
            return idempotencyService.execute(idempotencyKey, AccountDto.class, () -> doDeposit(userId, command));
        }
        return doDeposit(userId, command);
    }

    private AccountDto doDeposit(Long userId, DepositCommand command) {
        UserAccount account = getOrCreateUserAccount(userId);
        account.deposit(command.getAmount());
        if (!userAccountRepository.updateBalance(account)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "账户更新失败");
        }
        transactionRepository.save(AccountTransaction.ofUser(userId, null, null, TransactionType.DEPOSIT, command.getAmount()));
        return AccountDto.fromUser(account);
    }

    @Transactional(readOnly = true)
    public AccountDto getUserAccount(Long userId) {
        UserAccount account = getOrCreateUserAccount(userId);
        return AccountDto.fromUser(account);
    }

    @Transactional(readOnly = true)
    public AccountDto getMerchantAccount(Long merchantId) {
        MerchantAccount account = getOrCreateMerchantAccount(merchantId);
        return AccountDto.fromMerchant(account);
    }

    @Transactional
    public void processPayment(Long userId, PaymentCommand command) {
        UserAccount userAccount = getOrCreateUserAccount(userId);
        MerchantAccount merchantAccount = getOrCreateMerchantAccount(command.getMerchantId());
        userAccount.debit(command.getAmount());
        merchantAccount.credit(command.getAmount());
        if (!userAccountRepository.updateBalance(userAccount)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "用户账户更新失败");
        }
        if (!merchantAccountRepository.updateBalance(merchantAccount)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "商家账户更新失败");
        }
        transactionRepository.save(AccountTransaction.ofUser(userId, command.getMerchantId(), command.getOrderId(),
                TransactionType.DEBIT, command.getAmount()));
        transactionRepository.save(AccountTransaction.ofMerchant(command.getMerchantId(), command.getOrderId(),
                TransactionType.CREDIT, command.getAmount()));
    }

    @Transactional
    public void processRefund(Long userId, PaymentCommand command) {
        UserAccount userAccount = getOrCreateUserAccount(userId);
        MerchantAccount merchantAccount = getOrCreateMerchantAccount(command.getMerchantId());
        merchantAccount.debit(command.getAmount());
        userAccount.credit(command.getAmount());
        if (!merchantAccountRepository.updateBalance(merchantAccount)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "商家账户更新失败");
        }
        if (!userAccountRepository.updateBalance(userAccount)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "用户账户更新失败");
        }
        transactionRepository.save(AccountTransaction.ofUser(userId, command.getMerchantId(), command.getOrderId(),
                TransactionType.REFUND, command.getAmount()));
        transactionRepository.save(AccountTransaction.ofMerchant(command.getMerchantId(), command.getOrderId(),
                TransactionType.MERCHANT_REFUND, command.getAmount()));
    }

    @Transactional(readOnly = true)
    public BigDecimal sumUserDebitForDate(Long merchantId, LocalDate date, ZoneId zoneId) {
        LocalDateTime start = date.atStartOfDay(zoneId).toLocalDateTime();
        LocalDateTime end = date.plusDays(1).atStartOfDay(zoneId).toLocalDateTime();
        BigDecimal sum = transactionRepository.sumUserDebitByMerchantAndDateRange(merchantId, start, end);
        return sum == null ? BigDecimal.ZERO : sum;
    }

    private UserAccount getOrCreateUserAccount(Long userId) {
        return userAccountRepository.findByUserId(userId)
                .orElseGet(() -> userAccountRepository.save(UserAccount.create(userId)));
    }

    private MerchantAccount getOrCreateMerchantAccount(Long merchantId) {
        return merchantAccountRepository.findByMerchantId(merchantId)
                .orElseGet(() -> merchantAccountRepository.save(MerchantAccount.create(merchantId)));
    }
}
