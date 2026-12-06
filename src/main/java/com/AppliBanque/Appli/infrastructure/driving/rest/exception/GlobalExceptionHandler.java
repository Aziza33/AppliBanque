package com.AppliBanque.Appli.infrastructure.driving.rest.exception;

import com.AppliBanque.Appli.domain.exception.ClientAlreadyExistsException;
import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;
import com.AppliBanque.Appli.domain.exception.UserAlreadyExistsException;
import com.AppliBanque.Appli.domain.exception.UserNotFoundException;

import com.AppliBanque.Appli.infrastructure.driving.rest.dto.ErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import org.springframework.context.support.DefaultMessageSourceResolvable;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

@RestControllerAdvice
@NullMarked
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    // ========================================
    // 1. CLIENT OU UTILISATEUR EXISTANT : 409
    // ========================================

    @ExceptionHandler({
            ClientAlreadyExistsException.class,
            UserAlreadyExistsException.class
    })
    public ResponseEntity<ErrorResponse> handleAlreadyExists(
            RuntimeException exception
    ) {

        return buildError(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // ========================================
    // 2. DONNÉES INVALIDES : 400
    // ========================================

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Données invalides");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createError(
                        HttpStatus.BAD_REQUEST,
                        message
                ));
    }

    // ========================================
    // 3. MAUVAISE MÉTHODE HTTP : 405
    // ========================================

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(headers)
                .body(createError(
                        HttpStatus.METHOD_NOT_ALLOWED,
                        "Cette méthode HTTP n'est pas autorisée"
                ));
    }

    // ========================================
    // 4. RESSOURCE INTROUVABLE : 404
    // ========================================

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(createError(
                        HttpStatus.NOT_FOUND,
                        "La ressource demandée est introuvable"
                ));
    }

    // ========================================
    // 5. AUTRES ERREURS SPRING
    // ========================================

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        HttpStatus httpStatus =
                HttpStatus.resolve(status.value());

        ErrorResponse error = new ErrorResponse(
                status.value(),
                httpStatus != null
                        ? httpStatus.getReasonPhrase()
                        : "HTTP Error",
                "La requête n'a pas pu être traitée",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(status)
                .headers(headers)
                .body(error);
    }

    // ========================================
    // 6. ERREURS INATTENDUES : 500
    // ========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception exception
    ) {

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue"
        );
    }

    // ========================================
    // 7. CLIENT INTROUVABLE : 404
    // ========================================

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFound(
            ClientNotFoundException exception
    ) {

        return buildError(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    // ========================================
    // 8. ARGUMENTS INVALIDES : 400
    // ========================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception
    ) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    // ========================================
    // 9. AUTHENTIFICATION INCORRECTE : 401
    // TP6
    // ========================================

    @ExceptionHandler({
            AuthenticationException.class,
            UserNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleAuthentication(
            RuntimeException exception
    ) {

        // Message identique pour un login inconnu
        // ou un mot de passe incorrect.
        // Ne pas révéler l'existence d'un utilisateur.

        return buildError(
                HttpStatus.UNAUTHORIZED,
                "Identifiants incorrects"
        );
    }

    // ========================================
    // 10. ACCÈS INTERDIT : 403
    // TP6
    // ========================================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException exception
    ) {

        return buildError(
                HttpStatus.FORBIDDEN,
                "Vous n'êtes pas autorisé à accéder à cette ressource"
        );
    }

    // ========================================
    // 11. MÉTHODES COMMUNES - DRY
    // ========================================

    // Construire le contenu de la réponse d'erreur
    private ErrorResponse createError(
            HttpStatus status,
            @Nullable String message
    ) {

        return new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message != null ? message : "Une erreur est survenue",
                LocalDateTime.now()
        );
    }

    // Construire la réponse HTTP
    private ResponseEntity<ErrorResponse> buildError(
            HttpStatus status,
            @Nullable String message
    ) {

        return ResponseEntity
                .status(status)
                .body(createError(status, message));
    }
}