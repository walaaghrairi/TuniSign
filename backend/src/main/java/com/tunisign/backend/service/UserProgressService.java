package com.tunisign.backend.service;

import com.tunisign.backend.dto.UserProgressRequest;
import com.tunisign.backend.dto.UserProgressResponse;
import com.tunisign.backend.entity.Sign;
import com.tunisign.backend.entity.User;
import com.tunisign.backend.entity.UserProgress;
import com.tunisign.backend.exception.ResourceAlreadyExistsException;
import com.tunisign.backend.exception.ResourceNotFoundException;
import com.tunisign.backend.repository.SignRepository;
import com.tunisign.backend.repository.UserProgressRepository;
import com.tunisign.backend.repository.UserRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProgressService {

    private final UserProgressRepository userProgressRepository;
    private final UserRepository userRepository;
    private final SignRepository signRepository;

    public UserProgressService(
            UserProgressRepository userProgressRepository, UserRepository userRepository, SignRepository signRepository) {
        this.userProgressRepository = userProgressRepository;
        this.userRepository = userRepository;
        this.signRepository = signRepository;
    }

    @Transactional
    public UserProgressResponse create(UserProgressRequest request) {
        ensureProgressDoesNotExist(request.userId(), request.signId());

        UserProgress progress = new UserProgress();
        applyRequest(progress, request);
        return save(progress, request.userId(), request.signId());
    }

    @Transactional(readOnly = true)
    public List<UserProgressResponse> getAll() {
        return userProgressRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserProgressResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public UserProgressResponse update(Long id, UserProgressRequest request) {
        UserProgress progress = findById(id);
        if (userProgressRepository.existsByUserIdAndSignIdAndIdNot(request.userId(), request.signId(), id)) {
            throw duplicateProgress(request.userId(), request.signId());
        }

        applyRequest(progress, request);
        return save(progress, request.userId(), request.signId());
    }

    @Transactional
    public void delete(Long id) {
        userProgressRepository.delete(findById(id));
    }

    private void applyRequest(UserProgress progress, UserProgressRequest request) {
        progress.setCompleted(request.completed());
        progress.setBestScore(request.bestScore());
        progress.setLastPracticedAt(request.lastPracticedAt());
        progress.setUser(findUserById(request.userId()));
        progress.setSign(findSignById(request.signId()));
    }

    private void ensureProgressDoesNotExist(Long userId, Long signId) {
        if (userProgressRepository.existsByUserIdAndSignId(userId, signId)) {
            throw duplicateProgress(userId, signId);
        }
    }

    private UserProgressResponse save(UserProgress progress, Long userId, Long signId) {
        try {
            return toResponse(userProgressRepository.saveAndFlush(progress));
        } catch (DataIntegrityViolationException exception) {
            // The unique database constraint protects concurrent requests for the same pair.
            throw duplicateProgress(userId, signId);
        }
    }

    private UserProgress findById(Long id) {
        return userProgressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User progress with id '" + id + "' was not found"));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id '" + id + "' was not found"));
    }

    private Sign findSignById(Long id) {
        return signRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sign with id '" + id + "' was not found"));
    }

    private ResourceAlreadyExistsException duplicateProgress(Long userId, Long signId) {
        return new ResourceAlreadyExistsException(
                "User progress already exists for user '" + userId + "' and sign '" + signId + "'");
    }

    private UserProgressResponse toResponse(UserProgress progress) {
        User user = progress.getUser();
        Sign sign = progress.getSign();
        return new UserProgressResponse(
                progress.getId(),
                progress.isCompleted(),
                progress.getBestScore(),
                progress.getLastPracticedAt(),
                user.getId(),
                user.getEmail(),
                sign.getId(),
                sign.getWord());
    }
}
