// ========================================
// COMPOSANT ALPINE.JS - COURS DE BOURSE
// ========================================

function stockManager() {

    return {

        // ========================================
        // 1. DONNÉES ET ÉTATS
        // ========================================

        apiUrl: "/api/stocks",

        stocks: [],
        search: "",

        ready: false,
        loading: true,
        loadFailed: false,
        errorMessage: "",


        // ========================================
        // 2. INITIALISATION
        // ========================================

        async initialize() {

            // Réutiliser le service Auth existant
            if (!Auth.requireAuth()) {
                return;
            }

            // Charger les cours depuis l'API REST
            await this.loadStocks();
        },


        // ========================================
        // 3. CHARGEMENT DES COURS DE BOURSE
        // ========================================

        async loadStocks() {

            if (!Auth.requireAuth()) {
                return;
            }

            this.loading = true;
            this.loadFailed = false;
            this.errorMessage = "";

            try {

                // Auth.fetch ajoute automatiquement le JWT
                const response = await Auth.fetch(this.apiUrl);

                if (!response.ok) {

                    throw new Error(
                        await Auth.getErrorMessage(response)
                    );
                }

                // Récupérer les données JSON
                this.stocks = await response.json();

                // Afficher la page après validation du JWT
                this.ready = true;

            } catch (error) {

                this.loadFailed = true;
                this.errorMessage = error.message;

            } finally {

                this.loading = false;
            }
        },


        // ========================================
        // 4. RECHERCHE D'UNE ACTION
        // ========================================

        get filteredStocks() {

            const query = this.search.trim().toLowerCase();

            return this.stocks.filter(stock =>

                stock.name.toLowerCase().includes(query)

                || stock.symbol.toLowerCase().includes(query)
            );
        },


        // ========================================
        // 5. INDICATEURS BOURSIERS
        // ========================================

        get totalStocks() {

            return this.stocks.length;
        },

        get risingStocks() {

            return this.stocks.filter(
                stock => stock.variation > 0
            ).length;
        },

        get fallingStocks() {

            return this.stocks.filter(
                stock => stock.variation < 0
            ).length;
        },


        // ========================================
        // 6. FORMATAGE DES VALEURS
        // ========================================

        formatPrice(price) {

            return new Intl.NumberFormat("fr-FR", {

                style: "currency",
                currency: "EUR"

            }).format(price);
        },

        formatVariation(variation) {

            return new Intl.NumberFormat("fr-FR", {

                style: "percent",
                minimumFractionDigits: 2,
                maximumFractionDigits: 2,
                signDisplay: "exceptZero"

            }).format(variation / 100);
        },


        // ========================================
        // 7. COULEUR DE LA VARIATION
        // ========================================

        getVariationClass(variation) {

            if (variation > 0) {
                return "text-success";
            }

            if (variation < 0) {
                return "text-danger";
            }

            return "text-secondary";
        },


        // ========================================
        // 8. DÉCONNEXION
        // ========================================

        logout() {

            Auth.logout();
        }
    };
}