package com.hrgait.iar.controller;


import com.hrgait.iar.handler.request.BookingRequest;
import com.hrgait.iar.handler.response.BookingResponse;
import com.hrgait.iar.model.Booking;
import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/rooms")
    public ResponseEntity<List<MeetingRoom>> getAllRooms() {
        return ResponseEntity.ok(bookingService.getAllRooms());
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/bookings/reversal/{idReversal}")
    public ResponseEntity<BookingResponse> getBookingByReversalId(@PathVariable String idReversal) {
        return ResponseEntity.ok(bookingService.getBookingByReversalId(idReversal));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @DeleteMapping("/bookings/{bookingId}")
    public ResponseEntity deleteBooking(
            @PathVariable Long bookingId,
            @RequestParam("idReversal") String idReversal) {
        bookingService.deleteBooking(bookingId, idReversal);
        return ResponseEntity.ok(Map.of(
                "message", "Booking ID " + bookingId + " berhasil dihapus."
        ));
    }
}
