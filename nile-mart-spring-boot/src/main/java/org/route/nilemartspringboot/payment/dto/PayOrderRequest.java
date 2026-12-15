package org.route.nilemartspringboot.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOrderRequest {
    /** The token the client got from the card provider, for example tok_success. */
    @NotBlank
    @Size(max = 100)
    private String cardToken;
}
