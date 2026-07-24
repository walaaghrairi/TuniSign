package com.tunisign.backend.service;

import com.tunisign.backend.dto.LessonRequest;
import com.tunisign.backend.dto.LessonResponse;
import com.tunisign.backend.entity.Category;
import com.tunisign.backend.entity.Lesson;
import com.tunisign.backend.exception.ResourceNotFoundException;
import com.tunisign.backend.repository.CategoryRepository;
import com.tunisign.backend.repository.LessonRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CategoryRepository categoryRepository;

    public LessonService(LessonRepository lessonRepository, CategoryRepository categoryRepository) {
        this.lessonRepository = lessonRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public LessonResponse create(LessonRequest request) {
        Lesson lesson = new Lesson();
        applyRequest(lesson, request);
        return toResponse(lessonRepository.saveAndFlush(lesson));
    }

    @Transactional(readOnly = true)
    public List<LessonResponse> getAll() {
        return lessonRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LessonResponse getById(Long id) {
        return toResponse(findLessonById(id));
    }

    @Transactional
    public LessonResponse update(Long id, LessonRequest request) {
        Lesson lesson = findLessonById(id);
        applyRequest(lesson, request);
        return toResponse(lessonRepository.saveAndFlush(lesson));
    }

    @Transactional
    public void delete(Long id) {
        lessonRepository.delete(findLessonById(id));
    }

    private void applyRequest(Lesson lesson, LessonRequest request) {
        lesson.setTitle(request.title().trim());
        lesson.setDescription(request.description());
        lesson.setCategory(findCategoryById(request.categoryId()));
    }

    private Lesson findLessonById(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson with id '" + id + "' was not found"));
    }

    private Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id '" + id + "' was not found"));
    }

    private LessonResponse toResponse(Lesson lesson) {
        Category category = lesson.getCategory();
        return new LessonResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getCreatedAt(),
                category.getId(),
                category.getName());
    }
}
