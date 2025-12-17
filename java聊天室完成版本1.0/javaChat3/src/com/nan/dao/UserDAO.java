package com.nan.dao;

import com.nan.entity.User;

/**
 * 用户数据访问对象接口, 定义用户相关的数据库操作
 */
public interface UserDAO {

    /**
     * 用户注册方法
     * @param user 用户对象, 包含用户名和密码
     * @return 注册成功返回true, 失败返回false
     */
    boolean register(User user); // 注册方法声明

    /**
     * 用户登录验证方法
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回true， 失败返回false
     */
    boolean login(String username, String password); // 登录方法声明


    /**
     * 检查用户名是否存在
     * @param username 要检查的用户名
     * @return 存在返回true,不存在返回false
     */
    boolean userExist(String username); // 检查用户是否存在方法声明

}
