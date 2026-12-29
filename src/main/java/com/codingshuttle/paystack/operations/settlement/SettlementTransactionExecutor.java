package com.codingshuttle.paystack.operations.settlement;

import com.codingshuttle.paystack.common.dto.SettlementBankDetails;
import com.codingshuttle.paystack.common.entity.Money;
import com.codingshuttle.paystack.common.enums.EventAggregateType;
import com.codingshuttle.paystack.common.enums.SettlementStatus;
import com.codingshuttle.paystack.merchant.api.MerchantLookupService;
import com.codingshuttle.paystack.operations.entity.Settlement;
import com.codingshuttle.paystack.operations.entity.SettlementPayment;
import com.codingshuttle.paystack.operations.entity.SettlementPaymentId;
import com.codingshuttle.paystack.operations.repository.SettlementPaymentRepository;
import com.codingshuttle.paystack.operations.repository.SettlementRepository;
import com.codingshuttle.paystack.operations.settlement.dto.BankTransferResult;
import com.codingshuttle.paystack.payment.api.PaymentLookupService;
import com.codingshuttle.paystack.payment.entity.Payment;
import com.codingshuttle.paystack.payment.outbox.OutboxEventPublisher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementTransactionExecutor {

    private static final double FEE_RATE = 0.02;
    private static final double VAT_RATE = 0.75;

    private final PaymentLookupService paymentLookupService;
    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final MerchantLookupService merchantLookupService;
    private final BankTransferProcessor bankTransferProcessor;

    //TODO: publisher inside it's own db
    private final OutboxEventPublisher outboxEventPublisher;

    @Transactional
    public void processForMerchant(UUID merchantId, LocalDate settlementDate) {

        List<Payment> unsettledPayments = paymentLookupService.findUnsettledCapturedPayments(merchantId);
        if (unsettledPayments.isEmpty()) return;

        log.info("Processing {} unsettled payments for merchantId: {} on {} data", unsettledPayments.size(), merchantId, settlementDate);

        Money gross = unsettledPayments.stream()
                .map(Payment::getMoney)
                .reduce(Money::add)
                .orElseThrow();

        long fee = Math.round(gross.getAmountUnits() * FEE_RATE);
        long vat = Math.round(fee * VAT_RATE);
        Money feeAmount = Money.of(fee, gross.getCurrency());
        Money vatAmount = Money.of(vat, gross.getCurrency());
        Money netAmount = gross.subtract(feeAmount).subtract(vatAmount);

        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .feeAmount(feeAmount)
                .vatAmount(vatAmount)
                .netAmount(netAmount)
                .status(SettlementStatus.INITIATED)
                .build();
        settlementRepository.save(settlement);

        try {
            List<SettlementPayment> links = new ArrayList<>();
            for (Payment p : unsettledPayments) {
                links.add(SettlementPayment.builder()
                        .id(new SettlementPaymentId(p.getId(), settlement.getId()))
                        .settlement(settlement)
                        .build());
            }
            settlementPaymentRepository.saveAll(links);

            SettlementBankDetails settlementBankDetails = merchantLookupService.getSettlementBankDetails(settlement.getMerchantId());
            BankTransferResult bankTransferResult = bankTransferProcessor.initiate(settlement.getId(), merchantId,
                    netAmount, settlementBankDetails.accountNumber(), settlementBankDetails.bankCode());
            // Call the bank transfer service to transfer net amount to merchant settlement bank details

            settlement.setStatus(SettlementStatus.TRANSFER_PENDING);
            settlement.setBankReference(bankTransferResult.registrationRef());

            settlementRepository.save(settlement);

        } catch (Exception e) {
            log.error("settlement failed for settlementId: {} on date {}", settlement.getId(), settlementDate, e);
            settlement.setStatus(SettlementStatus.FAILED);
            settlementRepository.save(settlement);
            throw new RuntimeException(e);
        }
    }

    @Transactional
    public void resolveTransfer(UUID settlementId, String errorCode, String errorDescription) {

        Settlement settlement = settlementRepository.findById(settlementId).orElseThrow(
                () -> new RuntimeException("Settlement" + settlementId)
        );

        if (settlement.getStatus() != SettlementStatus.TRANSFER_PENDING) {
            log.info("Settlement resolved, skipping for id: {}", settlement.getId());
            return;
        }

        if (errorCode == null) {
            settlement.setStatus(SettlementStatus.PROCESSED);
            settlement.setProcessedAt(LocalDateTime.now());
            settlementRepository.save(settlement);
            log.info("Settlement processed successfully for settlementId: {}", settlement.getId());
            outboxEventPublisher.publish(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_PROCESSED", Map.of(
                            "settlementId", settlement.getId(),
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        } else {
            settlement.setStatus(SettlementStatus.FAILED);
            settlement.setFailureReason(errorCode + ":" + errorDescription);
            settlementRepository.save(settlement);
            log.warn("Settlement failed, settlementId: {}", settlement.getId());

            outboxEventPublisher.publish(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_FAILED", Map.of(
                            "settlementId", settlement.getId(),
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmountUnits(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        }
    }

}
