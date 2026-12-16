package com.hrgait.iar.service.impl;


import com.hrgait.iar.config.BookingMapper;
import com.hrgait.iar.handler.request.BookingRequest;
import com.hrgait.iar.handler.response.BookingResponse;
import com.hrgait.iar.model.Booking;
import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.repository.BookingRepository;
import com.hrgait.iar.repository.MeetingRoomRepository;
import com.hrgait.iar.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final MeetingRoomRepository roomRepository;
    private final BookingMapper bookingMapper;

    @Override
    public List<MeetingRoom> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public List<Booking> getAllBookings() {
        LocalDateTime today = LocalDate.now(ZoneId.of("Asia/Jakarta")).atStartOfDay();
        return bookingRepository.findUpcomingOrTodayBookings(today);
    }

    @Transactional
    @Override
    public BookingResponse createBooking(BookingRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("Waktu selesai harus setelah waktu mulai.");
        }

        MeetingRoom room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Ruangan tidak ditemukan."));

        if (request.getAttendeeCount() > room.getCapacity()) {
            throw new IllegalArgumentException(
                    "Jumlah peserta (" + request.getAttendeeCount() +
                            ") melebihi kapasitas ruangan (" + room.getCapacity() + " orang)."
            );
        }

        List<Booking> conflicts = bookingRepository.findOverlappingBookings(
                room.getId(), request.getStartTime(), request.getEndTime()
        );

        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Ruangan sudah dibooking pada rentang waktu tersebut.");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setBookedBy(request.getBookedBy());
        booking.setPurpose(request.getPurpose());
        booking.setAttendeeCount(request.getAttendeeCount());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());

        Booking savedBooking = bookingRepository.save(booking);
        return bookingMapper.toResponse(savedBooking);
    }

    @Transactional
    @Override
    public void deleteBooking(Long bookingId, String idReversal) {
        // 1. Validasi Role Admin (jika menggunakan Spring Security)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException("Hanya user dengan ROLE_ADMIN yang dapat menghapus booking.");
        }

        // 2. Validasi input idReversal tidak kosong
        if (idReversal == null || idReversal.isBlank()) {
            throw new IllegalArgumentException("Kode ID Reversal wajib dimasukkan untuk menghapus booking.");
        }

        // 3. Cari data booking berdasarkan bookingId
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking dengan ID " + bookingId + " tidak ditemukan."));

        // 4. Cocokkan idReversal input dengan idReversal milik bookingId tersebut
        if (!booking.getIdReversal().equals(idReversal.trim())) {
            throw new IllegalArgumentException("Kode ID Reversal tidak sesuai dengan Booking ID tersebut.");
        }

        // 5. Opsional: Cegah hapus jika jadwal rapat sudah selesai
        if (LocalDateTime.now().isAfter(booking.getEndTime())) {
            throw new IllegalStateException("Booking yang waktunya sudah berlalu tidak dapat dihapus.");
        }

        // 6. Hapus booking dari database
        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    @Override
    public BookingResponse getBookingByReversalId(String idReversal) {
        if (idReversal == null || idReversal.isBlank()) {
            throw new IllegalArgumentException("Kode ID Reversal tidak boleh kosong.");
        }

        Booking booking = bookingRepository.findByIdReversal(idReversal.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking dengan ID Reversal '" + idReversal + "' tidak ditemukan."
                ));

        return bookingMapper.toResponse(booking);
    }
}
