package com.example.irouter_processor

import com.example.irouter_annotation.IRouter
import com.example.irouter_annotation.RouteBean
import com.example.irouter_processor.utils.javaToKotlinType
import com.google.auto.service.AutoService

import com.squareup.kotlinpoet.*
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import java.io.IOException
import javax.annotation.processing.*
import javax.lang.model.SourceVersion
import javax.lang.model.element.Element
import javax.lang.model.element.TypeElement
import javax.lang.model.util.Elements
import javax.lang.model.util.Types
import javax.tools.Diagnostic
import javax.tools.StandardLocation

/**
 * Create by ChenYiRan on 2025/12/6.
 * Description:
 */
@AutoService(Processor::class) //自动生成 SPI（Service Provider Interface）注册文件
@SupportedSourceVersion(SourceVersion.RELEASE_8) //声明 该处理器支持的最高 Java 源码版本。
@SupportedOptions(ProcessorConfig.OPTIONS) //声明 该处理器支持哪些编译期参数（options）。
@SupportedAnnotationTypes(ProcessorConfig.ROUTER_NAME) //声明该处理器处理哪些注解
class IRouterProcessor: AbstractProcessor() {

    //打印日志工具类
    private lateinit var mMessage:Messager

    //文件操作类，我们将通过此类生成kotlin文件
    private lateinit var mFiler:Filer

    //类型工具类，处理Element的类型
    private lateinit var mTypeTools:Types

    private lateinit var mElementUtils:Elements

    //gradle传进来的模块名
    private var mModuleName:String? = null

    private val mPathMap = mutableMapOf<String, MutableList<RouteBean>>()

    //生成类的包名
    private val  mGeneratePackage = "com.example.irouter_processor.generate"





    override fun init(processingEnv: ProcessingEnvironment?) {
        super.init(processingEnv)
        if(processingEnv == null) return
        mMessage = processingEnv.messager
        mFiler = processingEnv.filer
        mElementUtils = processingEnv.elementUtils
        mTypeTools = processingEnv.typeUtils
        mModuleName = processingEnv.options[ProcessorConfig.OPTIONS]
        mMessage.printMessage(Diagnostic.Kind.NOTE,"processor complete....${mModuleName}")
    }


    override fun process(annotations: MutableSet<out TypeElement>?, roundEnv: RoundEnvironment?): Boolean {
        mMessage.printMessage(Diagnostic.Kind.NOTE,"start to process moduleName ${mModuleName}")
        //生成模块名文件
        //收集模块名
        if(roundEnv?.processingOver()==true){
            mMessage.printMessage(Diagnostic.Kind.NOTE,"print roundEnv is processingOver")
            generateModuleFile()
        }

        if(annotations.isNullOrEmpty()||roundEnv == null){
            mMessage.printMessage(Diagnostic.Kind.NOTE,"no place use annotation")
            return false
        }
        //获取所有的被注解的节点
        val elements = roundEnv.getElementsAnnotatedWith(IRouter::class.java)

        if(elements.isEmpty()){
            mMessage.printMessage(Diagnostic.Kind.NOTE,"only support activity or fragment")
            return false
        }


        //获取activity的类型，转换成TypeMirror，用于判断
        val activityType = mElementUtils.getTypeElement(ProcessorConfig.ACTIVITY_PACKAGE).asType()
        //获取fragment的类型，转换成TypeMirror，用于判断
        val fragmentType = mElementUtils.getTypeElement(ProcessorConfig.FRAGMENT_PACKAGE).asType()

        elements.forEach{it->
            val className = it.simpleName.toString()
            mMessage.printMessage(Diagnostic.Kind.NOTE,"class name is：${className}")
            //获取注解的path变量
            val iRouter = it.getAnnotation(IRouter::class.java)
            val path = iRouter.path
            //严谨性，进行判空
            if(path.isEmpty()){
                mMessage.printMessage(Diagnostic.Kind.NOTE,"${className} path can't empty")
            }

            //严谨性，进行判空
            if (mModuleName.isNullOrEmpty()) {
                mMessage.printMessage(
                    Diagnostic.Kind.NOTE,
                    """
                        |please gradle config
                        |kapt {
                        |    arguments {
                        |        arg("moduleName", project.getName())
                        |     }
                        |}
                    """.trimMargin()
                )
            }
            //生成RouteBean
            val routeBean = RouteBean().apply {
                this.group = mModuleName
                this.path = iRouter.path
                this.element = it
            }
            when {
                mTypeTools.isSubtype(it.asType(), activityType) -> {
                    // 如果被注解的类型是Activity
                    routeBean.typeEnum = RouteBean.TypeEnum.ACTIVITY
                }
                mTypeTools.isSubtype(it.asType(), fragmentType) -> {
                    // 如果被注解的类型是Fragment
                    routeBean.typeEnum = RouteBean.TypeEnum.FRAGMENT
                }
                else -> {
                    // 否则报错
                    mMessage.printMessage(
                        Diagnostic.Kind.ERROR,
                        "@IRouter only use activity or fragment"
                    )
                }
            }

            //在mPathMap集合中塞数据
            val routeBeanList = mPathMap[routeBean.group]
            if(routeBeanList.isNullOrEmpty()){
                val list = mutableListOf<RouteBean>()
                list.add(routeBean)
                mPathMap[routeBean.group!!] = list
            }else{
                routeBeanList.add(routeBean)
            }
        }
        //打印map
        mPathMap.forEach {
            mMessage.printMessage(Diagnostic.Kind.NOTE,"map ${it.key}----> ${it.value}")
        }

        //生成path文件
        generatePathFile()
        //生成group文件
        generateGroupFile()



        return true
    }


