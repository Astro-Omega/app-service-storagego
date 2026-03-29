package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.NotificationDto;
import com.parallex.storagego.entity.Notification;
import com.parallex.storagego.entity.Product;
import com.parallex.storagego.entity.User;
import com.parallex.storagego.entity.enums.NotificationTypeEnum;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.repository.NotificationRepository;
import com.parallex.storagego.repository.UserRepository;
import com.parallex.storagego.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de Notificaciones
 * Maneja todas las notificaciones del sistema
 */
@Slf4j
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> getUserNotifications(Long userId, Pageable pageable) {
        log.debug("Obteniendo notificaciones del usuario: {}", userId);

        // Validar que el usuario exista
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", userId));

        return notificationRepository.findByUsuarioId(userId, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDto> getUnreadNotifications(Long userId, Pageable pageable) {
        log.debug("Obteniendo notificaciones no leídas del usuario: {}", userId);

        // Validar que el usuario exista
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", userId));

        return notificationRepository.findUnreadNotifications(userId, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadNotifications(Long userId) {
        log.debug("Contando notificaciones no leídas del usuario: {}", userId);
        return notificationRepository.countByUsuarioIdAndLeidaFalse(userId);
    }

    @Override
    public NotificationDto markAsRead(Long notificationId) {
        log.debug("Marcando notificación como leída: {}", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificación", "ID", notificationId));

        notification.markAsRead();
        Notification updatedNotification = notificationRepository.save(notification);

        return convertToDto(updatedNotification);
    }

    @Override
    public void markAllAsRead(Long userId) {
        log.info("Marcando todas las notificaciones del usuario {} como leídas", userId);

        // Validar que el usuario exista
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", userId));

        // Obtener todas las notificaciones no leídas del usuario
        notificationRepository.findUnreadNotifications(userId, Pageable.unpaged())
                .forEach(notification -> {
                    notification.markAsRead();
                    notificationRepository.save(notification);
                });

        log.info("Todas las notificaciones del usuario {} han sido marcadas como leídas", userId);
    }

    @Override
    public void deleteNotification(Long notificationId) {
        log.warn("Eliminando notificación: {}", notificationId);

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificación", "ID", notificationId));

        notificationRepository.delete(notification);
        log.warn("Notificación {} eliminada", notificationId);
    }

    @Override
    public void deleteAllUserNotifications(Long userId) {
        log.warn("Eliminando todas las notificaciones del usuario: {}", userId);

        // Validar que el usuario exista
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", userId));

        notificationRepository.deleteByUsuarioId(userId);
        log.warn("Todas las notificaciones del usuario {} han sido eliminadas", userId);
    }

    @Override
    public void notifyProductAdded(Product product) {
        log.info("Notificando adición de producto: {}", product.getNombre());

        // Notificar a todos los usuarios (excepto el que realizó la acción)
        notifyAllAdmins(
                String.format("Nuevo producto agregado: %s", product.getNombre()),
                NotificationTypeEnum.PRODUCT_ADDED,
                String.format("Categoría: %s, Precio: $%.2f", product.getCategoria().getNombre(), product.getPrecio())
        );
    }

    @Override
    public void notifyProductRemoved(Product product) {
        log.info("Notificando eliminación de producto: {}", product.getNombre());

        notifyAllAdmins(
                String.format("Producto removido: %s", product.getNombre()),
                NotificationTypeEnum.PRODUCT_REMOVED,
                String.format("ID: %d", product.getId())
        );
    }

    @Override
    public void notifyStockIncreased(Product product, Integer cantidad, String descripcion) {
        log.info("Notificando aumento de stock para producto: {}", product.getNombre());

        notifyAllAdmins(
                String.format("Stock aumentado: %s (+%d unidades)", product.getNombre(), cantidad),
                NotificationTypeEnum.MOVEMENT_CREATED,
                String.format("Descripción: %s, Nuevo stock: %d", descripcion, product.getCantidad())
        );
    }

    @Override
    public void notifyStockDecreased(Product product, Integer cantidad, String descripcion) {
        log.info("Notificando reducción de stock para producto: {}", product.getNombre());

        notifyAllAdmins(
                String.format("Stock reducido: %s (-%d unidades)", product.getNombre(), cantidad),
                NotificationTypeEnum.MOVEMENT_CREATED,
                String.format("Descripción: %s, Nuevo stock: %d", descripcion, product.getCantidad())
        );
    }

    @Override
    public void notifyLowStock(Product product) {
        log.warn("Notificando stock bajo para producto: {}", product.getNombre());

        notifyAllAdmins(
                String.format("⚠️ ALERTA: Stock bajo en %s", product.getNombre()),
                NotificationTypeEnum.STOCK_LOW,
                String.format("Stock actual: %d, Mínimo requerido: %d", product.getCantidad(), product.getCantidadMinima())
        );
    }

    @Override
    public void notifyUserBanned(User user, String razonBaneo) {
        log.warn("Notificando baneo de usuario: {}", user.getEmail());

        notifyAllAdmins(
                String.format("Usuario baneado: %s", user.getNombre()),
                NotificationTypeEnum.USER_BANNED,
                String.format("Razón: %s", razonBaneo)
        );
    }

    @Override
    public void notifyUserRegistered(User user) {
        log.info("Notificando registro de nuevo usuario: {}", user.getEmail());

        notifyAllAdmins(
                String.format("Nuevo usuario registrado: %s", user.getNombre()),
                NotificationTypeEnum.USER_REGISTERED,
                String.format("Email: %s, Teléfono: %s", user.getEmail(), user.getTelefonoContacto())
        );
    }

    /**
     * Notifica a todos los administradores
     */
    private void notifyAllAdmins(String mensaje, NotificationTypeEnum tipo, String detalles) {
        userRepository.findAll().forEach(user -> {
            if (user.getRole().getRoleCode().equals("ROLE_ADMIN") && !user.getBaneado()) {
                Notification notification = Notification.builder()
                        .usuario(user)
                        .mensaje(mensaje)
                        .tipo(tipo)
                        .detalles(detalles)
                        .leida(false)
                        .build();

                notificationRepository.save(notification);
                log.debug("Notificación enviada al admin: {}", user.getEmail());
            }
        });
    }

    /**
     * Convierte una entidad Notification a NotificationDto
     */
    private NotificationDto convertToDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .usuarioId(notification.getUsuario().getId())
                .mensaje(notification.getMensaje())
                .tipo(notification.getTipo())
                .leida(notification.getLeida())
                .detalles(notification.getDetalles())
                .fechaCreacion(notification.getFechaCreacion())
                .build();
    }
}

