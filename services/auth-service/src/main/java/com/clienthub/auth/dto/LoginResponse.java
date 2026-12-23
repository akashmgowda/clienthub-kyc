package com.clienthub.auth.dto;
public record LoginResponse(String accessToken, String tokenType, int expiresIn, String role) {}
