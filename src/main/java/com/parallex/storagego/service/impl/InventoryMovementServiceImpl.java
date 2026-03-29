package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.InventoryMovementDto;
import com.parallex.storagego.entity.InventoryMovement;
import com.parallex.storagego.entity.Product;
import com.parallex.storagego.entity.User;
import com.parallex.storagego.entity.enums.MovementTypeEnum;
import com.parallex.storagego.exception.InsufficientStockException;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.repository.InventoryMovementRepository;
import com.parallex.storagego.repository.ProductRepository;
import com.parallex.storagego.repository.UserRepository;
import com.parallex.storagego.service.InventoryMovementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implementación del servicio de Movimientos de Inventario
 * Registra y audita todos los cambios en el inventario
 */
@Slf4j
@Service
@Transactional
public class InventoryMovementServiceImpl implements InventoryMovementService {

    private final InventoryMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public InventoryMovementServiceImpl(InventoryMovementRepository movementRepository,
                                       ProductRepository productRepository, UserRepository userRepository) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryMovementDto getMovementById(Long id) {
        log.debug("Obteniendo movimiento con ID: {}", id);
        InventoryMovement movement = movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", "ID", id));
        return convertToDto(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getAllMovements(Pageable pageable) {
        log.debug("Obteniendo todos los movimientos");
        return movementRepository.findAll(pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getMovementsByProduct(Long productId, Pageable pageable) {
        log.debug("Obteniendo movimientos del producto: {}", productId);

        // Validar que el producto exista
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productId));

        return movementRepository.findByProductoId(productId, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getMovementsByUser(Long userId, Pageable pageable) {
        log.debug("Obteniendo movimientos del usuario: {}", userId);

        // Validar que el usuario exista
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", userId));

        return movementRepository.findByUsuarioId(userId, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getMovementsByType(MovementTypeEnum tipoMovimiento, Pageable pageable) {
        log.debug("Obteniendo movimientos de tipo: {}", tipoMovimiento);
        return movementRepository.findByTipoMovimiento(tipoMovimiento, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getMovementsByDateRange(LocalDateTime startDate, LocalDateTime endDate,
                                                               Pageable pageable) {
        log.debug("Obteniendo movimientos entre {} y {}", startDate, endDate);
        return movementRepository.findByDateRange(startDate, endDate, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryMovementDto> getMovementsByProductAndDateRange(Long productId, LocalDateTime startDate,
                                                                          LocalDateTime endDate, Pageable pageable) {
        log.debug("Obteniendo movimientos del producto {} entre {} y {}", productId, startDate, endDate);

        // Validar que el producto exista
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productId));

        return movementRepository.findByProductoAndDateRange(productId, startDate, endDate, pageable)
                .map(this::convertToDto);
    }

    @Override
    public InventoryMovementDto recordEntrada(Long productoId, Long usuarioId, Integer cantidad, String descripcion) {
        log.info("Registrando entrada de {} unidades del producto {}", cantidad, productoId);

        Product product = productRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productoId));

        User user = userRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", usuarioId));

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        // Crear movimiento
        InventoryMovement movement = InventoryMovement.builder()
                .producto(product)
                .usuario(user)
                .tipoMovimiento(MovementTypeEnum.ENTRADA)
                .cantidad(cantidad)
                .descripcion(descripcion)
                .fechaProcesamiento(LocalDateTime.now())
                .build();

        InventoryMovement savedMovement = movementRepository.save(movement);

        // Actualizar stock del producto
        product.setCantidad(product.getCantidad() + cantidad);
        productRepository.save(product);

        log.info("Entrada registrada exitosamente. Nuevo stock: {}", product.getCantidad());
        return convertToDto(savedMovement);
    }

    @Override
    public InventoryMovementDto recordSalida(Long productoId, Long usuarioId, Integer cantidad, String descripcion) {
        log.info("Registrando salida de {} unidades del producto {}", cantidad, productoId);

        Product product = productRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productoId));

        User user = userRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", usuarioId));

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        // Validar stock disponible
        if (!product.haySufficientStock(cantidad)) {
            throw new InsufficientStockException(product.getNombre(), cantidad, product.getCantidad());
        }

        // Crear movimiento
        InventoryMovement movement = InventoryMovement.builder()
                .producto(product)
                .usuario(user)
                .tipoMovimiento(MovementTypeEnum.SALIDA)
                .cantidad(cantidad)
                .descripcion(descripcion)
                .fechaProcesamiento(LocalDateTime.now())
                .build();

        InventoryMovement savedMovement = movementRepository.save(movement);

        // Actualizar stock del producto
        product.setCantidad(product.getCantidad() - cantidad);
        productRepository.save(product);

        log.info("Salida registrada exitosamente. Nuevo stock: {}", product.getCantidad());
        return convertToDto(savedMovement);
    }

    @Override
    public InventoryMovementDto recordAjuste(Long productoId, Long usuarioId, Integer cantidadAjuste, String descripcion) {
        log.info("Registrando ajuste de {} unidades del producto {}", cantidadAjuste, productoId);

        Product product = productRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productoId));

        User user = userRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", usuarioId));

        if (cantidadAjuste == 0) {
            throw new IllegalArgumentException("La cantidad de ajuste no puede ser cero");
        }

        // Validar que no resulte en stock negativo
        if (cantidadAjuste < 0 && Math.abs(cantidadAjuste) > product.getCantidad()) {
            throw new InsufficientStockException(product.getNombre(), Math.abs(cantidadAjuste), product.getCantidad());
        }

        // Crear movimiento
        InventoryMovement movement = InventoryMovement.builder()
                .producto(product)
                .usuario(user)
                .tipoMovimiento(MovementTypeEnum.AJUSTE)
                .cantidad(Math.abs(cantidadAjuste))
                .descripcion(descripcion)
                .fechaProcesamiento(LocalDateTime.now())
                .build();

        InventoryMovement savedMovement = movementRepository.save(movement);

        // Actualizar stock del producto
        product.setCantidad(product.getCantidad() + cantidadAjuste);
        productRepository.save(product);

        log.info("Ajuste registrado exitosamente. Nuevo stock: {}", product.getCantidad());
        return convertToDto(savedMovement);
    }

    @Override
    public InventoryMovementDto recordDevolucion(Long productoId, Long usuarioId, Integer cantidad, String descripcion) {
        log.info("Registrando devolución de {} unidades del producto {}", cantidad, productoId);

        Product product = productRepository.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "ID", productoId));

        User user = userRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", usuarioId));

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        // Crear movimiento
        InventoryMovement movement = InventoryMovement.builder()
                .producto(product)
                .usuario(user)
                .tipoMovimiento(MovementTypeEnum.DEVOLUCIÓN)
                .cantidad(cantidad)
                .descripcion(descripcion)
                .fechaProcesamiento(LocalDateTime.now())
                .build();

        InventoryMovement savedMovement = movementRepository.save(movement);

        // Actualizar stock del producto
        product.setCantidad(product.getCantidad() + cantidad);
        productRepository.save(product);

        log.info("Devolución registrada exitosamente. Nuevo stock: {}", product.getCantidad());
        return convertToDto(savedMovement);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalMovements() {
        return movementRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countMovementsByType(MovementTypeEnum tipoMovimiento) {
        return movementRepository.findByTipoMovimiento(tipoMovimiento, Pageable.unpaged()).getTotalElements();
    }

    /**
     * Convierte una entidad InventoryMovement a InventoryMovementDto
     */
    private InventoryMovementDto convertToDto(InventoryMovement movement) {
        return InventoryMovementDto.builder()
                .id(movement.getId())
                .productoId(movement.getProducto().getId())
                .productoNombre(movement.getProducto().getNombre())
                .usuarioId(movement.getUsuario().getId())
                .usuarioNombre(movement.getUsuario().getNombre())
                .tipoMovimiento(movement.getTipoMovimiento())
                .cantidad(movement.getCantidad())
                .descripcion(movement.getDescripcion())
                .fechaCreacion(movement.getFechaCreacion())
                .fechaProcesamiento(movement.getFechaProcesamiento())
                .build();
    }
}

