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
        val finalGroup:String = mPath.split("/")[0]
        //找到组map
        val groupClazz = Class.forName("com.example.irouter_processor.generate.RouteGroup_component_${finalGroup}")
        val groupInstance = groupClazz.newInstance() as IRouterGroup
        //通过组找到路径的map
        val pathInstance = (groupInstance.getGroupMap()["component_${finalGroup}"]?: error("")).newInstance() as IRouterPath
        //通过路径的map找到组对应的routeBean
        val routeBean = pathInstance.getPath()[mPath]
        //找到对应的class进行跳转
        val clazz = routeBean!!.clazz
        context.startActivity(Intent(context,clazz))
    }


}