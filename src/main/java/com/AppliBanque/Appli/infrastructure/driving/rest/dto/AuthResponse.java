package com.AppliBanque.Appli.infrastructure.driving.rest.dto;

public record AuthResponse(

        String token,
        String login,
        String clientId

) {

    // Ne jamais afficher le JWT dans les logs
    @Override
    public String toString() {
        return "AuthResponse[login=" + login + "]";
    }
}