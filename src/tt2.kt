import kotlinx.coroutines.*
//1
fun launchcoroutine()  {
    val scope = CoroutineScope(Dispatchers.Default)

    scope.launch {
        println("c1: au debut")
        delay(1000)
        println("c1:fin")
    }
    scope.launch {
        println("c2:au debut")
        delay(1500)
        println("c2:fin")
    }
}

suspend fun asyncCa(){
    val scope = CoroutineScope(Dispatchers.Default)
    val defe1 = scope.async {
        delay(1000)
        10
    }
    val defe2 = scope.async {
        delay(1000)
        10
    }
    val result1 = defe1.await()
    val result2 = defe2.await()
    println("somme: ${result1+ result2}")
}
fun main()=runBlocking {
    print("avec job")
    launchcoroutine()
    delay(100)
    println("coroutine avec await et asyn")
    asyncCa()
}