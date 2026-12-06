// ========================================
// 1. INITIALISATION DU COMPOSANT ALPINE.JS
// ========================================

function accountManager() {

    return {

        // URLs des API REST sécurisées
        apiUrl: "/api/accounts",
        accountTypesUrl: "/api/account-types",
        clientUrl: "/api/clients/me",

        // Informations du client connecté
        client: null,

        // Données bancaires
        accounts: [],
        accountTypes: [],

        // Formulaire de création
        newAccount: {
            name: "",
            type: ""
        },

        // États du composant
        ready: false,
        loading: true,
        loadingProfile: true,
        loadingTypes: true,
        submitting: false,

        // Gestion des erreurs
        loadFailed: false,
        profileLoadFailed: false,
        typesLoadFailed: false,

        successMessage: "",
        errorMessage: "",
        profileErrorMessage: "",
        typesErrorMessage: "",

        // ========================================
        // 2. INITIALISER L'ESPACE BANCAIRE
        // ========================================

        async initialize() {

            // Vérifier la présence du JWT
            if (!Auth.requireAuth()) {
                return;
            }

            // Charger le profil et vérifier le JWT
            // auprès du serveur
            await this.loadProfile();

            if (!this.client) {
                return;
            }

            this.ready = true;

            // Charger les données bancaires en parallèle
            await Promise.all([
                this.loadAccounts(),
                this.loadAccountTypes()
            ]);
        },

        // ========================================
        // 3. CHARGER LE PROFIL CLIENT
        // ========================================

        async loadProfile() {

            this.loadingProfile = true;
            this.profileLoadFailed = false;
            this.profileErrorMessage = "";
            this.client = null;

            try {

                const response = await Auth.fetch(
                    this.clientUrl
                );

                if (!response.ok) {

                    throw new Error(
                        await Auth.getErrorMessage(response)
                    );
                }

                this.client = await response.json();

            } catch (error) {

                this.profileLoadFailed = true;
                this.profileErrorMessage = error.message;

            } finally {

                this.loadingProfile = false;
            }
        },

        // ========================================
        // 4. INFORMATIONS DU CLIENT
        // ========================================

        get fullName() {

            if (!this.client) {
                return "";
            }

            return `${this.client.firstName} ${this.client.lastName}`;
        },

        get initials() {

            if (!this.client) {
                return "";
            }

            return (
                this.client.firstName.charAt(0)
                + this.client.lastName.charAt(0)
            ).toUpperCase();
        },

        // ========================================
        // 5. CHARGER LES COMPTES BANCAIRES
        // ========================================

        async loadAccounts() {

            this.loading = true;
            this.loadFailed = false;
            this.errorMessage = "";

            try {

                // Auth.fetch ajoute automatiquement le JWT
                const response = await Auth.fetch(
                    this.apiUrl
                );

                if (!response.ok) {

                    throw new Error(
                        await Auth.getErrorMessage(response)
                    );
                }

                this.accounts = await response.json();

            } catch (error) {

                this.loadFailed = true;
                this.errorMessage = error.message;

            } finally {

                this.loading = false;
            }
        },

        // ========================================
        // 6. CRÉER UN COMPTE BANCAIRE
        // ========================================

        async createAccount() {

            if (this.submitting) {
                return;
            }

            this.successMessage = "";
            this.errorMessage = "";

            // Vérifier la disponibilité des données
            if (this.loadingTypes
                || this.typesLoadFailed
                || this.loading
                || this.loadFailed) {

                this.errorMessage =
                    "Les données nécessaires ne sont pas disponibles.";

                return;
            }

            // Vérifier les champs du formulaire
            if (!this.newAccount.name.trim()
                || !this.newAccount.type) {

                this.errorMessage =
                    "Veuillez renseigner tous les champs.";

                return;
            }

            // Vérifier la cohérence du nom et du type
            if (!this.allowedNames.includes(
                this.newAccount.name
            )) {

                this.errorMessage =
                    "Le nom du compte sélectionné n'est pas autorisé.";

                return;
            }

            this.submitting = true;

            try {

                // Envoyer les données avec le JWT
                const response = await Auth.fetch(
                    this.apiUrl,
                    {
                        method: "POST",

                        headers: {
                            "Content-Type": "application/json"
                        },

                        body: JSON.stringify({
                            name: this.newAccount.name.trim(),
                            type: this.newAccount.type
                        })
                    }
                );

                if (!response.ok) {

                    throw new Error(
                        await Auth.getErrorMessage(response)
                    );
                }

                // Réinitialiser le formulaire
                this.newAccount = {
                    name: "",
                    type: ""
                };

                // Actualiser la liste des comptes
                await this.loadAccounts();

                this.successMessage =
                    "Le compte bancaire a été créé avec succès.";

            } catch (error) {

                this.errorMessage = error.message;

            } finally {

                this.submitting = false;
            }
        },

        // ========================================
        // 7. CALCULER LE SOLDE TOTAL
        // ========================================

        get totalBalance() {

            // Calcul en centimes pour limiter
            // les erreurs d'arrondi
            const totalInCents = this.accounts.reduce(
                (total, account) =>
                    total + Math.round(
                        Number(account.balance) * 100
                    ),
                0
            );

            return totalInCents / 100;
        },

        // ========================================
        // 8. FORMATER LES MONTANTS
        // ========================================

        formatBalance(balance) {

            return new Intl.NumberFormat("fr-FR", {
                style: "currency",
                currency: "EUR"
            }).format(balance);
        },

        // ========================================
        // 9. CHARGER LES TYPES DE COMPTES
        // ========================================

        async loadAccountTypes() {

            this.loadingTypes = true;
            this.typesLoadFailed = false;
            this.typesErrorMessage = "";

            try {

                const response = await Auth.fetch(
                    this.accountTypesUrl
                );

                if (!response.ok) {

                    throw new Error(
                        await Auth.getErrorMessage(response)
                    );
                }

                this.accountTypes = await response.json();

            } catch (error) {

                this.typesLoadFailed = true;
                this.typesErrorMessage = error.message;

            } finally {

                this.loadingTypes = false;
            }
        },

        // ========================================
        // 10. AFFICHER LES LIBELLÉS DES TYPES
        // ========================================

        getAccountLabel(type) {

            const accountType = this.accountTypes.find(
                item => item.type === type
            );

            return accountType
                ? accountType.label
                : type;
        },

        // ========================================
        // 11. RÉCUPÉRER LES NOMS AUTORISÉS
        // ========================================

        get allowedNames() {

            const selectedType = this.accountTypes.find(
                item => item.type === this.newAccount.type
            );

            return selectedType
                ? selectedType.allowedNames
                : [];
        },

        // ========================================
        // 12. GÉRER LE CHANGEMENT DE TYPE
        // ========================================

        onTypeChange() {

            this.errorMessage = "";
            this.successMessage = "";

            this.newAccount.name = "";

            // Sélection automatique si un seul nom
            // est autorisé
            if (this.allowedNames.length === 1) {

                this.newAccount.name =
                    this.allowedNames[0];
            }
        },

        // ========================================
        // 13. DÉCONNEXION
        // ========================================

        logout() {

            Auth.logout();
        }
    };
}