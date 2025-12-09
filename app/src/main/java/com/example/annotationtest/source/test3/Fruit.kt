package com.example.annotationtest.source.test3

import androidx.annotation.IntDef
import java.lang.annotation.ElementType
import java.lang.annotation.RetentionPolicy

/**
 * Create by ChenYiRan on 2025/11/26.
 * Description:
 */
@Retention(AnnotationRetention.SOURCE) //源码级别注解
@Target(AnnotationTarget.VALUE_PARAMETER) //函数或构造函数的参数
@IntDef(FruitType.APPLE,FruitType.BANANA) //限定为APPLE，BANANA
annotation class Fruit

object FruitType{
    const val APPLE = 1
    const val BANANA = 2
}

fun test(@Fruit fruit:Int){
    println("fruit:$fruit")
}

fun main(){
    test(FruitType.APPLE)
    test(FruitType.BANANA)
    test(1) //提示报错
}