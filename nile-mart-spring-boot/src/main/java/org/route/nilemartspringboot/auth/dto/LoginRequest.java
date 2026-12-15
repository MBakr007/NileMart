package org.route.nilemartspringboot.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @Schema(example = "ahmed.hassan@example.com")
    @NotBlank
    @Email
    private String email;

    @Schema(example = "password")
    @NotBlank
    private String password;
}
