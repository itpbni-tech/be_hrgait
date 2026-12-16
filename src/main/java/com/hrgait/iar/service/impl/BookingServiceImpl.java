package com.hrgait.iar.service.impl;


import com.hrgait.iar.handler.request.BookingRequest;
import com.hrgait.iar.model.Booking;
import com.hrgait.iar.model.MeetingRoom;
import com.hrgait.iar.repository.BookingRepository;
import com.hrgait.iar.repository.MeetingRoomRepository;
import com.hrgait.iar.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public Booking createBooking(BookingRequest request) {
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

        // idReversal otomatis ter-generate oleh @PrePersist saat save() dipanggil
        return bookingRepository.save(booking);
    }

    @Transactional
    @Override
    public void cancelBooking(String idReversal) {
        if (idReversal == null || idReversal.isBlank()) {
            throw new IllegalArgumentException("ID Reversal wajib diisi.");
        }

        // 1. Cari data booking berdasarkan id_reversal
        Booking booking = bookingRepository.findByIdReversal(idReversal)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking tidak ditemukan atau sudah dibatalkan sebelumnya."
                ));

        // 2. Validasi waktu: cegah pembatalan jika jadwal rapat sudah lewat
        if (LocalDateTime.now().isAfter(booking.getEndTime())) {
            throw new IllegalStateException("Booking yang waktunya sudah berlalu tidak dapat dibatalkan.");
        }

        // 3. Hapus data dari database agar slot ruangan kembali tersedia
        bookingRepository.delete(booking);
    }
}
