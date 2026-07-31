package com.domain.model.dto.Auth;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import lombok.NoArgsConstructor;

// İstemci tarafından kayıt işlemi için gönderilen JSON verisini tutan DTO sınıfı.
// DTO (Data Transfer Object): veri taşıma amacıyla kullanılır, iş mantığı içermez.
// Lombok notasyonları sayesinde getter/setter ve parametresiz kurucu otomatik oluşturulur.
@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String email;

    private String username;

    private String password;
}