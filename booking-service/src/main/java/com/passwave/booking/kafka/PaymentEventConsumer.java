package com.passwave.booking.kafka;

import com.passwave.booking.service.BookingService;
import com.passwave.common.events.PaymentSuccessEvent;
import com.passwave.common.events.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final BookingService bookingService;

    @KafkaListener(
            topics = "payment.success",
            groupId = "booking-service-group",
            containerFactory = "paymentSuccessKafkaListenerContainerFactory"
    )
    public void handlePaymentSuccessEvent(PaymentSuccessEvent event) {
        log.info("Received PaymentSuccessEvent: bookingId={}, transactionId={}",
                event.getBookingId(), event.getTransactionId());

        try {
            bookingService.confirmBooking(event.getBookingId());
            log.info("Booking confirmed successfully: bookingId={}", event.getBookingId());
        } catch (Exception e) {
            log.error("Failed to confirm booking: bookingId={}", event.getBookingId(), e);
            // Consider retry/DLQ handling if confirmation fails
        }
    }

    @KafkaListener(
            topics = "payment.failed",
            groupId = "booking-service-group",
            containerFactory = "paymentFailedKafkaListenerContainerFactory"
    )
    public void handlePaymentFailedEvent(PaymentFailedEvent event) {
        log.info("Received PaymentFailedEvent: bookingId={}, reason={}",
                event.getBookingId(), event.getReason());

        try {
            bookingService.failBooking(event.getBookingId(), event.getReason());
            log.info("Booking failed successfully: bookingId={}", event.getBookingId());
        } catch (Exception e) {
            log.error("Failed to process payment failure: bookingId={}", event.getBookingId(), e);
        }
    }
}
