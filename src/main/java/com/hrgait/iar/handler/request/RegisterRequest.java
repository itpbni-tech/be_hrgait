package com.hrgait.iar.handler.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 04/12/2026
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Username wajib diisi")
    private String username;

    @NotBlank(message = "Password wajib diisi")
    private String password;

    @NotBlank(message = "Nama lengkap wajib diisi")
    private String fullName;

    @NotBlank(message = "Nomor telepon wajib diisi")
    private String phoneNumber;

    @Email(message = "Format email tidak valid")
    private String email;
}
