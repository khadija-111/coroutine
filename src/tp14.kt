import kotlinx.coroutines.*
//1
fun main()=runBlocking {
    print("avec job")

    val job = Job()
    val scope = CoroutineScope(Dispatchers.Default+job)

    scope.launch {
        try {
            delay(500)
            println("apres 500ms")
            throw Exception("erreure")
        }catch(e: Exception){
            println("exeption - ${e.message}")
        }
     }
    scope.launch {
        try {
            delay(500)
            println("apres 500ms")
            throw Exception("erreure")
        }catch(e: Exception){
            println(" annuler")
        }
    }
    delay(1500)
    println("fin")

}