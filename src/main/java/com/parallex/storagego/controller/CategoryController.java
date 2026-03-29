package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.CategoryDto;
import com.parallex.storagego.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para gestión de categorías de productos
 */
@Slf4j
@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Gestión de categorías de productos")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Obtiene una categoría por ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    public ResponseEntity<ApiResponse<CategoryDto>> getCategoryById(@PathVariable Long id) {
        log.debug("Obteniendo categoría con ID: {}", id);
        CategoryDto category = categoryService.getCategoryById(id);
        return new ResponseEntity<>(ApiResponse.success(category), HttpStatus.OK);
    }

    /**
     * Obtiene todas las categorías con paginación
     */
    @GetMapping
    @Operation(summary = "Listar todas las categorías")
    public ResponseEntity<ApiResponse<Page<CategoryDto>>> getAllCategories(Pageable pageable) {
        log.debug("Obteniendo todas las categorías");
        Page<CategoryDto> categories = categoryService.getAllCategories(pageable);
        return new ResponseEntity<>(ApiResponse.success(categories), HttpStatus.OK);
    }

    /**
     * Busca categorías por término
     */
    @GetMapping("/buscar")
    @Operation(summary = "Buscar categorías")
    public ResponseEntity<ApiResponse<Page<CategoryDto>>> searchCategories(
            @RequestParam String searchTerm, Pageable pageable) {
        log.debug("Buscando categorías con término: {}", searchTerm);
        Page<CategoryDto> categories = categoryService.searchCategories(searchTerm, pageable);
        return new ResponseEntity<>(ApiResponse.success(categories), HttpStatus.OK);
    }

    /**
     * Crea una nueva categoría
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear nueva categoría")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        log.info("Creando nueva categoría: {}", categoryDto.getNombre());
        CategoryDto createdCategory = categoryService.createCategory(categoryDto);
        return new ResponseEntity<>(
                ApiResponse.success("Categoría creada exitosamente", createdCategory),
                HttpStatus.CREATED
        );
    }

    /**
     * Actualiza una categoría
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar categoría")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable Long id, @Valid @RequestBody CategoryDto categoryDto) {
        log.info("Actualizando categoría con ID: {}", id);
        CategoryDto updatedCategory = categoryService.updateCategory(id, categoryDto);
        return new ResponseEntity<>(
                ApiResponse.success("Categoría actualizada", updatedCategory),
                HttpStatus.OK
        );
    }

    /**
     * Elimina una categoría
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar categoría")
    public ResponseEntity<ApiResponse<String>> deleteCategory(@PathVariable Long id) {
        log.warn("Eliminando categoría con ID: {}", id);
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(
                ApiResponse.success("Categoría eliminada"),
                HttpStatus.OK
        );
    }
}

