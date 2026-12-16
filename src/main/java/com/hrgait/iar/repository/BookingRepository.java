package com.hrgait.iar.repository;


import com.hrgait.iar.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
            "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findOverlappingBookings(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    @Query("SELECT b FROM Booking b WHERE b.endTime >= :today ORDER BY b.startTime ASC")
    List<Booking> findUpcomingOrTodayBookings(@Param("today") LocalDateTime today);

    Optional<Booking> findByIdReversal(String idReversal);
}
