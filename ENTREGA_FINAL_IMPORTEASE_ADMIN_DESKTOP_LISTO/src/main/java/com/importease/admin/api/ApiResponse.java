package com.importease.admin.api;

import java.net.http.HttpHeaders;

public record ApiResponse(int statusCode, String body, HttpHeaders headers) {
    public boolean ok() { return statusCode >= 200 && statusCode < 300; }
}
