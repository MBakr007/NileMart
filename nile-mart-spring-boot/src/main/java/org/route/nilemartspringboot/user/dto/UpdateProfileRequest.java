package org.route.nilemartspringboot.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The profile fields a customer may change. Both are optional: a field that is not sent is kept. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    @Schema(example = "Laila Mostafa")
    @Size(max = 100)
    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String name;

    @Schema(example = "01098765432")
    @Size(max = 20)
    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String phone;
}
