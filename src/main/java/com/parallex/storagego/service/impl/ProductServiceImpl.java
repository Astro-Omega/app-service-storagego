package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.ProductDto;
import com.parallex.storagego.entity.Category;
import com.parallex.storagego.entity.Product;
import com.parallex.storagego.exception.BusinessException;
import com.parallex.storagego.exception.InsufficientStockException;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.repository.CategoryRepository;
import com.parallex.storagego.repository.ProductRepository;
import com.parallex.storagego.service.NotificationService;
import com.parallex.storagego.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Implementación del servicio de Producto
 * Maneja toda la lógica de negocio relacionada con productos e inventario
 */
@Slf4j
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final NotificationService notificationService;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository,
                             NotificationService notificationService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        log.debug("Obteniendo producto con ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));
        return convertToDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getAllActiveProducts(Pageable pageable) {
        log.debug("Obteniendo todos los productos activos");
        return productRepository.findByActivo(true, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> searchProducts(String searchTerm, Pageable pageable) {
        log.debug("Buscando productos con término: {}", searchTerm);
        return productRepository.searchProducts(searchTerm, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getProductsByCategory(Long categoryId, Pageable pageable) {
        log.debug("Obteniendo productos de categoría: {}", categoryId);

        // Validar que la categoría exista
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", categoryId));

        return productRepository.findByCategory(categoryId, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.debug("Obteniendo productos en rango de precio: {} - {}", minPrice, maxPrice);

        if (minPrice.compareTo(BigDecimal.ZERO) < 0 || maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Los precios no pueden ser negativos");
        }

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al máximo");
        }

        return productRepository.findByPriceRange(minPrice, maxPrice, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getLowStockProducts(Pageable pageable) {
        log.debug("Obteniendo productos con stock bajo");
        return productRepository.findLowStockProducts(pageable).map(this::convertToDto);
    }

    @Override
    public ProductDto createProduct(ProductDto productDto) {
        log.info("Creando nuevo producto: {}", productDto.getNombre());

        // Validar datos
        validateProductData(productDto);

        // Validar que el SKU sea único si es proporcionado
        if (productDto.getSku() != null && !productDto.getSku().isEmpty()) {
            if (productRepository.existsBySku(productDto.getSku())) {
                throw new BusinessException("SKU_ALREADY_EXISTS",
                        "Ya existe un producto con el SKU: " + productDto.getSku());
            }
        }

        // Obtener categoría
        Category category = categoryRepository.findById(productDto.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", productDto.getCategoriaId()));

        Product product = Product.builder()
                .nombre(productDto.getNombre())
                .descripcion(productDto.getDescripcion())
                .precio(productDto.getPrecio())
                .cantidad(productDto.getCantidad())
                .cantidadMinima(productDto.getCantidadMinima() != null ? productDto.getCantidadMinima() : 10)
                .sku(productDto.getSku())
                .categoria(category)
                .activo(true)
                .build();

        Product savedProduct = productRepository.save(product);

        // Crear notificación
        notificationService.notifyProductAdded(savedProduct);

        log.info("Producto creado exitosamente con ID: {}", savedProduct.getId());
        return convertToDto(savedProduct);
    }

    @Override
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        log.info("Actualizando producto con ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));

        // Validar datos
        validateProductData(productDto);

        // Validar SKU si cambió
        if (productDto.getSku() != null && !productDto.getSku().isEmpty() &&
                !product.getSku().equals(productDto.getSku())) {
            if (productRepository.existsBySku(productDto.getSku())) {
                throw new BusinessException("SKU_ALREADY_EXISTS",
                        "Ya existe un producto con el SKU: " + productDto.getSku());
            }
        }

        // Actualizar categoría si cambió
        if (!product.getCategoria().getId().equals(productDto.getCategoriaId())) {
            Category category = categoryRepository.findById(productDto.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría", "ID", productDto.getCategoriaId()));
            product.setCategoria(category);
        }

        product.setNombre(productDto.getNombre());
        product.setDescripcion(productDto.getDescripcion());
        product.setPrecio(productDto.getPrecio());
        product.setCantidadMinima(productDto.getCantidadMinima());
        if (productDto.getSku() != null) {
            product.setSku(productDto.getSku());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Producto con ID {} actualizado exitosamente", id);
        return convertToDto(updatedProduct);
    }

    @Override
    public ProductDto increaseStock(Long id, Integer cantidad, String descripcion) {
        log.info("Incrementando stock del producto ID: {} en {} unidades", id, cantidad);

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));

        product.setCantidad(product.getCantidad() + cantidad);
        Product updatedProduct = productRepository.save(product);

        // Notificar
        notificationService.notifyStockIncreased(updatedProduct, cantidad, descripcion);

        log.info("Stock del producto ID {} incrementado a {}", id, updatedProduct.getCantidad());
        return convertToDto(updatedProduct);
    }

    @Override
    public ProductDto reduceStock(Long id, Integer cantidad, String descripcion) {
        log.info("Reduciendo stock del producto ID: {} en {} unidades", id, cantidad);

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));

        // Validar stock disponible
        if (!product.haySufficientStock(cantidad)) {
            throw new InsufficientStockException(product.getNombre(), cantidad, product.getCantidad());
        }

        product.setCantidad(product.getCantidad() - cantidad);
        Product updatedProduct = productRepository.save(product);

        // Notificar
        notificationService.notifyStockDecreased(updatedProduct, cantidad, descripcion);

        // Si el stock es bajo, notificar
        if (updatedProduct.isStockBajo()) {
            notificationService.notifyLowStock(updatedProduct);
        }

        log.info("Stock del producto ID {} reducido a {}", id, updatedProduct.getCantidad());
        return convertToDto(updatedProduct);
    }

    @Override
    public void deactivateProduct(Long id) {
        log.warn("Desactivando producto con ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));

        product.setActivo(false);
        productRepository.save(product);

        // Notificar
        notificationService.notifyProductRemoved(product);

        log.warn("Producto con ID {} desactivado", id);
    }

    @Override
    public ProductDto activateProduct(Long id) {
        log.info("Activando producto con ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", id));

        product.setActivo(true);
        Product activatedProduct = productRepository.save(product);
        log.info("Producto con ID {} activado", id);
        return convertToDto(activatedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getTotalStock(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productId));
        return product.getCantidad();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getCriticalStockProducts(Pageable pageable) {
        log.debug("Obteniendo productos con stock crítico");
        return productRepository.findLowStockProducts(pageable).map(this::convertToDto);
    }

    /**
     * Valida los datos de un producto
     */
    private void validateProductData(ProductDto productDto) {
        if (productDto.getNombre() == null || productDto.getNombre().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }

        if (productDto.getPrecio() == null || productDto.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio debe ser un valor positivo");
        }

        if (productDto.getCantidad() == null || productDto.getCantidad() < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }

        if (productDto.getCategoriaId() == null) {
            throw new IllegalArgumentException("El ID de la categoría no puede ser nulo");
        }
    }

    /**
     * Convierte una entidad Product a ProductDto
     */
    private ProductDto convertToDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .nombre(product.getNombre())
                .descripcion(product.getDescripcion())
                .precio(product.getPrecio())
                .cantidad(product.getCantidad())
                .cantidadMinima(product.getCantidadMinima())
                .sku(product.getSku())
                .activo(product.getActivo())
                .categoriaId(product.getCategoria().getId())
                .categoriaNombre(product.getCategoria().getNombre())
                .stockBajo(product.isStockBajo())
                .fechaCreacion(product.getFechaCreacion())
                .ultimaActualizacion(product.getUltimaActualizacion())
                .build();
    }
}

