package com.carrental.auth.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
