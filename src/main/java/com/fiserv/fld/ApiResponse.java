package com.fiserv.fld;

public record ApiResponse(int statusCode, String contentType, String body) {
}

