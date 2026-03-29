package com.parallex.storagego.handler;

import com.parallex.storagego.dto.ApiResponse;
import com.parallex.storagego.exception.BusinessException;
import com.parallex.storagego.exception.InsufficientStockException;
import com.parallex.storagego.exception.ResourceNotFoundException;
import com.parallex.storagego.exception.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para la API REST
 * Implementa la capa de manejo de errores aplicando SOLID y Clean Code
 * 
 * No extiende ResponseEntityExceptionHandler para evitar conflictos de mapeo
 * y mantener control total sobre el manejo de excepciones.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    /**
     * Maneja excepciones de validación de datos de entrada
     */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.error("VALIDATION_ERROR",
                "Error en la validación de los datos");
        response.setData(errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de recursos no encontrados
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {

        ApiResponse<Void> response = ApiResponse.error(ex.getErrorCode(), ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    /**
     * Maneja excepciones de stock insuficiente
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiResponse<Map<String, Integer>>> handleInsufficientStockException(
            InsufficientStockException ex, WebRequest request) {

        Map<String, Integer> stockInfo = new HashMap<>();
        stockInfo.put("requerido", ex.getRequiredQuantity());
        stockInfo.put("disponible", ex.getAvailableQuantity());

        ApiResponse<Map<String, Integer>> response = ApiResponse.error(ex.getErrorCode(), ex.getMessage());
        response.setData(stockInfo);

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    /**
     * Maneja excepciones de autorización
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorizedException(
            UnauthorizedException ex, WebRequest request) {

        ApiResponse<Void> response = ApiResponse.error(ex.getErrorCode(), ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Maneja excepciones de acceso denegado
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {

        ApiResponse<Void> response = ApiResponse.error("ACCESS_DENIED",
                "No tienes permisos suficientes para acceder a este recurso");
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    /**
     * Maneja excepciones de autenticación
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(
            AuthenticationException ex, WebRequest request) {

        String message = "Error de autenticación";
        if (ex instanceof BadCredentialsException) {
            message = "Email o contraseña incorrectos";
        }

        ApiResponse<Void> response = ApiResponse.error("AUTHENTICATION_ERROR", message);
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Maneja excepciones de negocio personalizadas
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            BusinessException ex, WebRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        // Mapear códigos de error a códigos HTTP apropiados
        if ("RESOURCE_NOT_FOUND".equals(ex.getErrorCode())) {
            status = HttpStatus.NOT_FOUND;
        } else if ("UNAUTHORIZED".equals(ex.getErrorCode())) {
            status = HttpStatus.UNAUTHORIZED;
        } else if ("INSUFFICIENT_STOCK".equals(ex.getErrorCode())) {
            status = HttpStatus.CONFLICT;
        }

        ApiResponse<Void> response = ApiResponse.error(ex.getErrorCode(), ex.getMessage());
        return new ResponseEntity<>(response, status);
    }

    /**
     * Maneja todas las excepciones no capturadas
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGlobalException(
            Exception ex, WebRequest request) {

        logger.error("Excepción no manejada: ", ex);

        ApiResponse<Void> response = ApiResponse.error("INTERNAL_SERVER_ERROR",
                "Ha ocurrido un error interno del servidor. Por favor, intenta más tarde.");

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Maneja excepciones de IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {

        ApiResponse<Void> response = ApiResponse.error("INVALID_ARGUMENT", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Maneja excepciones de IllegalStateException
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalStateException(
            IllegalStateException ex, WebRequest request) {

        ApiResponse<Void> response = ApiResponse.error("INVALID_STATE", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}

