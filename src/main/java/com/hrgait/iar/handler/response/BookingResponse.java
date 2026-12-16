package com.hrgait.iar.handler.response;


import java.time.LocalDateTime;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 16/12/2026
 */
public record BookingResponse(
        Long id,
        String idReversal,
        String bookedBy,
        String purpose,
        Integer attendeeCount,
        LocalDateTime startTime,
        LocalDateTime endTime,
        RoomSummary room
) {
    public record RoomSummary(
            Long id,
            String name,
            Integer capacity
    ) {}
}
