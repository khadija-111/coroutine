import kotlinx.coroutines.*
import kotlin.random.Random
// Partie 1 : Prise de Commandes
// Question 1
data class Commande(
    val id: Int,
    val plats: List<String>,
    val total: Double
) {
    fun afficherDetails() {
        println("Commande ID: $id")
        println("Plats: ${plats.joinToString(", ")}")
        println("Total: $total €")
    }
}
class Serveur(val nom: String) {
    fun prendreCommande(plats: List<String>, prix: List<Double>): Commande {
        val total = prix.sum()
        val commande = Commande(Random.nextInt(1000), plats, total)
        println("$nom a pris la commande ${commande.id}")
        return commande
    }
    fun afficherCommande(commandes: List<Commande>) {
        println("Commandes prises par $nom :")
        commandes.forEach { it.afficherDetails() }
    }
}

// Partie 2 : Préparation des Plats
// Question 2
class Cuisinier(val nom: String) {
    suspend fun preparerPlat(plat: String): String {
        delay(1000L)
        println("$nom a préparé le plat: $plat")
        return plat
    }
    suspend fun preparerCommande(commande: Commande): List<String> = coroutineScope {
        val platsPreparés = commande.plats.map { plat ->
            async { preparerPlat(plat) }
        }
        platsPreparés.awaitAll()
    }
}
class Cuisine(val cuisiniers: List<Cuisinier>) {
    suspend fun gererPreparationCommande(commande: Commande): List<String> = coroutineScope {
        println("Préparation de la commande ${commande.id} en cours...")
        val deferred = cuisiniers.map { cuisinier ->
            async { cuisinier.preparerCommande(commande) }
        }
        deferred.awaitAll().flatten()
    }
}

// Partie 3 : Paiements
// Question 4
class Caisse {
    suspend fun traiterPaiement(commande: Commande): Boolean {
        delay(500L) // simule le traitement
        if (Random.nextBoolean()) {
            println("Paiement de la commande ${commande.id} réussi")
            return true
        } else {
            throw Exception("Paiement échoué pour la commande ${commande.id}")
        }
    }
    fun annulerPaiement(commande: Commande) {
        println("Paiement annulé pour la commande ${commande.id}")
    }
}
// Partie 4 : Gestion des Commandes avec Coroutines
// Question 5
class Restaurant(
    val serveurs: List<Serveur>,
    val cuisine: Cuisine,
    val caisse: Caisse
) {
    val commandes = mutableListOf<Commande>()
    suspend fun prendreCommandeEtTraiter(serveur: Serveur, plats: List<String>, prix: List<Double>) {
        val commande = serveur.prendreCommande(plats, prix)
        commandes.add(commande)
        try {
            val platsPreparés = cuisine.gererPreparationCommande(commande)
            println("Commande ${commande.id} prête : ${platsPreparés.joinToString(", ")}")
            caisse.traiterPaiement(commande)
        } catch (e: Exception) {
            println(e.message)
            caisse.annulerPaiement(commande)
        }
    }
    fun afficherCommandesEnCours() {
        println("Commandes en cours :")
        commandes.forEach { it.afficherDetails() }
    }
}

// Exemple d'utilisation
fun main() = runBlocking {
    val serveur = Serveur("Ali")
    val cuisinier1 = Cuisinier("Chef Ahmed")
    val cuisinier2 = Cuisinier("Chef Sara")
    val cuisine = Cuisine(listOf(cuisinier1, cuisinier2))
    val caisse = Caisse()
    val restaurant = Restaurant(listOf(serveur), cuisine, caisse)
    // Question 1 à 5
    restaurant.prendreCommandeEtTraiter(serveur, listOf("Pizza", "Salade"), listOf(12.0, 5.0))
    restaurant.afficherCommandesEnCours()
}
