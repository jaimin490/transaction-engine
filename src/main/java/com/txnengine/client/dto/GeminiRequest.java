package com.txnengine.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeminiRequest {
    private List<GeminiContent> contents;

    @JsonProperty("generationConfig")
    private GeminiGenerationConfig generationConfig;
}
