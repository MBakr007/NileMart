package org.route.nilemartspringboot.address.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.route.nilemartspringboot.shipping.enums.Governorate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {
    @Schema(example = "Home")
    @NotBlank
    @Size(max = 30)
    private String label;

    @Schema(example = "Laila Mostafa")
    @NotBlank
    @Size(min = 3, max = 100)
    private String recipientName;

    @Schema(example = "01098765432")
    @NotBlank
    @Size(max = 11)
    private String recipientPhone;

    @Schema(example = "CAIRO")
    @NotNull
    private Governorate governorate;

    @Schema(example = "Nasr City")
    @NotBlank
    @Size(max = 50)
    private String city;

    @Schema(example = "12 Abbas El Akkad St")
    @NotBlank
    @Size(max = 150)
    private String street;

    @Schema(example = "12")
    @NotBlank
    @Size(max = 20)
    private String building;

    @Size(max = 10)
    private String floor;

    @Size(max = 10)
    private String apartment;

    @Schema(example = "Near the pharmacy")
    @Size(max = 200)
    private String notes;
}
