
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// ============================================================================
// Partie 1 : Produits et Stock
// ============================================================================

data class Produit(val id: Int, val nom: String, var quantite: Int) {
    fun afficherDetails() {
        println("Produit ID: $id | Nom: $nom | Quantité: $quantite")
    }
}

class Stock {
    private val produits = mutableMapOf<Int, Produit>()

    fun ajouterProduit(produit: Produit) {
        produits[produit.id] = produit
        println("Produit ajouté : ${produit.nom} avec ${produit.quantite} unités.")
    }

    suspend fun ajouterQuantite(idProduit: Int, quantite: Int) = withContext(Dispatchers.Default) {
        val produit = produits[idProduit]
        if (produit != null) {
            produit.quantite += quantite
            println("Quantité ajoutée : $quantite à ${produit.nom}")
        } else {
            println("Produit non trouvé.")
        }
    }

    suspend fun retirerQuantite(idProduit: Int, quantite: Int) = withContext(Dispatchers.Default) {
        val produit = produits[idProduit]
        if (produit != null) {
            if (produit.quantite >= quantite) {
                produit.quantite -= quantite
                println("Quantité retirée : $quantite de ${produit.nom}")
            } else {
                println("Stock insuffisant pour ${produit.nom}")
            }
        } else {
            println("Produit non trouvé.")
        }
    }

    fun afficherStock() {
        println("----- État du stock -----")
        produits.values.forEach { it.afficherDetails() }
    }
}

/*
Question 1 :
→ Ajouter des produits au stock avec des quantités initiales.
*/

// ============================================================================
// Partie 2 : Commandes Clients
// ============================================================================

data class Commande(val idCommande: Int, val produits: List<Pair<Int, Int>>) {
    fun afficherCommande() {
        println("Commande n°$idCommande :")
        produits.forEach { (id, qte) -> println("Produit $id - Quantité demandée : $qte") }
    }
}

class GestionnaireCommandes(private val stock: Stock) {
    private val commandes = mutableListOf<Commande>()

    suspend fun traiterCommande(commande: Commande) = coroutineScope {
        println("Traitement de la commande n°${commande.idCommande}...")
        commande.produits.forEach { (idProduit, quantite) ->
            launch { stock.retirerQuantite(idProduit, quantite) }
        }
    }

    suspend fun gererCommandes(commandes: List<Commande>) = coroutineScope {
        commandes.forEach { commande ->
            launch { traiterCommande(commande) }
        }
    }
}


// ============================================================================
// Partie 3 : Opérations Asynchrones sur le Stock
// ============================================================================

class Entrepot(private val stock: Stock, private val gestionnaireCommandes: GestionnaireCommandes) {

    fun ajouterProduitAuStock(produit: Produit) = GlobalScope.launch {
        stock.ajouterProduit(produit)
    }

    fun retirerProduitDuStock(idProduit: Int, quantite: Int) = GlobalScope.launch {
        try {
            stock.retirerQuantite(idProduit, quantite)
        } catch (e: Exception) {
            println("Erreur lors du retrait du stock : ${e.message}")
        }
    }

    fun gererInventaire() = GlobalScope.launch {
        println("Inventaire en cours...")
        delay(1000)
        stock.afficherStock()
    }
}

/*
Question 2 :
→ Retirer ou ajouter des quantités de produits de manière asynchrone.
*/

// ============================================================================
// Partie 4 : Flux d'Événements
// ============================================================================

class FluxStock {
    private val _fluxStock = MutableSharedFlow<String>()
    val fluxStock = _fluxStock.asSharedFlow()

    suspend fun notifierMiseAJour(message: String) {
        _fluxStock.emit(message)
    }
}

 

// ============================================================================
// Exemple d’utilisation
// ============================================================================

suspend fun main() {
    val stock = Stock()
    val gestionnaire = GestionnaireCommandes(stock)
    val entrepot = Entrepot(stock, gestionnaire)
    val flux = FluxStock()

    // Question 1 : Ajout de produits au stock
    entrepot.ajouterProduitAuStock(Produit(1, "Ordinateur", 10))
    entrepot.ajouterProduitAuStock(Produit(2, "Souris", 25))
    delay(500)
    stock.afficherStock()

    // Question 2 : Retrait asynchrone de quantités
    entrepot.retirerProduitDuStock(1, 3)
    delay(500)
    stock.afficherStock()

    // Question 3 : Traitement de commandes clients
    val commande1 = Commande(1, listOf(Pair(1, 2), Pair(2, 5)))
    val commande2 = Commande(2, listOf(Pair(2, 3)))
    gestionnaire.gererCommandes(listOf(commande1, commande2))
    delay(1000)

    // Question 4 : Gestion du flux d'événements avec Flow
    GlobalScope.launch {
        flux.fluxStock.collect { println("Mise à jour du stock : $it") }
    }
    flux.notifierMiseAJour("Le produit 'Souris' a été réapprovisionné.")
    delay(1000)
}
