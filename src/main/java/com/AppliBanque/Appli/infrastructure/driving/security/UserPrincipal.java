package com.AppliBanque.Appli.infrastructure.driving.security;

import java.security.Principal;

public record UserPrincipal(
        String login,
        String clientId
) implements Principal {

    @Override
    public String getName() {
        return login;
    }
}