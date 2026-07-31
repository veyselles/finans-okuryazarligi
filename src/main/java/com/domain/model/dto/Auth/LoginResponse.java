package com.domain.model.dto.Auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String token; // JWT token for authenticated requests

}
