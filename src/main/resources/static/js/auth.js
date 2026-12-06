// ========================================
// 1. SERVICE D'AUTHENTIFICATION
// ========================================

const Auth = {

    tokenKey: "token",

    // Enregistrer le JWT
    saveToken(token) {
        localStorage.setItem(this.tokenKey, token);
    },

    // Récupérer le JWT
    getToken() {
        return localStorage.getItem(this.tokenKey);
    },

    // Supprimer le JWT
    removeToken() {
        localStorage.removeItem(this.tokenKey);
    },

    // Vérifier la présence d'un JWT
    isAuthenticated() {
        return Boolean(this.getToken());
    },

    // Déconnecter l'utilisateur
    logout() {
        this.removeToken();
        window.location.replace("/login");
    },

    // Rediriger si aucun JWT n'est présent
    requireAuth() {

        if (!this.isAuthenticated()) {

            this.logout();

            return false;
        }

        return true;
    },

    // ========================================
    // 2. GESTION CENTRALISÉE DES ERREURS
    // ========================================

    async getErrorMessage(response) {

        try {

            const error = await response.json();

            return error.message
                || `Erreur HTTP : ${response.status}`;

        } catch {

            return `Erreur HTTP : ${response.status}`;
        }
    },

    // ========================================
    // 3. REQUÊTE API AUTHENTIFIÉE
    // ========================================

    async fetch(url, options = {}) {

        const token = this.getToken();

        if (!token) {

            this.logout();

            throw new Error("Authentification requise");
        }

        // Conserver les headers existants
        const headers = new Headers(options.headers || {});

        // Ajouter le JWT
        headers.set("Authorization", `Bearer ${token}`);

        const response = await fetch(url, {
            ...options,
            headers
        });

        // JWT invalide ou expiré
        if (response.status === 401) {

            this.logout();

            throw new Error("Session expirée");
        }

        return response;
    },

    // ========================================
    // 4. CONNEXION ET INSCRIPTION
    // ========================================

    // Méthode commune aux deux formulaires (DRY)
    async authenticate(url, credentials) {

        const response = await fetch(url, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(credentials)
        });

        if (!response.ok) {

            throw new Error(
                await this.getErrorMessage(response)
            );
        }

        const data = await response.json();

        if (!data.token) {

            throw new Error("Token JWT manquant");
        }

        // Enregistrer le JWT
        this.saveToken(data.token);

        // Rediriger vers l'espace bancaire
        window.location.replace("/accounts");
    }
};


// ========================================
// 5. COMPOSANT ALPINE.JS DE CONNEXION
// ========================================

function loginManager() {

    return {

        login: "",
        password: "",

        loading: false,
        errorMessage: "",

        showPassword: false,

        async submitLogin() {

            if (this.loading) {
                return;
            }

            this.errorMessage = "";

            if (!this.login.trim() || !this.password) {

                this.errorMessage =
                    "Veuillez renseigner tous les champs.";

                return;
            }

            this.loading = true;

            try {

                await Auth.authenticate(
                    "/api/auth/login",
                    {
                        login: this.login.trim(),
                        password: this.password
                    }
                );

            } catch (error) {

                this.errorMessage = error.message;

            } finally {

                this.loading = false;
            }
        }
    };
}


// ========================================
// 6. COMPOSANT ALPINE.JS D'INSCRIPTION
// ========================================

function registerManager() {

    return {

        // Données du formulaire
        firstName: "",
        lastName: "",
        login: "",
        password: "",
        confirmPassword: "",

        // États du composant
        loading: false,
        errorMessage: "",
        showPassword: false,

        // Vérifier la correspondance des mots de passe
        get passwordsMatch() {

            return this.password === this.confirmPassword;
        },

        // ========================================
        // INSCRIPTION D'UN NOUVEL UTILISATEUR
        // ========================================

        async submitRegister() {

            // Éviter les doubles soumissions
            if (this.loading) {
                return;
            }

            this.errorMessage = "";

            // Vérifier les champs obligatoires
            if (!this.firstName.trim()
                || !this.lastName.trim()
                || !this.login.trim()
                || !this.password
                || !this.confirmPassword) {

                this.errorMessage =
                    "Veuillez renseigner tous les champs.";

                return;
            }

            // Vérifier la longueur du login
            if (this.login.trim().length < 3) {

                this.errorMessage =
                    "L'identifiant doit contenir au moins 3 caractères.";

                return;
            }

            // Vérifier la longueur du mot de passe
            if (this.password.length < 8) {

                this.errorMessage =
                    "Le mot de passe doit contenir au moins 8 caractères.";

                return;
            }

            // Respecter la limite de BCrypt
            if (new TextEncoder().encode(this.password).length > 72) {

                this.errorMessage =
                    "Le mot de passe ne doit pas dépasser 72 octets.";

                return;
            }

            // Vérifier la confirmation
            if (!this.passwordsMatch) {

                this.errorMessage =
                    "Les mots de passe ne correspondent pas.";

                return;
            }

            this.loading = true;

            try {

                // Réutiliser le service Auth (DRY)
                await Auth.authenticate(
                    "/api/auth/register",
                    {
                        firstName: this.firstName.trim(),
                        lastName: this.lastName.trim(),
                        login: this.login.trim(),
                        password: this.password
                    }
                );

            } catch (error) {

                this.errorMessage = error.message;

            } finally {

                this.loading = false;
            }
        }
    };
}