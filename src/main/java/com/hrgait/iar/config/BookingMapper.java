package com.hrgait.iar.config;


import com.hrgait.iar.handler.response.BookingResponse;
import com.hrgait.iar.model.Booking;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 16/12/2026
 */
@Component
public class BookingMapper {

 public BookingResponse toResponse(Booking booking) {
  if (booking == null) {
   return null;
  }

  BookingResponse.RoomSummary roomSummary = null;
  if (booking.getRoom() != null) {
   roomSummary = new BookingResponse.RoomSummary(
           booking.getRoom().getId(),
           booking.getRoom().getName(),
           booking.getRoom().getCapacity()
   );
  }

  return new BookingResponse(
          booking.getId(),
          booking.getIdReversal(),
          booking.getBookedBy(),
          booking.getPurpose(),
          booking.getAttendeeCount(),
          booking.getStartTime(),
          booking.getEndTime(),
          roomSummary
  );
 }

 public List<BookingResponse> toResponseList(List<Booking> bookings) {
  return bookings.stream()
          .map(this::toResponse)
          .toList();
 }
}
