package com.AppliBanque.Appli.domain.exception;

// Exception métier déclenchée lorsqu'un login
// est déjà utilisé par un autre utilisateur.
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}