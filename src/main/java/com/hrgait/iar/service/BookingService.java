package com.hrgait.iar.service;


import com.hrgait.iar.handler.request.BookingRequest;
import com.hrgait.iar.handler.response.BookingResponse;
import com.hrgait.iar.model.Booking;
import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.repository.BookingRepository;
import com.hrgait.iar.repository.MeetingRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
public interface BookingService {

    List<MeetingRoom> getAllRooms();

    List<Booking> getAllBookings();

    BookingResponse createBooking(BookingRequest request);
    void deleteBooking(Long bookingId, String idReversal);
    BookingResponse getBookingByReversalId(String idReversal);
}
