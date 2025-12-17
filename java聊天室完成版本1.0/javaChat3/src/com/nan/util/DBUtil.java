package com.nan.util;

import com.nan.config.DatabaseConfig;

import java.sql.*;

/**
 * 数据库工具类, 提供数据库连接和资源关闭功能
 */
public class DBUtil {

    static {
        try{
            Class.forName(DatabaseConfig.getDriver()); // 加载数据库驱动
        } catch (ClassNotFoundException e) { // 捕获类未找到异常
            System.out.println("数据库驱动加载失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
        }
    }


    /**
     * 获取数据库连接
     * @return 数据库连接对象
     * @throws SQLException 如果获取连接失败
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection( // 获取数据库连接
                DatabaseConfig.getUrl(), // 数据库URL
                DatabaseConfig.getUsername(), // 用户名
                DatabaseConfig.getPassword() // 密码

        );
    }

    /**
     * 关闭数据库连接
     * @param conn 数据库连接对象
     */
    public static void closeConnection(Connection conn){
        if(conn != null){ // 检查连接是否不为空
            try{
                conn.close(); // 关闭连接
            } catch (SQLException e) { // 捕获SQL异常
                System.out.println("关闭数据库连接失败: " + e.getMessage()); // 输出错误信息
                e.printStackTrace(); // 打印异常堆栈
            }

        }
    }


    /**
     * 关闭Statement对象
     * @param stmt Statement对象
     */
    public static void closeStatement(Statement stmt){
        if(stmt != null){ // 检查Statement是否不为空
            try{
                stmt.close(); // 关闭Statement
            } catch (SQLException e) { // 捕获SQL异常
                System.out.println("关闭Statement失败: "  + e.getMessage()); // 输出错误信息
                e.printStackTrace(); // 打印异常堆栈
            }

        }
    }

    /**
     * 关闭PreparedStatement对象
     * @param pstmt PreparedStatement对象
     */
    public static void closePreparedStatement(PreparedStatement pstmt){
        if(pstmt != null){ // 检查PreparedStatement是否不为空
            try{
                pstmt.close(); // 关闭PreparedStatement
            } catch (SQLException e) { // 捕获SQL异常
                System.out.println("关闭PreparedStatement失败: " + e.getMessage()); // 输出错误信息
                e.printStackTrace(); // 打印异常堆栈
            }
        }
    }

    /**
     * 关闭ResultSet对象
     * @param rs ResultSet对象
     */
    public static void closeResultSet(ResultSet rs){
        if(rs != null){ // 检查ResultSet是否不为空
            try{
                rs.close(); // 关闭ResultSet
            } catch (SQLException e) { // 捕获SQL异常
                System.out.println("关闭ResultSet失败: "  + e.getMessage()); // 输出错误信息
                e.printStackTrace(); // 打印异常堆栈
            }
        }
    }

    /**
     * 关闭所有数据资源
     * @param conn 数据库连接
     * @param stmt Statement对象
     * @param rs ResultSet对象
     */
    public static void closeAll(Connection conn, Statement stmt, ResultSet rs){
        closeResultSet(rs); // 关闭ResultSet
        closeStatement(stmt); // 关闭Statement
        closeConnection(conn); // 关闭连接
    }

    /**
     * 关闭所有数据资源(PreparedStatement版本)
     * @param conn 数据库连接
     * @param pstmt PreparedStatement对象
     * @param rs ResultSet对象
     */
    public static void closeAll(Connection conn, PreparedStatement pstmt, ResultSet rs){
        closeResultSet(rs); // 关闭ResultSet
        closePreparedStatement(pstmt); // 关闭PreparedStatement
        closeConnection(conn); // 关闭连接
    }

}
