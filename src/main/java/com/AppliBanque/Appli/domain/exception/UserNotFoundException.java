package com.AppliBanque.Appli.domain.exception;

// Exception métier déclenchée lorsqu'un
// utilisateur est introuvable.
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException() {
        super("Utilisateur introuvable");
    }
}