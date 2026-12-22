package com.passwave.payment.kafka;

import com.passwave.common.events.BookingCreatedEvent;
import com.passwave.payment.entity.Transaction;
import com.passwave.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "booking.created",
            groupId = "payment-service-group",
            containerFactory = "bookingCreatedKafkaListenerContainerFactory"
    )
    public void handleBookingCreated(BookingCreatedEvent event) {
        log.info("Received BookingCreatedEvent: bookingId={}, amount={}", 
                event.getBookingId(), event.getAmount());

        try {
            // PaymentService publishes payment.success / payment.failed after persisting transaction
            Transaction transaction = paymentService.processPayment(event);
            log.info("Processed payment for bookingId={}, status={}",
                    event.getBookingId(), transaction.getStatus());

        } catch (Exception e) {
            log.error("Error processing payment for booking: bookingId={}", 
                    event.getBookingId(), e);
            // In production, implement retry logic or dead letter queue
        }
    }
}
