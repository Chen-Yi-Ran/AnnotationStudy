package com.example.irouter_api

import com.example.irouter_annotation.RouteBean

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:存放某个模块的所有路径
 */
interface IRouterPath {

    /**
     * Map:
     * key--->group
     * value---->path,class，等信息
     */
    fun getPath(): Map<String, RouteBean>
}