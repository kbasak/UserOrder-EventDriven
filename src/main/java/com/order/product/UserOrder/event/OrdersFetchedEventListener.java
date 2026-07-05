package com.order.product.UserOrder.event;

import com.order.product.UserOrder.service.EmailService;
import com.order.product.UserOrder.service.OrderAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrdersFetchedEventListener {

    private final OrderAuditService orderAuditService;
    private final EmailService emailService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrdersFetched(OrdersFetchedEvent event) {
        log.info("Received OrdersFetchedEvent");
        orderAuditService.recordOrdersFetched(event);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent after transaction commit");
        orderAuditService.recordOrderCreated(event);
        emailService.sendOrderCreatedEmail(event);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserOrdersFetched(UserOrdersFetchedEvent event) {
        log.info("Received UserOrdersFetchedEvent");
        orderAuditService.recordUserOrdersFetched(event);
        emailService.sendUserOrdersFetchedEmail(event);
    }
}
