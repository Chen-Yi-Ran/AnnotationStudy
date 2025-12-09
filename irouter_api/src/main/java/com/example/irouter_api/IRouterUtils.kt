package com.example.irouter_api

import android.content.Context
import android.content.Intent

/**
 * Create by ChenYiRan on 2025/12/7.
 * Description:
 */
class IRouterUtils {

    private var mPath = ""

    companion object{
        val instance by lazy { IRouterUtils() }

        fun build(path:String):IRouterUtils{
            val utils = instance
            utils.mPath = path
            return utils
        }
    }


    fun navigation(context: Context){
        // 直接从全局路由表查，不再反射！
        val routeBean = RouteTable.getRouteBean(mPath)
            ?: throw IllegalStateException("No route found for path: $mPath")

        val intent = Intent(context, routeBean.clazz)
        context.startActivity(intent)
    }


}