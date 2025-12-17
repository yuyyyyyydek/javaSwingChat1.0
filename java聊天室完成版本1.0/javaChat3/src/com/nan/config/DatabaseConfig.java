package com.nan.config; // 定义配置包

import java.io.IOException; // 导入IO异常类
import java.io.InputStream; // 导入输入流类
import java.util.Properties; // 导入Properties类

/**
 * 数据库配置类,用于读取配置文件中的数据库配置
 */
public class DatabaseConfig {
    private static Properties properties = new Properties(); // 创建Properties对象存储配置

    static {
        loadProperties(); // 静态代码块中加载配置文件
    }

    /**
     * 加载配置文件
     */
    private static void loadProperties(){
        try(InputStream input = DatabaseConfig.class.getClassLoader() // 获取类加载器
                .getResourceAsStream("config.properties")){ // 加载配置文件
            if(input == null){ // 检查配置文件是否存在
                System.out.println("无法找到配置文件 config.properties"); // 输出错误信息
                return; // 直接返回
            }
            properties.load(input); // 加载配置文件到Properties对象

        } catch(IOException e){ // 捕获IO异常
            e.printStackTrace(); // 打印异常信息
        }
    }


    /**
     * 获取数据库驱动类名
     * @return 驱动类名
     */
    public static String getDriver(){
        // 返回驱动类名,带默认值
        return properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
    }

    /**
     * 获取数据库连接URL
     * @return 连接URL
     */
    public static String getUrl(){
        // 返回连接URL, 带默认值
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/java_chat_db");
    }


    /**
     * 获取数据库用户名
     * @return 用户名
     */
    public static String getUsername(){
        // 返回用户名, 带默认值
        return properties.getProperty("db.username", "root");
    }


    /**
     * 获取数据库密码
     * @return 密码
     */
    public static String getPassword(){
        // 返回密码, 带默认值
        return properties.getProperty("db.password", "123456");
    }

}
