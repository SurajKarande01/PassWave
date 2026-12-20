package com.passwave.booking.controller;

import com.passwave.booking.dto.BookingResponse;
import com.passwave.booking.dto.CreateBookingRequest;
import com.passwave.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bookings", description = "Booking orchestration and Kafka event publishing")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create booking", description = "Creates a new booking and publishes BookingCreated event")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Booking created successfully",
            content = @Content(schema = @Schema(implementation = BookingResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String authUserId,
            @RequestHeader(value = "X-User-Email", required = false) String authUserEmail) {
        if (authUserId != null && !authUserId.isBlank()) {
            request.setUserId(authUserId);
        } else if (request.getUserId() == null || request.getUserId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }
        if ((request.getUserEmail() == null || request.getUserEmail().isBlank())
                && authUserEmail != null && !authUserEmail.isBlank()) {
            request.setUserEmail(authUserEmail);
        }
        log.info("POST /bookings - Creating booking for user: {}", request.getUserId());
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable Long bookingId,
            @RequestParam(required = false) String userId,
            @RequestHeader(value = "X-User-Id", required = false) String authUserId) {
        String effectiveUserId = resolveUserId(authUserId, userId);
        log.info("GET /bookings/{} - userId: {}", bookingId, effectiveUserId);
        BookingResponse response = bookingService.getBooking(bookingId, effectiveUserId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            @PathVariable String userId,
            @RequestHeader(value = "X-User-Id", required = false) String authUserId) {
        String effectiveUserId = (authUserId != null && !authUserId.isBlank()) ? authUserId : userId;
        log.info("GET /bookings/user/{}", effectiveUserId);
        List<BookingResponse> bookings = bookingService.getUserBookings(effectiveUserId);
        return ResponseEntity.ok(bookings);
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId,
            @RequestParam(required = false) String userId,
            @RequestHeader(value = "X-User-Id", required = false) String authUserId) {
        String effectiveUserId = resolveUserId(authUserId, userId);
        log.info("DELETE /bookings/{} - userId: {}", bookingId, effectiveUserId);
        bookingService.cancelBooking(bookingId, effectiveUserId);
        return ResponseEntity.noContent().build();
    }

    private String resolveUserId(String authUserId, String paramUserId) {
        if (authUserId != null && !authUserId.isBlank()) {
            return authUserId;
        }
        if (paramUserId != null && !paramUserId.isBlank()) {
            return paramUserId;
        }
        throw new IllegalArgumentException("User ID is required");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Booking Service is running");
    }
}
