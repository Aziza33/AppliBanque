package com.AppliBanque.Appli.infrastructure.driving.rest.exception;

// Notre exception métier
import com.AppliBanque.Appli.domain.exception.ClientAlreadyExistsException;

// Notre nouvelle exception métier : client inexistant
import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;

// Notre format de réponse d'erreur
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.ErrorResponse;

// Les outils Spring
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

// Gestion de la nullabilité avec JSpecify
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

// Cette annotation dit à Spring :
// "Je m'occupe des erreurs des contrôleurs REST."
@RestControllerAdvice

// Les types sont considérés comme non nuls par défaut,
// sauf lorsqu'ils sont explicitement annotés avec @Nullable.
@NullMarked
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    // ========================================
    // 1. CLIENT DÉJÀ EXISTANT : 409
    // ========================================

    @ExceptionHandler(ClientAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleClientExists(
            ClientAlreadyExistsException exception
    ) {

        // On prépare une fiche expliquant l'erreur.
        ErrorResponse error = new ErrorResponse(
                409,
                "Conflict",
                exception.getMessage(),
                LocalDateTime.now()
        );

        // On retourne HTTP 409 avec notre fiche.
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(error);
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

        // On récupère le premier message
        // de validation rencontré.
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Données invalides");

        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                message,
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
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

        ErrorResponse error = new ErrorResponse(
                405,
                "Method Not Allowed",
                "Cette méthode HTTP n'est pas autorisée",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(headers)
                .body(error);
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

        ErrorResponse error = new ErrorResponse(
                404,
                "Not Found",
                "La ressource demandée est introuvable",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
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

        // On récupère le statut HTTP correspondant.
        // HttpStatus.resolve() peut retourner null.
        HttpStatus httpStatus = HttpStatus.resolve(status.value());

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

        ErrorResponse error = new ErrorResponse(
                500,
                "Internal Server Error",
                "Une erreur interne est survenue",
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }

    // ========================================
    // 7. CLIENT INTROUVABLE : 404
    // ========================================

    // Intercepte l'exception déclenchée lorsqu'un client
    // n'existe pas dans la base de données.
    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFound(
            ClientNotFoundException exception
    ) {

        // On prépare une fiche expliquant l'erreur.
        ErrorResponse error = new ErrorResponse(
                404,
                "Not Found",
                exception.getMessage(),
                LocalDateTime.now()
        );

        // On retourne HTTP 404 avec notre fiche.
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    // ========================================
    // 8. ARGUMENTS INVALIDES : 400
    // ========================================

    // Intercepte les exceptions déclenchées lorsqu'un
    // argument transmis ne respecte pas les règles métier.
    //
    // Exemple : un nom de compte incompatible
    // avec le type de compte bancaire sélectionné.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception
    ) {

        // On récupère le message de l'exception.
        String message = exception.getMessage();

        // On prépare une fiche expliquant l'erreur.
        ErrorResponse error = new ErrorResponse(
                400,
                "Bad Request",
                message != null ? message : "Argument invalide",
                LocalDateTime.now()
        );

        // On retourne HTTP 400 avec notre fiche.
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }
}