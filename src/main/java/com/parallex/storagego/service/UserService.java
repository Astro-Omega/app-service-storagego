package com.parallex.storagego.service;

import com.parallex.storagego.dto.UserDto;
import com.parallex.storagego.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interfaz del servicio de Usuario
 * Define contratos para operaciones relacionadas con usuarios
 */
public interface UserService {

    /**
     * Obtiene un usuario por su ID
     */
    UserDto getUserById(Long id);

    /**
     * Obtiene un usuario por su email
     */
    User getUserByEmail(String email);

    /**
     * Obtiene todos los usuarios con paginación
     */
    Page<UserDto> getAllUsers(Pageable pageable);

    /**
     * Busca usuarios por un término de búsqueda
     */
    Page<UserDto> searchUsers(String searchTerm, Pageable pageable);

    /**
     * Obtiene todos los usuarios baneados
     */
    Page<UserDto> getBannedUsers(Pageable pageable);

    /**
     * Actualiza la información del usuario
     */
    UserDto updateUser(Long id, UserDto userDto);

    /**
     * Banea a un usuario
     */
    UserDto banUser(Long id, String razonBaneo);

    /**
     * Desbanea a un usuario
     */
    UserDto unbanUser(Long id);

    /**
     * Desactiva una cuenta de usuario
     */
    UserDto deactivateUser(Long id);

    /**
     * Activa una cuenta de usuario
     */
    UserDto activateUser(Long id);

    /**
     * Cuenta el total de usuarios activos
     */
    long countActiveUsers();

    /**
     * Cuenta el total de usuarios baneados
     */
    long countBannedUsers();
}

