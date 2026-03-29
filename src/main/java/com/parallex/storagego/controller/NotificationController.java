package com.parallex.storagego.controller;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.dto.NotificationDto;
import com.parallex.storagego.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para gestión de notificaciones
 */
@Slf4j
@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Gestión de notificaciones del sistema")
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Obtiene las notificaciones de un usuario
     */
    @GetMapping("/usuario/{userId}")
    @Operation(summary = "Obtener notificaciones de usuario")
    public ResponseEntity<ApiResponse<Page<NotificationDto>>> getUserNotifications(
            @PathVariable Long userId, Pageable pageable) {
        log.debug("Obteniendo notificaciones del usuario: {}", userId);
        Page<NotificationDto> notifications = notificationService.getUserNotifications(userId, pageable);
        return new ResponseEntity<>(ApiResponse.success(notifications), HttpStatus.OK);
    }

    /**
     * Obtiene las notificaciones no leídas de un usuario
     */
    @GetMapping("/usuario/{userId}/no-leidas")
    @Operation(summary = "Obtener notificaciones no leídas")
    public ResponseEntity<ApiResponse<Page<NotificationDto>>> getUnreadNotifications(
            @PathVariable Long userId, Pageable pageable) {
        log.debug("Obteniendo notificaciones no leídas del usuario: {}", userId);
        Page<NotificationDto> notifications = notificationService.getUnreadNotifications(userId, pageable);
        return new ResponseEntity<>(ApiResponse.success(notifications), HttpStatus.OK);
    }

    /**
     * Cuenta las notificaciones no leídas de un usuario
     */
    @GetMapping("/usuario/{userId}/no-leidas/contar")
    @Operation(summary = "Contar notificaciones no leídas")
    public ResponseEntity<ApiResponse<Long>> countUnreadNotifications(@PathVariable Long userId) {
        log.debug("Contando notificaciones no leídas del usuario: {}", userId);
        long count = notificationService.countUnreadNotifications(userId);
        return new ResponseEntity<>(ApiResponse.success(count), HttpStatus.OK);
    }

    /**
     * Marca una notificación como leída
     */
    @PutMapping("/{id}/leer")
    @Operation(summary = "Marcar notificación como leída")
    public ResponseEntity<ApiResponse<NotificationDto>> markAsRead(@PathVariable Long id) {
        log.debug("Marcando notificación como leída: {}", id);
        NotificationDto notification = notificationService.markAsRead(id);
        return new ResponseEntity<>(ApiResponse.success("Notificación marcada como leída", notification), HttpStatus.OK);
    }

    /**
     * Marca todas las notificaciones de un usuario como leídas
     */
    @PutMapping("/usuario/{userId}/leer-todas")
    @Operation(summary = "Marcar todas como leídas")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(@PathVariable Long userId) {
        log.debug("Marcando todas las notificaciones del usuario {} como leídas", userId);
        notificationService.markAllAsRead(userId);
        return new ResponseEntity<>(ApiResponse.success("Todas las notificaciones marcadas como leídas"), HttpStatus.OK);
    }

    /**
     * Elimina una notificación
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar notificación")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable Long id) {
        log.warn("Eliminando notificación: {}", id);
        notificationService.deleteNotification(id);
        return new ResponseEntity<>(ApiResponse.success("Notificación eliminada"), HttpStatus.OK);
    }

    /**
     * Elimina todas las notificaciones de un usuario
     */
    @DeleteMapping("/usuario/{userId}/eliminar-todas")
    @Operation(summary = "Eliminar todas las notificaciones")
    public ResponseEntity<ApiResponse<String>> deleteAllUserNotifications(@PathVariable Long userId) {
        log.warn("Eliminando todas las notificaciones del usuario: {}", userId);
        notificationService.deleteAllUserNotifications(userId);
        return new ResponseEntity<>(ApiResponse.success("Todas las notificaciones eliminadas"), HttpStatus.OK);
    }
}

