import kotlinx.coroutines.*
//1
suspend fun verifierDisponibilite() {
    println("Vérification des ingrédients...")
    delay(2000)
    println("Ingrédients disponibles ")
}
//2
suspend fun preparerCommande() {
    println("Préparation de la commande...")
    delay(5000)
    println("Commande prête ")
}
//3
suspend fun livrerRepas() = withContext(Dispatchers.IO) {
    println("Livraison du repas en cours...")
    delay(3000)
    println("Repas livré ")
}
//4
fun main() = runBlocking {
    println("Début du traitement de la commande ")

    verifierDisponibilite()
    preparerCommande()
    livrerRepas()

    println("Commande terminée avec succès ")
}

