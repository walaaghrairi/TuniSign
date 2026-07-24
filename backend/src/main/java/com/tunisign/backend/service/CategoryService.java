package com.tunisign.backend.service;

import com.tunisign.backend.dto.CategoryRequest;
import com.tunisign.backend.dto.CategoryResponse;
import com.tunisign.backend.entity.Category;
import com.tunisign.backend.exception.ResourceAlreadyExistsException;
import com.tunisign.backend.exception.ResourceNotFoundException;
import com.tunisign.backend.repository.CategoryRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = normalizeName(request.name());
        ensureNameIsAvailable(name);

        Category category = new Category();
        applyRequest(category, request, name);
        return save(category, name);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findById(id);
        String name = normalizeName(request.name());
        if (categoryRepository.existsByNameAndIdNot(name, id)) {
            throw duplicateName(name);
        }

        applyRequest(category, request, name);
        return save(category, name);
    }

    @Transactional
    public void delete(Long id) {
        categoryRepository.delete(findById(id));
    }

    private Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category with id '" + id + "' was not found"));
    }

    private void ensureNameIsAvailable(String name) {
        if (categoryRepository.existsByName(name)) {
            throw duplicateName(name);
        }
    }

    private CategoryResponse save(Category category, String name) {
        try {
            return toResponse(categoryRepository.saveAndFlush(category));
        } catch (DataIntegrityViolationException exception) {
            // The database constraint covers simultaneous requests with the same name.
            throw duplicateName(name);
        }
    }

    private void applyRequest(Category category, CategoryRequest request, String name) {
        category.setName(name);
        category.setDescription(request.description());
    }

    private String normalizeName(String name) {
        return name.trim();
    }

    private ResourceAlreadyExistsException duplicateName(String name) {
        return new ResourceAlreadyExistsException("A category with name '" + name + "' already exists");
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), category.getCreatedAt());
    }
}
