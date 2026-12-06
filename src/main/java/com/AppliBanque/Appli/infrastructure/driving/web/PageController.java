package com.AppliBanque.Appli.infrastructure.driving.web;

import com.AppliBanque.Appli.domain.model.Client;
import com.AppliBanque.Appli.domain.usecase.GetClient;
import com.AppliBanque.Appli.domain.usecase.ListClients;
import com.AppliBanque.Appli.domain.usecase.CreateClient;
import com.AppliBanque.Appli.domain.exception.ClientAlreadyExistsException;
import com.AppliBanque.Appli.domain.exception.ClientNotFoundException;
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.CreateClientRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

@Controller
public class PageController {

    // ========================================
    // 1. DÉCLARATION DES DÉPENDANCES
    // ========================================

    private final ListClients listClients;
    private final CreateClient createClient;
    private final GetClient getClient;

    // ========================================
    // 2. INJECTION DES DÉPENDANCES
    // ========================================

    public PageController(
            ListClients listClients,
            CreateClient createClient,
            GetClient getClient
    ) {
        this.listClients = listClients;
        this.createClient = createClient;
        this.getClient = getClient;
    }

    // ========================================
    // 3. PAGE D'ACCUEIL : LISTE DES CLIENTS
    // ========================================

    @GetMapping({"/", "/index"})
    public String index(Model model) {

        loadClients(model);

        // Préparer un formulaire vide.
        model.addAttribute(
                "clientForm",
                new CreateClientRequest("", "")
        );

        return "index";
    }

    // ========================================
    // 4. PAGE DES COMPTES D'UN CLIENT
    // ========================================

    @GetMapping("/clients/{id}")
    public String accounts(
            @PathVariable("id") String id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        try {

            // Récupérer le client depuis le domaine.
            Client client = getClient.execute(id);

            // Transmettre les informations à Thymeleaf.
            model.addAttribute("client", client);

            // Transmettre son identifiant à Alpine.js.
            model.addAttribute("clientId", client.id());

            return "accounts";

        } catch (ClientNotFoundException exception) {

            // Gérer le cas d'un client inexistant.
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return "redirect:/index";
        }
    }

    // ========================================
    // 5. CRÉATION D'UN CLIENT
    // ========================================

    @PostMapping("/clients")
    public String create(
            @Valid @ModelAttribute("clientForm")
            CreateClientRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        // Vérifier les erreurs de validation.
        if (bindingResult.hasErrors()) {

            loadClients(model);

            return "index";
        }

        try {

            // Créer le client via le use case.
            createClient.execute(
                    request.firstName(),
                    request.lastName()
            );

            // Afficher un message de confirmation.
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Le client a été créé avec succès."
            );

            return "redirect:/index";

        } catch (ClientAlreadyExistsException exception) {

            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            loadClients(model);

            return "index";
        }
    }

    // ========================================
    // 6. MÉTHODES PRIVÉES UTILITAIRES
    // ========================================

    // Centraliser le chargement des clients (DRY).
    private void loadClients(Model model) {

        model.addAttribute(
                "clients",
                listClients.execute()
        );
    }
}