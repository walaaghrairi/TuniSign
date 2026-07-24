package com.tunisign.backend.dto;

/** JWT returned after successful authentication. */
public record AuthenticationResponse(String token) {
}
