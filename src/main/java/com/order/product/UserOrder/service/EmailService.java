package com.order.product.UserOrder.service;

import com.order.product.UserOrder.dto.OrderResponse;
import com.order.product.UserOrder.event.OrderCreatedEvent;
import com.order.product.UserOrder.event.UserOrdersFetchedEvent;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.enabled}") boolean mailEnabled,
            @Value("${app.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    public void sendOrderCreatedEmail(OrderCreatedEvent event) {
        if (!mailEnabled) {
            log.info(
                    "EMAIL disabled. Would send order confirmation to {} for orderId={}",
                    event.email(),
                    event.orderId());
            return;
        }

        SimpleMailMessage message = getSimpleMailMessage(event);

        try {
            mailSender.send(message);
            log.info(
                    "EMAIL sent to {} for orderId={}",
                    event.email(),
                    event.orderId());
        } catch (MailException exception) {
            log.error(
                    "EMAIL failed for orderId={} and recipient={}",
                    event.orderId(),
                    event.email(),
                    exception);
        }
    }

    private @NonNull SimpleMailMessage getSimpleMailMessage(OrderCreatedEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(event.email());
        message.setSubject("Order confirmation - " + event.orderId());
        message.setText("""
                Your order has been created successfully.

                Order ID: %s
                Price: %s
                Quantity: %s
                Order Date: %s
                """.formatted(
                event.orderId(),
                event.price(),
                event.quantity(),
                event.orderDate()));
        return message;
    }

    public void sendUserOrdersFetchedEmail(UserOrdersFetchedEvent event) {
        if (!mailEnabled) {
            log.info(
                    "EMAIL disabled. Would send user orders summary to {} for userId={}",
                    fromAddress,
                    event.userId());
            return;
        }

        SimpleMailMessage message = getMailMessage(event);

        try {
            mailSender.send(message);
            log.info(
                    "EMAIL sent user orders summary to {} for userId={}",
                    fromAddress,
                    event.userId());
        } catch (MailException exception) {
            log.error(
                    "EMAIL failed for user orders summary. userId={}",
                    event.userId(),
                    exception);
        }
    }

    private SimpleMailMessage getMailMessage(UserOrdersFetchedEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(fromAddress);
        message.setSubject("Order Summary for User #" + event.userId());

        StringBuilder body = new StringBuilder();

        body.append("ORDER SUMMARY\n");
        body.append("==================================================\n\n");

        body.append("User ID      : ").append(event.userId()).append("\n");
        body.append("Total Orders : ").append(event.totalOrders()).append("\n\n");

        body.append("ORDER DETAILS\n");
        body.append("--------------------------------------------------\n");

        int index = 1;

        for (OrderResponse order : event.orders()) {
            body.append("\n");
            body.append("Order #").append(index++).append("\n");
            body.append("--------------------------------------------------\n");
            body.append("Order ID   : ").append(order.getOrderId()).append("\n");
            body.append("Price      : ").append(order.getPrice()).append("\n");
            body.append("Quantity   : ").append(order.getQuantity()).append("\n");
            body.append("Order Date : ").append(order.getOrderDate()).append("\n");
        }

        body.append("\n==================================================\n");
        body.append("This email was generated automatically by UserOrder.\n");

        message.setText(body.toString());
        return message;
    }
}
