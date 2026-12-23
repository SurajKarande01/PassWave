package com.passwave.notification.kafka;

import com.passwave.common.events.BookingConfirmedEvent;
import com.passwave.common.events.PaymentFailedEvent;
import com.passwave.common.events.PaymentSuccessEvent;
import com.passwave.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
            topics = "booking.confirmed",
            groupId = "notification-service",
            containerFactory = "bookingConfirmedKafkaListenerContainerFactory"
    )
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        log.info("Received BookingConfirmedEvent: bookingId={}", event.getBookingId());
        
        notificationService.sendBookingConfirmation(
            event.getBookingId(),
            event.getUserId(),
            resolveEmail(event.getEmail(), event.getUserId()),
            event.getEventName(),
            event.getEventDate()
        );
    }

    @KafkaListener(
            topics = "payment.success",
            groupId = "notification-service",
            containerFactory = "paymentSuccessKafkaListenerContainerFactory"
    )
    public void handlePaymentSuccess(PaymentSuccessEvent event) {
        log.info("Received PaymentSuccessEvent: bookingId={}", event.getBookingId());
        
        notificationService.sendPaymentSuccess(
            event.getBookingId(),
            event.getUserId(),
            resolveEmail(event.getEmail(), event.getUserId()),
            event.getAmount() != null ? event.getAmount().toString() : "0.00"
        );
    }

    @KafkaListener(
            topics = "payment.failed",
            groupId = "notification-service",
            containerFactory = "paymentFailedKafkaListenerContainerFactory"
    )
    public void handlePaymentFailed(PaymentFailedEvent event) {
        log.info("Received PaymentFailedEvent: bookingId={}", event.getBookingId());
        
        notificationService.sendPaymentFailed(
            event.getBookingId(),
            event.getUserId(),
            resolveEmail(event.getEmail(), event.getUserId()),
            event.getReason()
        );
    }

    private String resolveEmail(String email, String userId) {
        if (email != null && !email.isBlank()) {
            return email;
        }
        return (userId != null && !userId.isBlank() ? userId : "customer") + "@passwave.local";
    }
}
