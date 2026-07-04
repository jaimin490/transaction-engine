package com.txnengine.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRuleRequest {

    @NotBlank(message = "keyword must not be blank")
    private String keyword;

    @NotBlank(message = "category must not be blank")
    private String category;

    private String subCategory;

    @NotNull(message = "priority is required")
    @Min(value = 0, message = "priority must be greater than or equal to 0")
    private Integer priority;

    private Boolean isActive;
}
