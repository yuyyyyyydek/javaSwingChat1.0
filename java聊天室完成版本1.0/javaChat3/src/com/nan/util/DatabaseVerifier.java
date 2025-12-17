package com.nan.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据库表结构验证工具
 */
public class DatabaseVerifier {
    
    /**
     * 检查private_messages表的结构
     */
    public static void checkPrivateMessagesTable() {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            DatabaseMetaData metaData = conn.getMetaData();
            
            System.out.println("=== 检查 private_messages 表结构 ===");
            ResultSet columns = metaData.getColumns(null, null, "private_messages", null);
            
            System.out.println("列名\t\t数据类型\t\t是否可空\t\t默认值");
            System.out.println("------------------------------------------------------------");
            
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String dataType = columns.getString("TYPE_NAME");
                String isNullable = columns.getString("IS_NULLABLE");
                String defaultValue = columns.getString("COLUMN_DEF");
                
                System.out.printf("%-15s\t%-15s\t%-10s\t%s%n", 
                    columnName, dataType, isNullable, defaultValue);
            }
            
            System.out.println("=== 表结构检查完成 ===");
            
        } catch (SQLException e) {
            System.err.println("检查表结构失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 创建private_messages表（如果不存在）
     */
    public static void createPrivateMessagesTableIfNotExists() {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            String createTableSQL = "CREATE TABLE IF NOT EXISTS private_messages (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "sender VARCHAR(50) NOT NULL, " +
                    "receiver VARCHAR(50) NOT NULL, " +
                    "message TEXT NOT NULL, " +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "deleted_by_sender BOOLEAN DEFAULT FALSE, " +
                    "deleted_by_receiver BOOLEAN DEFAULT FALSE" +
                    ")";
            
            conn.createStatement().execute(createTableSQL);
            System.out.println("private_messages 表创建成功或已存在");
            
        } catch (SQLException e) {
            System.err.println("创建表失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    /**
     * 创建group_messages表（如果不存在）
     */
    public static void createGroupMessagesTableIfNotExists() {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            String createTableSQL = "CREATE TABLE IF NOT EXISTS group_messages (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "sender VARCHAR(50) NOT NULL, " +
                    "message TEXT NOT NULL, " +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "deleted_by TEXT" +
                    ")";
            
            conn.createStatement().execute(createTableSQL);
            System.out.println("group_messages 表创建成功或已存在");
            
        } catch (SQLException e) {
            System.err.println("创建表失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    
    public static void main(String[] args) {
        System.out.println("开始检查数据库表结构...");
        
        // 先创建表（如果不存在）
        createPrivateMessagesTableIfNotExists();
        createGroupMessagesTableIfNotExists();
        
        // 然后检查表结构
        checkPrivateMessagesTable();
    }

    /**
     * 确保 users 表存在且用户名大小写敏感，并为用户名创建唯一索引
     */
    public static void ensureUsersTableCaseSensitive() { // 定义方法：确保users表大小写敏感
        Connection conn = null; // 定义连接对象
        java.sql.Statement stmt = null; // 定义简单语句对象
        java.sql.PreparedStatement ps = null; // 定义预处理语句对象
        ResultSet rs = null; // 定义结果集对象
        try { // 尝试执行
            conn = DBUtil.getConnection(); // 获取数据库连接
            stmt = conn.createStatement(); // 创建语句对象

            // 1) 如不存在则创建 users 表（用户名采用大小写敏感校对规则 utf8mb4_bin）
            String createUsers = "CREATE TABLE IF NOT EXISTS users (" + // 开始建表SQL
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " + // 自增主键
                    "username VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL, " + // 用户名大小写敏感
                    "password VARCHAR(255) NOT NULL" + // 密码
                    ")"; // 结束建表
            stmt.execute(createUsers); // 执行建表

            // 2) 如已存在表，则确保 username 列为大小写敏感（将列改为 utf8mb4_bin）
            String alterUsernameCollation = "ALTER TABLE users MODIFY username VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL"; // 修改列校对
            try { // 尝试修改列
                stmt.execute(alterUsernameCollation); // 执行修改
            } catch (SQLException ignore) { // 捕获异常（如列已是目标校对则会报错或无效）
            }

            // 3) 确保为 username 建立唯一索引（名称使用 ux_users_username），若不存在则创建
            String checkIndexSql = "SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() " + // 查询当前库
                    "AND table_name = 'users' AND index_name = 'ux_users_username'"; // 指定索引名
            ps = conn.prepareStatement(checkIndexSql); // 预处理查询索引
            rs = ps.executeQuery(); // 执行查询
            boolean hasIndex = false; // 标记是否已有索引
            if (rs.next()) { // 读取结果
                hasIndex = rs.getInt(1) > 0; // 大于0表示存在
            }
            if (!hasIndex) { // 如果不存在该索引
                String createIndexSql = "CREATE UNIQUE INDEX ux_users_username ON users (username)"; // 创建唯一索引SQL
                stmt.execute(createIndexSql); // 执行创建索引
            }
        } catch (SQLException e) { // 捕获SQL异常
            System.err.println("确保users表大小写敏感失败: " + e.getMessage()); // 打印错误信息
            e.printStackTrace(); // 打印堆栈
        } finally { // 最终清理资源
            DBUtil.closeResultSet(rs); // 关闭结果集
            DBUtil.closePreparedStatement(ps); // 关闭预处理语句
            try { if (stmt != null) stmt.close(); } catch (SQLException ignore) {} // 关闭普通语句
            DBUtil.closeConnection(conn); // 关闭连接
        }
    }
}



