package com.parallex.storagego.service.impl;

import com.parallex.storagego.dto.AuthResponseDto;
import com.parallex.storagego.dto.LoginDto;
import com.parallex.storagego.dto.UserDto;
import com.parallex.storagego.dto.UserRegistrationDto;
import com.parallex.storagego.entity.User;
import com.parallex.storagego.entity.enums.RoleEnum;
import com.parallex.storagego.exception.BusinessException;
import com.parallex.storagego.repository.UserRepository;
import com.parallex.storagego.security.JwtTokenProvider;
import com.parallex.storagego.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de Autenticación
 */
@Slf4j
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
                          UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthResponseDto register(UserRegistrationDto registrationDto) {
        log.info("Registrando nuevo usuario con email: {}", registrationDto.getEmail());

        // Validar que las contraseñas coincidan
        if (!registrationDto.getPassword().equals(registrationDto.getPasswordConfirmation())) {
            throw new BusinessException("PASSWORDS_MISMATCH", "Las contraseñas no coinciden");
        }

        // Validar que el email no esté registrado
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS", 
                    "El email ya está registrado en el sistema");
        }

        // Crear nuevo usuario
        User newUser = User.builder()
                .nombre(registrationDto.getNombre())
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .telefonoContacto(registrationDto.getTelefonoContacto())
                .direccion(registrationDto.getDireccion())
                .role(RoleEnum.USER)
                .activo(true)
                .baneado(false)
                .build();

        User savedUser = userRepository.save(newUser);
        log.info("Usuario registrado exitosamente con email: {}", savedUser.getEmail());

        // Generar token JWT
        String token = jwtTokenProvider.generateTokenFromEmail(savedUser.getEmail());

        // Retornar respuesta de autenticación
        UserDto userDto = convertToDto(savedUser);
        return new AuthResponseDto(token, "Bearer", userDto);
    }

    @Override
    public AuthResponseDto login(LoginDto loginDto) {
        log.info("Intentando autenticar usuario con email: {}", loginDto.getEmail());

        try {
            // Autenticar usando AuthenticationManager
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    )
            );

            // Obtener el usuario
            User user = userRepository.findByEmail(loginDto.getEmail())
                    .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "Usuario no encontrado"));

            // Generar token JWT
            String token = jwtTokenProvider.generateToken(authentication);

            UserDto userDto = convertToDto(user);
            log.info("Usuario autenticado exitosamente: {}", loginDto.getEmail());

            return new AuthResponseDto(token, "Bearer", userDto);
        } catch (Exception ex) {
            log.error("Error de autenticación para usuario: {}", loginDto.getEmail());
            throw new BusinessException("AUTHENTICATION_FAILED", "Email o contraseña incorrectos");
        }
    }

    @Override
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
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
                .telefonoContacto(user.getTelefonoContacto())
                .direccion(user.getDireccion())
                .fechaCreacion(user.getFechaCreacion())
                .ultimaActualizacion(user.getUltimaActualizacion())
                .build();
    }
}

