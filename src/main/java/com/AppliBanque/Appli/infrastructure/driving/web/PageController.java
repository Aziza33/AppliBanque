package com.AppliBanque.Appli.infrastructure.driving.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // ========================================
    // 1. PAGE D'ACCUEIL
    // ========================================

    @GetMapping({"/", "/index"})
    public String index() {

        // Rediriger vers la page de connexion
        return "redirect:/login";
    }

    // ========================================
    // 2. PAGE DE CONNEXION
    // ========================================

    @GetMapping("/login")
    public String login() {

        return "login";
    }

    // ========================================
    // 3. PAGE D'INSCRIPTION
    // ========================================

    @GetMapping("/register")
    public String register() {

        return "register";
    }

    // ========================================
    // 4. ESPACE BANCAIRE PERSONNEL
    // ========================================

    @GetMapping("/accounts")
    public String accounts() {

        return "accounts";
    }

    // ========================================
    // 5. PAGE DES COURS DE BOURSE
    // ========================================

    @GetMapping("/stocks")
    public String stocks() {

        return "stocks";
    }
}