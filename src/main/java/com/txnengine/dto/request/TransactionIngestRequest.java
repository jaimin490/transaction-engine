package com.txnengine.dto.request;

import com.txnengine.entity.TransactionSource;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionIngestRequest {

    @NotBlank(message = "merchantName must not be blank")
    @Size(max = 255, message = "merchantName must not exceed 255 characters")
    private String merchantName;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "currency must not be blank")
    @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be exactly 3 uppercase letters")
    private String currency;

    @NotNull(message = "transactionDate is required")
    @PastOrPresent(message = "transactionDate must not be in the future")
    private LocalDate transactionDate;

    @NotNull(message = "source is required")
    private TransactionSource source;

}
