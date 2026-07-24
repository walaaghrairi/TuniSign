package com.tunisign.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Temporary endpoint for verifying JWT-protected routes. */
@RestController
public class TestController {

    @GetMapping("/api/test")
    public String test() {
        return "JWT authentication works!";
    }
}
