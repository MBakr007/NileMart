package org.route.nilemartspringboot.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @Schema(example = "Laila Mostafa")
    @NotBlank
    @Size(max = 100)
    private String name;

    @Schema(example = "laila.mostafa@example.com")
    @NotBlank
    @Email
    @Size(max = 150)
    private String email;

    @Schema(example = "StrongPass123")
    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    @Schema(example = "+201098765432")
    @NotBlank
    @Size(max = 20)
    private String phone;
}
