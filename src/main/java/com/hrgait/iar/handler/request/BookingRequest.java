package com.hrgait.iar.handler.request;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
@Setter
@Getter
public class BookingRequest {
    @NotNull(message = "Room ID wajib diisi")
    private Long roomId;

    @NotBlank(message = "Nama pemesan wajib diisi")
    private String bookedBy;

    @NotBlank(message = "Tujuan meeting wajib diisi")
    private String purpose;

    @Min(value = 1, message = "Minimal peserta adalah 1 orang")
    private int attendeeCount;

    @NotNull(message = "Waktu mulai wajib diisi")
    @Future(message = "Waktu mulai harus di masa depan")
    private LocalDateTime startTime;

    @NotNull(message = "Waktu selesai wajib diisi")
    @Future(message = "Waktu selesai harus di masa depan")
    private LocalDateTime endTime;
}
