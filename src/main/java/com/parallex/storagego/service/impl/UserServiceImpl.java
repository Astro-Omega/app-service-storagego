package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.UserDto;
import com.parallex.storagego.entity.User;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.repository.UserRepository;
import com.parallex.storagego.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de Usuario
 * Aplica los principios SOLID y patrones de Clean Code
 */
@Slf4j
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        log.debug("Obteniendo usuario con ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));
        return convertToDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        log.debug("Obteniendo usuario con email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "email", email));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        log.debug("Obteniendo todos los usuarios con paginación: {}", pageable);
        return userRepository.findAll(pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> searchUsers(String searchTerm, Pageable pageable) {
        log.debug("Buscando usuarios con término: {}", searchTerm);
        return userRepository.searchUsers(searchTerm, pageable).map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getBannedUsers(Pageable pageable) {
        log.debug("Obteniendo usuarios baneados");
        return userRepository.findByBaneado(true, pageable).map(this::convertToDto);
    }

    @Override
    public UserDto updateUser(Long id, UserDto userDto) {
        log.info("Actualizando usuario con ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));

        user.setNombre(userDto.getNombre());
        user.setTelefonoContacto(userDto.getTelefonoContacto());
        user.setDireccion(userDto.getDireccion());

        User updatedUser = userRepository.save(user);
        log.info("Usuario con ID {} actualizado exitosamente", id);
        return convertToDto(updatedUser);
    }

    @Override
    public UserDto banUser(Long id, String razonBaneo) {
        log.warn("Baneando usuario con ID: {} - Razón: {}", id, razonBaneo);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));

        user.setBaneado(true);
        user.setRazonBaneo(razonBaneo);
        user.setActivo(false);

        User bannedUser = userRepository.save(user);
        log.warn("Usuario con ID {} ha sido baneado", id);
        return convertToDto(bannedUser);
    }

    @Override
    public UserDto unbanUser(Long id) {
        log.info("Desbaneando usuario con ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));

        user.setBaneado(false);
        user.setRazonBaneo(null);
        user.setActivo(true);

        User unbannedUser = userRepository.save(user);
        log.info("Usuario con ID {} ha sido desbaneado", id);
        return convertToDto(unbannedUser);
    }

    @Override
    public UserDto deactivateUser(Long id) {
        log.info("Desactivando usuario con ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));

        user.setActivo(false);
        User deactivatedUser = userRepository.save(user);
        log.info("Usuario con ID {} ha sido desactivado", id);
        return convertToDto(deactivatedUser);
    }

    @Override
    public UserDto activateUser(Long id) {
        log.info("Activando usuario con ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "ID", id));

        if (!user.getBaneado()) {
            user.setActivo(true);
        }

        User activatedUser = userRepository.save(user);
        log.info("Usuario con ID {} ha sido activado", id);
        return convertToDto(activatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.findByActivo(true, Pageable.unpaged()).getTotalElements();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBannedUsers() {
        return userRepository.findByBaneado(true, Pageable.unpaged()).getTotalElements();
    }

    /**
     * Convierte una entidad User a UserDto
     */
    private UserDto convertToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .role(user.getRole())
                .activo(user.getActivo())
                .baneado(user.getBaneado())
                .razonBaneo(user.getRazonBaneo())
                .telefonoContacto(user.getTelefonoContacto())
                .direccion(user.getDireccion())
                .fechaCreacion(user.getFechaCreacion())
                .ultimaActualizacion(user.getUltimaActualizacion())
                .build();
    }
}

