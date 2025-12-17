package com.nan.dao.Impl;

import com.nan.dao.UserDAO;
import com.nan.entity.User;
import com.nan.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户DAO实现类, 实现UserDAO接口中的方法
 */
public class UserDAOImpl implements UserDAO {
    /**
     * 用户注册方法实现
     * @param user 用户对象, 包含用户名和密码
     * @return 注册成功返回true, 失败返回false
     */
    @Override // 重写接口方法
    public boolean register(User user) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null

        try{ // try块开始,捕获可能发生的异常
            conn = DBUtil.getConnection(); // 获取数据库连接
            // 定义SQL插入语句, 向users表插入用户名和密码
            String sql = "INSERT INTO users (username, password) VALUES (?, ?)"; // 保持插入语句不变，大小写按传入值保存
            pstmt = conn.prepareStatement(sql); // 创建预编译语句对象
            pstmt.setString(1, user.getUsername()); // 设置第一个参数为用户名
            pstmt.setString(2, user.getPassword()); // 设置第二个参数为密码

            int result = pstmt.executeUpdate(); // 执行更新操作,返回受影响的行数
            return result > 0; // 如果受影响的行数大于0,表示插入成功, 返回true
        } catch (SQLException e){ // 捕获SQL异常
            System.out.println("用户注册失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回false表示注册失败
        } finally{ // finally块开始,确保资源被释放
            DBUtil.closeAll(conn, pstmt, null); // 关闭数据库连接和语句
        }
    } // register end

    /**
     * 用户登录验证方法实现
     * @param username 用户名
     * @param password 密码
     * @return 验证成功返回true, 失败返回false
     */
    @Override // 重写接口方法
    public boolean login(String username, String password) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        ResultSet rs = null; // 声明结果集变量, 初始化为null

        try{
            conn = DBUtil.getConnection(); // 获取数据库连接
            // 定义SQL查询语句, 根据用户名和密码查询用户
            String sql = "SELECT * FROM users WHERE BINARY username = ? AND password = ?"; // 使用BINARY确保用户名大小写敏感匹配
            pstmt = conn.prepareStatement(sql); // 创建预编译语句对象
            pstmt.setString(1, username); // 设置第一个参数为用户名
            pstmt.setString(2, password); // 设置第二个参数为密码

            rs = pstmt.executeQuery(); // 执行查询操作,返回结果集
            return rs.next(); // 如果结果集有下一行, 表示用户存在且密码正确, 返回true

        } catch (SQLException e){ // 捕获SQL异常
            System.out.println("用户登录验证失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回false表示登录失败
        } finally{
            DBUtil.closeAll(conn, pstmt, rs); // 关闭所有数据库资源
        }
    } // login end

    /**
     * 检查用户名是否存在方法实现
     * @param username 要检查的用户名
     * @return 存在返回true, 不存在返回false
     */
    @Override // 重写接口方法
    public boolean userExist(String username) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        ResultSet rs = null; // 声明结果集变量,初始化为null

        try{
            conn = DBUtil.getConnection(); // 获取数据库连接
            // 定义SQL查询语句, 根据用户名查询用户
            String sql = "SELECT * FROM users WHERE BINARY username = ?"; // 使用BINARY确保存在性检查区分大小写
            pstmt = conn.prepareStatement(sql); // 创建预编译语句对象
            pstmt.setString(1, username); // 设置第一个参数为用户名

            rs = pstmt.executeQuery(); // 执行查询操作, 返回结果集
            return rs.next(); // 如果结果集有下一行, 表示用户名已存在,返回true
        } catch (SQLException e){ // 捕获SQL异常
            System.out.println("检查用户名是否存在失败: "  + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回false表示检查失败
        } finally {
            DBUtil.closeAll(conn, pstmt, rs); // 关闭所有数据资源
        }
    }// userExists end
}
