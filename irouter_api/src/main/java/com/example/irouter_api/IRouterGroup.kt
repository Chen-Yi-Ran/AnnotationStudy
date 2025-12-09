package com.example.irouter_api

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:存放某个group的所有path，因为class要实现IRouterPath接口，所以使用out限定符
 */
interface IRouterGroup {



    fun getGroupMap():Map<String, Class<out IRouterPath>>
}