package com.parallex.storagego.service;

import com.parallex.storagego.dto.NotificationDto;
import com.parallex.storagego.entity.Product;
import com.parallex.storagego.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interfaz del servicio de Notificaciones
 * Maneja el sistema de notificaciones para usuarios
 */
public interface NotificationService {

    /**
     * Obtiene las notificaciones de un usuario
     */
    Page<NotificationDto> getUserNotifications(Long userId, Pageable pageable);

    /**
     * Obtiene las notificaciones no leídas de un usuario
     */
    Page<NotificationDto> getUnreadNotifications(Long userId, Pageable pageable);

    /**
     * Cuenta las notificaciones no leídas de un usuario
     */
    long countUnreadNotifications(Long userId);

    /**
     * Marca una notificación como leída
     */
    NotificationDto markAsRead(Long notificationId);

    /**
     * Marca todas las notificaciones de un usuario como leídas
     */
    void markAllAsRead(Long userId);

    /**
     * Elimina una notificación
     */
    void deleteNotification(Long notificationId);

    /**
     * Elimina todas las notificaciones de un usuario
     */
    void deleteAllUserNotifications(Long userId);

    // Métodos para disparar notificaciones específicas
    void notifyProductAdded(Product product);
    void notifyProductRemoved(Product product);
    void notifyStockIncreased(Product product, Integer cantidad, String descripcion);
    void notifyStockDecreased(Product product, Integer cantidad, String descripcion);
    void notifyLowStock(Product product);
    void notifyUserBanned(User user, String razonBaneo);
    void notifyUserRegistered(User user);
}

