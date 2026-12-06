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

        // Conserver les éventuels headers existants
        const headers = new Headers(options.headers || {});

        // Ajouter le JWT à la requête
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
    // 4. APPEL AUX API D'AUTHENTIFICATION
    // ========================================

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

        // Enregistrer le token retourné par Spring Boot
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

            // Éviter les doubles soumissions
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