package com.tasky.share.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ShareStatusResponse(
    boolean isActive,
    String url
) {

    public static ShareStatusResponse active(String url) {
        return new ShareStatusResponse(true, url);
    }

    public static ShareStatusResponse inactive() {
        return new ShareStatusResponse(false, null);
    }
}
