package com.hrgait.iar.controller;


import com.hrgait.iar.handler.request.BookingRequest;
import com.hrgait.iar.model.Booking;
import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<Booking> createBooking(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingService.createBooking(request));
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<String> cancelBooking(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return ResponseEntity.ok("Booking berhasil dibatalkan.");
    }
}
