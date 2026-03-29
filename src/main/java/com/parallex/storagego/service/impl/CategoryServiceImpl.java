package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.CategoryDto;
import com.parallex.storagego.entity.Category;
import com.parallex.storagego.exception.BusinessException;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.repository.CategoryRepository;
import com.parallex.storagego.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de Categoría
 */
@Slf4j
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(Long id) {
        log.debug("Obteniendo categoría con ID: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", id));
        return convertToDto(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDto> getAllCategories(Pageable pageable) {
        log.debug("Obteniendo todas las categorías");
        return categoryRepository.findAll(pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDto> searchCategories(String searchTerm, Pageable pageable) {
        log.debug("Buscando categorías con término: {}", searchTerm);
        return categoryRepository.searchCategories(searchTerm, pageable).map(this::convertToDto);
    }

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        log.info("Creando nueva categoría: {}", categoryDto.getNombre());

        // Validar que el nombre no exista
        if (categoryRepository.existsByNombre(categoryDto.getNombre())) {
            throw new BusinessException("CATEGORY_ALREADY_EXISTS",
                    "Ya existe una categoría con el nombre: " + categoryDto.getNombre());
        }

        Category category = Category.builder()
                .nombre(categoryDto.getNombre())
                .descripcion(categoryDto.getDescripcion())
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Categoría creada exitosamente con ID: {}", savedCategory.getId());
        return convertToDto(savedCategory);
    }

    @Override
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        log.info("Actualizando categoría con ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", id));

        // Validar que no exista otro nombre igual
        if (!category.getNombre().equals(categoryDto.getNombre()) &&
                categoryRepository.existsByNombre(categoryDto.getNombre())) {
            throw new BusinessException("CATEGORY_ALREADY_EXISTS",
                    "Ya existe una categoría con el nombre: " + categoryDto.getNombre());
        }

        category.setNombre(categoryDto.getNombre());
        category.setDescripcion(categoryDto.getDescripcion());

        Category updatedCategory = categoryRepository.save(category);
        log.info("Categoría con ID {} actualizada exitosamente", id);
        return convertToDto(updatedCategory);
    }

    @Override
    public void deleteCategory(Long id) {
        log.warn("Eliminando categoría con ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", id));

        // Validar que no tenga productos asociados
        if (!category.getProductos().isEmpty()) {
            throw new BusinessException("CATEGORY_HAS_PRODUCTS",
                    "No se puede eliminar una categoría que tiene productos asociados");
        }

        categoryRepository.delete(category);
        log.warn("Categoría con ID {} eliminada", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String nombre) {
        return categoryRepository.existsByNombre(nombre);
    }

    /**
     * Convierte una entidad Category a CategoryDto
     */
    private CategoryDto convertToDto(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .nombre(category.getNombre())
                .descripcion(category.getDescripcion())
                .fechaCreacion(category.getFechaCreacion())
                .ultimaActualizacion(category.getUltimaActualizacion())
                .build();
    }
}

