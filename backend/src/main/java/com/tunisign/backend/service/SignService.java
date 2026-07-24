package com.tunisign.backend.service;

import com.tunisign.backend.dto.SignRequest;
import com.tunisign.backend.dto.SignResponse;
import com.tunisign.backend.entity.Lesson;
import com.tunisign.backend.entity.Sign;
import com.tunisign.backend.exception.ResourceAlreadyExistsException;
import com.tunisign.backend.exception.ResourceNotFoundException;
import com.tunisign.backend.repository.LessonRepository;
import com.tunisign.backend.repository.SignRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SignService {

    private final SignRepository signRepository;
    private final LessonRepository lessonRepository;

    public SignService(SignRepository signRepository, LessonRepository lessonRepository) {
        this.signRepository = signRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional
    public SignResponse create(SignRequest request) {
        String modelLabel = normalizeModelLabel(request.modelLabel());
        ensureModelLabelIsAvailable(modelLabel);

        Sign sign = new Sign();
        applyRequest(sign, request, modelLabel);
        return save(sign, modelLabel);
    }

    @Transactional(readOnly = true)
    public List<SignResponse> getAll() {
        return signRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SignResponse getById(Long id) {
        return toResponse(findSignById(id));
    }

    @Transactional
    public SignResponse update(Long id, SignRequest request) {
        Sign sign = findSignById(id);
        String modelLabel = normalizeModelLabel(request.modelLabel());
        if (signRepository.existsByModelLabelAndIdNot(modelLabel, id)) {
            throw duplicateModelLabel(modelLabel);
        }

        applyRequest(sign, request, modelLabel);
        return save(sign, modelLabel);
    }

    @Transactional
    public void delete(Long id) {
        signRepository.delete(findSignById(id));
    }

    private void applyRequest(Sign sign, SignRequest request, String modelLabel) {
        sign.setWord(request.word().trim());
        sign.setDescription(request.description());
        sign.setImageUrl(request.imageUrl());
        sign.setVideoUrl(request.videoUrl());
        sign.setDifficulty(request.difficulty());
        sign.setModelLabel(modelLabel);
        sign.setLesson(findLessonById(request.lessonId()));
    }

    private SignResponse save(Sign sign, String modelLabel) {
        try {
            return toResponse(signRepository.saveAndFlush(sign));
        } catch (DataIntegrityViolationException exception) {
            // The database unique constraint also handles concurrent requests.
            throw duplicateModelLabel(modelLabel);
        }
    }

    private void ensureModelLabelIsAvailable(String modelLabel) {
        if (signRepository.existsByModelLabel(modelLabel)) {
            throw duplicateModelLabel(modelLabel);
        }
    }

    private Sign findSignById(Long id) {
        return signRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sign with id '" + id + "' was not found"));
    }

    private Lesson findLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson with id '" + id + "' was not found"));
    }

    private String normalizeModelLabel(String modelLabel) {
        return modelLabel.trim();
    }

    private ResourceAlreadyExistsException duplicateModelLabel(String modelLabel) {
        return new ResourceAlreadyExistsException("A sign with model label '" + modelLabel + "' already exists");
    }

    private SignResponse toResponse(Sign sign) {
        Lesson lesson = sign.getLesson();
        return new SignResponse(
                sign.getId(),
                sign.getWord(),
                sign.getDescription(),
                sign.getImageUrl(),
                sign.getVideoUrl(),
                sign.getDifficulty(),
                sign.getModelLabel(),
                sign.getCreatedAt(),
                lesson.getId(),
                lesson.getTitle());
    }
}
