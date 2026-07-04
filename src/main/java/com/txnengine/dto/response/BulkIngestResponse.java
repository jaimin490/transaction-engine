package com.txnengine.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkIngestResponse {
    private int totalReceived;
    private int accepted;
    private int rejected;
    private List<RejectionReason> rejectionReasons;
}
