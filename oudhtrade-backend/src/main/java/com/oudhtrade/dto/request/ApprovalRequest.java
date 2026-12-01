package com.oudhtrade.dto.request;

public record ApprovalRequest(
        String changeSummary,
        String comments,
        Boolean autoPublish
) {
}
