package com.example.component_order.router

import com.example.component_order.OrderActivity
import com.example.irouter_annotation.RouteBean
import com.example.irouter_api.IRouterPath

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:
 */
class OrderRoutePath :IRouterPath{
    override fun getPath(): Map<String, RouteBean> {
        val map = mutableMapOf<String,RouteBean>()

        //订单列表
        map["component_order/list"] = RouteBean().apply {
            group = "component_order"
            path = "component_order/list"
            clazz = OrderActivity::class.java
            typeEnum = RouteBean.TypeEnum.ACTIVITY
        }

        //订单详情
/*        map["component_order/detail"] = RouteBean().apply {
            group = "component_order"
            path = "component_order/detail"
            clazz = OrderDetailActivity::class.java
            typeEnum = RouteBean.TypeEnum.ACTIVITY
        }*/
        return map

    }
}