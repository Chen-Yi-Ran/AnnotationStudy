package com.example.annotationtest.source

import android.app.Application
import com.example.baselibrary.RecordPathManager
import com.example.component_goods.GoodsActivity
import com.example.component_order.OrderActivity
import com.example.irouter_api.RouteTable

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:
 */
class App : Application(){

    override fun onCreate() {
        super.onCreate()
       /* RecordPathManager.addRoutePath("order","order/list",OrderActivity::class.java)
        RecordPathManager.addRoutePath("goods","goods/list",GoodsActivity::class.java)*/
        RouteTable.init(applicationContext)
    }

}