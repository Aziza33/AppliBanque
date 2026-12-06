// ========================================
// 1. INITIALISATION DU COMPOSANT ALPINE.JS
// ========================================

function accountManager(clientId) {

    return {

        // Identifiant du client transmis par Thymeleaf
        clientId: clientId,

        // URL de notre API REST
        apiUrl: `/api/clients/${encodeURIComponent(clientId)}/accounts`,

        // URL de l'API des types de comptes bancaires
        accountTypesUrl: "/api/account-types",

        // Liste des comptes bancaires
        accounts: [],

        // Liste des types de comptes récupérés depuis Java
        accountTypes: [],

        // Données du formulaire de création
        newAccount: {
            name: "",
            type: ""
        },

        // États du composant
        loading: true,
        submitting: false,
        loadFailed: false,

        // États du chargement des types de comptes
        loadingTypes: true,
        typesLoadFailed: false,

        // Messages affichés à l'utilisateur
        successMessage: "",
        errorMessage: "",
        typesErrorMessage: "",

        // ========================================
        // 2. CHARGER LES COMPTES BANCAIRES
        // ========================================

        async loadAccounts() {

            this.loading = true;
            this.loadFailed = false;
            this.errorMessage = "";

            try {

                // Envoyer une requête GET à notre API REST
                const response = await fetch(this.apiUrl);

                // Vérifier si la requête a réussi
                if (!response.ok) {
                    throw new Error(
                        await this.getErrorMessage(response)
                    );
                }

                // Convertir la réponse JSON
                // et mettre à jour la liste des comptes
                this.accounts = await response.json();

            } catch (error) {

                // Signaler l'échec du chargement
                this.loadFailed = true;

                // Afficher le message d'erreur
                this.errorMessage = error.message;

                console.error(error);

            } finally {

                // Arrêter l'indicateur de chargement
                this.loading = false;
            }
        },

        // ========================================
        // 3. CRÉER UN COMPTE BANCAIRE
        // ========================================

        async createAccount() {

            // Éviter une double soumission
            if (this.submitting) {
                return;
            }

            // Réinitialiser les messages
            this.successMessage = "";
            this.errorMessage = "";

            // Vérifier que les données sont disponibles
            if (this.loadingTypes || this.typesLoadFailed
                || this.loading || this.loadFailed) {

                this.errorMessage =
                    "Les données nécessaires ne sont pas disponibles.";

                return;
            }

            // Vérifier les données du formulaire
            if (!this.newAccount.name.trim()
                || !this.newAccount.type) {

                this.errorMessage =
                    "Veuillez renseigner tous les champs.";

                return;
            }

            // Vérifier que le nom appartient à la liste
            // des noms autorisés pour le type sélectionné
            if (!this.allowedNames.includes(this.newAccount.name)) {

                this.errorMessage =
                    "Le nom du compte sélectionné n'est pas autorisé.";

                return;
            }

            this.submitting = true;

            try {

                // Envoyer une requête POST à notre API REST
                const response = await fetch(this.apiUrl, {

                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    // Convertir les données JavaScript en JSON
                    body: JSON.stringify({
                        name: this.newAccount.name.trim(),
                        type: this.newAccount.type
                    })
                });

                // Vérifier si la création a réussi
                if (!response.ok) {
                    throw new Error(
                        await this.getErrorMessage(response)
                    );
                }

                // Réinitialiser le formulaire
                this.newAccount = {
                    name: "",
                    type: ""
                };

                // Afficher un message de confirmation
                this.successMessage =
                    "Le compte bancaire a été créé avec succès.";

                // Actualiser la liste sans recharger la page
                await this.loadAccounts();

            } catch (error) {

                // Afficher le message d'erreur
                this.errorMessage = error.message;

                console.error(error);

            } finally {

                // Réactiver le bouton de création
                this.submitting = false;
            }
        },

        // ========================================
        // 4. CALCULER LE SOLDE TOTAL
        // ========================================

        get totalBalance() {

            // Additionner les soldes en centimes
            // pour limiter les erreurs d'arrondi JavaScript
            const totalInCents = this.accounts.reduce(
                (total, account) =>
                    total + Math.round(Number(account.balance) * 100),
                0
            );

            // Convertir le résultat en euros
            return totalInCents / 100;
        },

        // ========================================
        // 5. FORMATER LES MONTANTS EN EUROS
        // ========================================

        formatBalance(balance) {

            return new Intl.NumberFormat("fr-FR", {
                style: "currency",
                currency: "EUR"
            }).format(balance);
        },

        // ========================================
        // 6. AFFICHER LES TYPES DE COMPTES
        // ========================================

        getAccountLabel(type) {

            // Correspondance avec notre enum Java AccountType
            // récupérée dynamiquement depuis notre API REST
            const accountType = this.accountTypes.find(
                item => item.type === type
            );

            // Retourner le libellé français
            // ou le type d'origine s'il est inconnu
            return accountType ? accountType.label : type;
        },

        // ========================================
        // 7. GÉRER LES ERREURS DE L'API REST
        // ========================================

        async getErrorMessage(response) {

            try {

                // Récupérer notre ErrorResponse Java
                const error = await response.json();

                // Retourner le message envoyé par le backend
                return error.message
                    || `Erreur HTTP : ${response.status}`;

            } catch {

                // Message par défaut si la réponse
                // ne contient pas de JSON valide
                return `Erreur HTTP : ${response.status}`;
            }
        },

        // ========================================
        // 8. CHARGER LES TYPES DE COMPTES
        // ========================================

        async loadAccountTypes() {

            this.loadingTypes = true;
            this.typesLoadFailed = false;
            this.typesErrorMessage = "";

            try {

                // Envoyer une requête GET à notre API REST
                const response = await fetch(this.accountTypesUrl);

                // Vérifier si la requête a réussi
                if (!response.ok) {
                    throw new Error(
                        await this.getErrorMessage(response)
                    );
                }

                // Récupérer les types et les noms autorisés
                // définis dans notre enum Java AccountType
                this.accountTypes = await response.json();

            } catch (error) {

                // Signaler l'échec du chargement
                this.typesLoadFailed = true;

                // Afficher le message d'erreur
                this.typesErrorMessage = error.message;

                console.error(error);

            } finally {

                // Arrêter l'indicateur de chargement
                this.loadingTypes = false;
            }
        },

        // ========================================
        // 9. RÉCUPÉRER LES NOMS AUTORISÉS
        // ========================================

        get allowedNames() {

            // Rechercher le type sélectionné dans le formulaire
            const selectedType = this.accountTypes.find(
                item => item.type === this.newAccount.type
            );

            // Retourner les noms autorisés pour ce type
            // ou une liste vide si aucun type n'est sélectionné
            return selectedType ? selectedType.allowedNames : [];
        },

        // ========================================
        // 10. GÉRER LE CHANGEMENT DE TYPE
        // ========================================

        onTypeChange() {

            // Réinitialiser les messages
            this.errorMessage = "";
            this.successMessage = "";

            // Réinitialiser le nom du compte
            // pour éviter de conserver un nom incompatible
            this.newAccount.name = "";

            // Si un seul nom est autorisé,
            // le sélectionner automatiquement
            if (this.allowedNames.length === 1) {

                this.newAccount.name = this.allowedNames[0];
            }
        }
    };
}