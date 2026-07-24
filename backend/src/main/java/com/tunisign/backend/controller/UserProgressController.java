package com.tunisign.backend.controller;

import com.tunisign.backend.dto.UserProgressRequest;
import com.tunisign.backend.dto.UserProgressResponse;
import com.tunisign.backend.service.UserProgressService;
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
@RequestMapping("/api/user-progress")
public class UserProgressController {

    private final UserProgressService userProgressService;

    public UserProgressController(UserProgressService userProgressService) {
        this.userProgressService = userProgressService;
    }

    @PostMapping
    public ResponseEntity<UserProgressResponse> create(@Valid @RequestBody UserProgressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userProgressService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<UserProgressResponse>> getAll() {
        return ResponseEntity.ok(userProgressService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProgressResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userProgressService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserProgressResponse> update(
            @PathVariable Long id, @Valid @RequestBody UserProgressRequest request) {
        return ResponseEntity.ok(userProgressService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userProgressService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