    //动态生成这类文件，首先创建方法，再创建类，再把方法加入到类中
    private fun generatePathFile(){
        //        class OrderRouterPath : IRouterPath {
//
//            override fun getPath(): Map<String, RouteBean> {
//                val map = mutableMapOf<String, RouteBean>()
//                // 订单详情
//                map["component_order/detail"] = RouteBean().apply {
//                    group = "component_order"
//                    path = "component_order/detail"
//                    clazz = OrderDetailActivity::class.java
//                    typeEnum = RouteBean.TypeEnum.ACTIVITY
//                }
//
//                return map
//            }
//        }

        // --------------------------- 方法创建开始 --------------------------- //

        //获取某个模块的List<RouteBean>
        val routeList = mPathMap[mModuleName]
        if(routeList.isNullOrEmpty()){
            mMessage.printMessage(Diagnostic.Kind.NOTE,"${mModuleName}中没有地方使用注解")
            return
        }
        //方法返回类型，泛型为String，RouteBean
        val returnType = Map::class.java.asClassName().parameterizedBy(
            String::class.java.asTypeName().javaToKotlinType(),
            RouteBean::class.asTypeName().javaToKotlinType()
        ).javaToKotlinType()

        //创建方法，方法名为getPath
        val funcSpecBuilder = FunSpec.builder(ProcessorConfig.PATH_METHOD_NAME)
        //override关键字
            .addModifiers(KModifier.OVERRIDE)
        //返回map
            .returns(returnType)
            .addStatement(
                "val %N = mutableMapOf<%T, %T>()",
                ProcessorConfig.PATH_VAR_MAP,
                String::class.java.asTypeName().javaToKotlinType(),
                RouteBean::class.java
            )

        //添加语句
        routeList.forEach{
            funcSpecBuilder.addStatement(
                """
                    |%N[%S] = %T().apply { 
                    |   group = %S
                    |   path = %S
                    |   clazz = %T::class.java
                    |   typeEnum = %T.%L
                    |}
                    |
                """.trimMargin(),

                ProcessorConfig.PATH_VAR_MAP,
                it.path ?: "",
                RouteBean::class.java,
                it.group ?: "",
                it.path ?: "",
                it.element!!.asType().asTypeName(),
                RouteBean.TypeEnum::class.java,
                it.typeEnum!!
            )
        }
        funcSpecBuilder.addStatement("return %N", ProcessorConfig.PATH_VAR_MAP)
        // --------------------------- 方法创建完成 --------------------------- //

        // --------------------------- 类创建开始 --------------------------- //
        val superInter = ClassName("com.example.irouter_api","IRouterPath")
        val fileName = "RouterPath_${mModuleName}"
        val typeSpec = TypeSpec.classBuilder(fileName)
            // 类中添加方法
            .addFunction(funcSpecBuilder.build())
            // 实现IRouterPath
            .addSuperinterface(superInter)
            .build()
        // 创建文件
        FileSpec.builder(mGeneratePackage, fileName)
            .addType(typeSpec)
            .build()
            .writeTo(mFiler)

        // --------------------------- 类创建结束 --------------------------- //
    }

    private fun generateGroupFile(){
//        class OrderRouterGroup : IRouterGroup {
//
//            override fun getGroupMap(): MutableMap<String, Class<out IRouterPath>> {
//                val map = mutableMapOf<String, Class<out IRouterPath>>()
//                map["component_order"] = OrderRouterPath::class.java
//                return map
//
//            }
//
//        }

        //方法返回类型，泛型为String，RouteBean
        val routePathInter = ClassName("com.example.irouter_api","IRouterPath")
        val returnType = MutableMap::class.java.asClassName().parameterizedBy(
            String::class.java.asTypeName().javaToKotlinType(),
            Class::class.java.asClassName().parameterizedBy(
                WildcardTypeName.producerOf(routePathInter)
            )
        ).javaToKotlinType()

        // path对应的类名
        val putClazz = ClassName(mGeneratePackage, "RouterPath_${mModuleName}")

        val funSpec = FunSpec.builder(ProcessorConfig.GROUP_METHOD_NAME)
            .returns(returnType)
            .addModifiers(KModifier.OVERRIDE)
            .addStatement(
                "val %N = mutableMapOf<%T, %T>()",
                ProcessorConfig.GROUP_VAR_MAP,
                String::class.java.asTypeName().javaToKotlinType(),
                Class::class.java.asClassName().parameterizedBy(
                    WildcardTypeName.producerOf(routePathInter)
                )
            )
            .addStatement(
                "%N[%S] = %T::class.java",
                ProcessorConfig.GROUP_VAR_MAP,
                mModuleName ?: "",
                putClazz
            )
            .addStatement("return %N", ProcessorConfig.GROUP_VAR_MAP)
            .build()

        val superInter = ClassName("com.example.irouter_api", "IRouterGroup")
        val fileName = "RouteGroup_${mModuleName}"

        val typeSpec = TypeSpec.classBuilder(fileName)
            .addSuperinterface(superInter)
            .addFunction(funSpec)
            .build()

        FileSpec.builder(mGeneratePackage, fileName)
            .addType(typeSpec)
            .build()
            .writeTo(mFiler)
    }

    // 在 IRouterProcessor.kt 中
    private fun generateModuleFile() {
        if (mModuleName.isNullOrEmpty()) return

        try {
            // 文件名包含模块名，避免冲突！
            val fileName = "assets/arouter/modules_${mModuleName!!.lowercase()}.json"
            val resource = mFiler.createResource(
                StandardLocation.CLASS_OUTPUT,
                "",
                fileName
            )

            resource.openWriter().use { w ->
                w.write("[\"$mModuleName\"]")
            }
            mMessage.printMessage(Diagnostic.Kind.NOTE, "Generated $fileName")
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }


}