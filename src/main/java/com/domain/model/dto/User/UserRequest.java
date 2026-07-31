package com.domain.model.dto.User;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class UserRequest {

    private String firstName;

    private String lastName;

    private LocalDate birthDate;

    private String email;

    private String password;

    private Long levelId;

}