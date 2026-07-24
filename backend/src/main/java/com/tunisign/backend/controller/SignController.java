package com.tunisign.backend.controller;

import com.tunisign.backend.dto.SignRequest;
import com.tunisign.backend.dto.SignResponse;
import com.tunisign.backend.service.SignService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signs")
public class SignController {

    private final SignService signService;

    public SignController(SignService signService) {
        this.signService = signService;
    }

    @PostMapping
    public ResponseEntity<SignResponse> create(@Valid @RequestBody SignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(signService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<SignResponse>> getAll() {
        return ResponseEntity.ok(signService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SignResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(signService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SignResponse> update(@PathVariable Long id, @Valid @RequestBody SignRequest request) {
        return ResponseEntity.ok(signService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        signService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
