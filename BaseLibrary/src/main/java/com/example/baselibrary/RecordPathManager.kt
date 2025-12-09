package com.example.baselibrary

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:
 */
class RecordPathManager {

    companion object{

        /**
         * 组名：order,order=[{order_path:OrderDetailActivity.class},{order_list:OrderListActivity}]
         */
        private val mMap = mutableMapOf<String,MutableList<RouteBeanTest>>()

        /**
         * 添加一个activity
         */
        fun addRoutePath(group:String,path:String,clazz:Class<*>){
            //先通过group找到对应的list
            var list = mMap[group]
            //如果list为空，那么就创建一个，把它放到map里面
            if(list == null){
                list = mutableListOf()
                mMap[group] = list
            }
            //往list中添加数据
            list.add(RouteBeanTest(path,clazz))
        }


        /**
         * 跳转activity
         */
        fun startActivity(group: String,path:String):Class<*>?{
            val list = mMap[group]
            if(list.isNullOrEmpty()){
                return null
            }
            //遍历查找list里面的对应的path，返回其class
            for(routhBean in list){
                if(routhBean.path == path){
                    return routhBean.clazz
                }
            }
            return null
        }


    }


}