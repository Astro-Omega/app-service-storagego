package com.parallex.storagego.service;

import com.parallex.storagego.dto.CategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interfaz del servicio de Categoría
 */
public interface CategoryService {

    /**
     * Obtiene una categoría por su ID
     */
    CategoryDto getCategoryById(Long id);

    /**
     * Obtiene todas las categorías
     */
    Page<CategoryDto> getAllCategories(Pageable pageable);

    /**
     * Busca categorías por término de búsqueda
     */
    Page<CategoryDto> searchCategories(String searchTerm, Pageable pageable);

    /**
     * Crea una nueva categoría
     */
    CategoryDto createCategory(CategoryDto categoryDto);

    /**
     * Actualiza una categoría existente
     */
    CategoryDto updateCategory(Long id, CategoryDto categoryDto);

    /**
     * Elimina una categoría
     */
    void deleteCategory(Long id);

    /**
     * Verifica si existe una categoría con el nombre dado
     */
    boolean existsByName(String nombre);
}

