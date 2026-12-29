package com.codingshuttle.paystack.payment.statemachine;

import com.codingshuttle.paystack.common.enums.PaymentActor;
import com.codingshuttle.paystack.common.enums.PaymentEvent;
import com.codingshuttle.paystack.common.enums.PaymentStatus;
import com.codingshuttle.paystack.payment.entity.Payment;
import com.codingshuttle.paystack.payment.entity.PaymentTransitionLog;
import com.codingshuttle.paystack.payment.repository.PaymentTransitionLogRepository;
import com.codingshuttle.paystack.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent event) {
        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), event);
        PaymentTransitionLog paymentTransitionLog = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .event(event)
                .toStatus(next)
                .actor(PaymentActor.SYSTEM) // TODO: fetch merchant context to identify actor
                .occurredAt(LocalDateTime.now())
                .build();
        payment.setStatus(next);
        paymentTransitionLogRepository.save(paymentTransitionLog);
        return next;
    }
}
