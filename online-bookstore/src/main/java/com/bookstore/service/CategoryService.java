
package com.bookstore.service;

import com.bookstore.dto.CategoryRequestDTO;
import com.bookstore.dto.CategoryResponseDTO;
import com.bookstore.entity.Category;
import com.bookstore.repository.CategoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Convert Entity to Response DTO
    private CategoryResponseDTO convertToDTO(Category category) {

        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    // Find category by ID
    private Category findCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with ID: " + id
                ));
    }

    // Create category
    public CategoryResponseDTO createCategory(CategoryRequestDTO dto) {

        String categoryName = dto.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        Category category = new Category();

        category.setName(categoryName);
        category.setDescription(dto.getDescription());

        Category savedCategory = categoryRepository.save(category);

        return convertToDTO(savedCategory);
    }

    // Get all categories
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get category by ID
    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {

        Category category = findCategory(id);

        return convertToDTO(category);
    }

    // Update category
    public CategoryResponseDTO updateCategory(
            Long id,
            CategoryRequestDTO dto) {

        Category existingCategory = findCategory(id);

        String categoryName = dto.getName().trim();

        categoryRepository.findByNameIgnoreCase(categoryName)
                .filter(category -> !category.getId().equals(id))
                .ifPresent(category -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Category name already exists"
                    );
                });

        existingCategory.setName(categoryName);
        existingCategory.setDescription(dto.getDescription());

        Category updatedCategory =
                categoryRepository.save(existingCategory);

        return convertToDTO(updatedCategory);
    }

    // Delete category
    public void deleteCategory(Long id) {

        Category category = findCategory(id);

        if (!category.getBooks().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete category because books are assigned to it"
            );
        }

        categoryRepository.delete(category);
    }
}
