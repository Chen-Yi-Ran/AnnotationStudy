package com.example.irouter_annotation

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:编译时注解，将作用在Activity或Fragment
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class IRouter(val path:String)
