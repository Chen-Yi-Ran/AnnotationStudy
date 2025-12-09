package com.example.component_order.router

import com.example.irouter_api.IRouterGroup
import com.example.irouter_api.IRouterPath

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:
 */
class OrderRouterGroup:IRouterGroup {
    override fun getGroupMap() : MutableMap<String, Class<out IRouterPath>> {
        val map = mutableMapOf<String,Class<out IRouterPath>>()
        map["component_order"] = OrderRoutePath::class.java
        return map
    }
}