package com.txnengine.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiGenerationConfig {
    @JsonProperty("responseMimeType")
    private String responseMimeType;
}
