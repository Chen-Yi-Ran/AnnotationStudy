package com.example.irouter_api

import android.content.Context
import android.util.Log
import com.example.irouter_annotation.RouteBean
import com.example.irouter_api.IRouterGroup
import com.example.irouter_api.IRouterPath

/**
 * Create by ChenYiRan on 2025/12/9.
 * Description:
 */
object RouteTable {

    //全局路由表:path -> RouteBean
    private val routeMap = mutableMapOf<String,RouteBean>()

    //是否已初始化
    private var isInitialized = false

    /**
     * 在Application.onCreate中调用一次
     */
    fun init(context: Context){
        if(isInitialized) return

        //读取assets/arouter/modules_.json获取所有模块名
        val moduleNames = loadModuleNames(context)

        for (moduleName in moduleNames){
            //加载 RouteGroup_component_xxx
            Log.d("cyr","打印moduleName-----${moduleName}")
            val groupClass = Class.forName("com.example.irouter_processor.generate.RouteGroup_$moduleName")
            val groupInstance = groupClass.getDeclaredConstructor().newInstance() as IRouterGroup
            // 获取 Path 类（注意：你的 getGroupMap() key 应该是 moduleName）
            val pathClass = groupInstance.getGroupMap()[moduleName]
                ?: continue
            val pathInstance = pathClass.getDeclaredConstructor().newInstance() as IRouterPath
            routeMap.putAll(pathInstance.getPath()) // 合并到全局路由表
        }
        isInitialized = true
    }



    /**
     * 根据 path 查找目标 RouteBean（供跳转使用）
     */
    fun getRouteBean(path: String): RouteBean? {
        return routeMap[path]
    }


    private fun loadModuleNames(context: Context): List<String> {
        return try {
            val assetManager = context.assets
            // 列出 assets/arouter/ 下所有文件
            val files = assetManager.list("arouter") ?: emptyArray()

            val allModules = mutableListOf<String>()

            for (fileName in files) {
                // 只处理 modules_ 开头、.json 结尾的文件
                if (fileName.startsWith("modules_") && fileName.endsWith(".json")) {
                    val inputStream = assetManager.open("arouter/$fileName")
                    val content = inputStream.bufferedReader().use { it.readText() }
                    inputStream.close()

                    // 解析 JSON 数组格式：["moduleName"]
                    val trimmed = content.trim()
                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        val inner = trimmed.substring(1, trimmed.length - 1).trim()
                        if (inner.isNotEmpty()) {
                            // 去掉引号，支持单个或多个（这里按 ARouter 风格只存一个）
                            val moduleName = inner.removeSurrounding("\"")
                            if (moduleName.isNotBlank()) {
                                allModules.add(moduleName)
                            }
                        }
                    }
                }
            }

            allModules.distinct() // 去重（防重复注册）
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

}