package com.passwave.booking.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceClient {

    private final RestTemplate restTemplate;

    @Value("${event.service.url:http://localhost:8082}")
    private String eventServiceUrl;

    /**
     * Notify Event Service to mark seats as BOOKED and decrement available seats.
     */
    public void confirmSeats(Long eventId, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            return;
        }
        String url = String.format("%s/events/%d/seats/confirm", eventServiceUrl, eventId);
        restTemplate.postForObject(url, seatIds, Void.class);
        log.info("Synced confirmed seats with Event Service: eventId={}, seatIds={}", eventId, seatIds);
    }
}
