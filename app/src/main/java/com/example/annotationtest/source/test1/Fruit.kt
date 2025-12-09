package com.example.annotationtest.source.test1

/**
 * Create by ChenYiRan on 2025/11/26.
 * Description:
 */
enum class Fruit {
    Apple,Banana
}

fun test(fruit: Fruit){
    println("fruit:${fruit.ordinal}")
}

fun main(){
    test(Fruit.Apple)
    test(Fruit.Banana)
}