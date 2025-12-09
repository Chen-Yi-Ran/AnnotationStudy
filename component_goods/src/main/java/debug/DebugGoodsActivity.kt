package debug

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.baselibrary.RecordPathManager
import com.example.component_goods.R
import com.example.irouter_annotation.IRouter
import com.example.irouter_api.IRouterGroup
import com.example.irouter_api.IRouterPath
import com.example.irouter_api.IRouterUtils

@IRouter("debugGoods/list")
class DebugGoodsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_debug_goods)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<TextView>(R.id.tv).setOnClickListener {
            //方式一:类加载，反射
/*            val clazz = Class.forName("com.example.component_order.OrderActivity")
            startActivity(Intent(this, clazz))*/
            //方式二:全局Map的方式
/*            val clazz = RecordPathManager.startActivity("order","order/list")
            startActivity(Intent(this, clazz))*/
            //方式三:封装全局map
            //找到组map
/*            val groupClazz = Class.forName("com.example.component_order.router.OrderRouterGroup")
            val groupInstance = groupClazz.getDeclaredConstructor().newInstance() as IRouterGroup
            //通过组找到路径的map
            val pathInstance = groupInstance.getGroupMap()["component_order"]!!.getDeclaredConstructor().newInstance() as IRouterPath
            //通过路径map找到组对应的path
            val routeBean = pathInstance.getPath()["component_order/list"]
            //找到对应的class进行跳转
            val clazz = routeBean!!.clazz
            startActivity(Intent(this,clazz))*/
            //方式四：经过注解处理器封装
            //找到组map
/*            val groupClazz = Class.forName("com.example.irouter_processor.generate.RouteGroup_component_order")
            val groupInstance = groupClazz.newInstance() as IRouterGroup
            //通过组找到路径的map
            val pathInstance = (groupInstance.getGroupMap()["component_order"]?: error("")).newInstance()as IRouterPath
            //通过路径的map找到组对应的routeBean
            val routeBean = pathInstance.getPath()["order/list"]
            //找到对应的class进行跳转
            val clazz = routeBean!!.clazz
            startActivity(Intent(this,clazz))*/
            //方式五，在方式四的基础上再封装
            // 跳转到订单列表
            IRouterUtils.build("order/list").navigation(this)

        }
    }
}