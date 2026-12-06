package com.AppliBanque.Appli.infrastructure.driving.web;

// Notre use case permettant de récupérer les clients
import com.AppliBanque.Appli.domain.usecase.GetClient;
import com.AppliBanque.Appli.domain.usecase.ListClients;

// Notre use case permettant de créer un client
import com.AppliBanque.Appli.domain.usecase.CreateClient;

// Notre exception métier
import com.AppliBanque.Appli.domain.exception.ClientAlreadyExistsException;

// Notre DTO de création d'un client
import com.AppliBanque.Appli.infrastructure.driving.rest.dto.CreateClientRequest;

// Les outils Spring MVC
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;

// Validation des données
import jakarta.validation.Valid;

// Cette annotation indique que notre contrôleur
// retourne des pages HTML et non des données JSON.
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

        // Récupérer les clients grâce au use case existant
        // et transmettre la liste à Thymeleaf.
        model.addAttribute("clients", listClients.execute());

        // Préparer un formulaire vide pour créer un client.
        model.addAttribute(
                "clientForm",
                new CreateClientRequest("", "")
        );

        // Retourner le template index.html.
        return "index";
    }

    // ========================================
    // 4. PAGE DES COMPTES D'UN CLIENT
    // ========================================

    @GetMapping("/clients/{id}")
    public String accounts(
            @PathVariable("id") String id,
            Model model
    ) {

        // Transmettre l'identifiant du client à Thymeleaf.
        model.addAttribute("clientId", id);

        // Les comptes seront chargés dynamiquement
        // par Alpine.js via notre API REST.

        // Retourner le template accounts.html.
        return "accounts";
    }

    // ========================================
    // 5. CRÉATION D'UN CLIENT
    // ========================================

    @PostMapping("/clients")
    public String create(

            // Récupérer et valider les données du formulaire.
            @Valid @ModelAttribute("clientForm")
            CreateClientRequest request,

            // Récupérer les éventuelles erreurs de validation.
            BindingResult bindingResult,

            Model model,

            // Transmettre un message après la redirection.
            RedirectAttributes redirectAttributes
    ) {

        // Vérifier si le formulaire contient des erreurs.
        if (bindingResult.hasErrors()) {

            // Recharger la liste des clients.
            model.addAttribute("clients", listClients.execute());

            // Réafficher la page avec les erreurs.
            return "index";
        }

        try {

            // Appeler notre use case pour créer le client.
            createClient.execute(
                    request.firstName(),
                    request.lastName()
            );

            // Préparer un message de confirmation.
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Le client a été créé avec succès."
            );

            // Rediriger vers la liste actualisée des clients.
            return "redirect:/index";

        } catch (ClientAlreadyExistsException exception) {

            // Transmettre le message d'erreur métier.
            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            // Recharger la liste des clients.
            model.addAttribute("clients", listClients.execute());

            // Réafficher le formulaire avec le message d'erreur.
            return "index";
        }
    }
}