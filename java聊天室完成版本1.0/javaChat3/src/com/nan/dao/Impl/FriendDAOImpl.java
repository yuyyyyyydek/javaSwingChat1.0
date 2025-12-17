package com.nan.dao.Impl;

import com.nan.dao.FriendDAO;
import com.nan.entity.FriendRequest;
import com.nan.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 好友管理DAO实现类
 */
public class FriendDAOImpl implements FriendDAO {

    /**
     * 添加好友请求
     * @param fromUser 发送请求的用户
     * @param toUser 接收请求的用户
     * @return 添加成功返回true, 否则返回false
     */
    public static boolean addFriendRequest(String fromUser, String toUser) {
        // 显式写入 status='pending' 以确保离线请求能被查询到
        String sql = "INSERT INTO friend_requests(from_user, to_user, status) VALUES(?, ?, 'pending')"; // SQL插入语句
        Connection conn = null; // 数据库连接
        PreparedStatement pstmt = null; // 预处理语句

        try{
            conn = DBUtil.getConnection(); // 获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预处理语句
            pstmt.setString(1, fromUser); // 设置第一个参数: 发送者
            pstmt.setString(2, toUser); // 设置第二个参数: 接收者
            return pstmt.executeUpdate() > 0; // 执行更新并返回结果
        } catch (SQLException e){ // 捕获SQL异常
            System.out.println("添加好友请求失败:" + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally{
            DBUtil.closeAll(conn, pstmt, null); // 关闭数据库资源
        }
    }

    /**
     * 处理好友请求
     * @param fromUser 发送请求的用户
     * @param toUser 接收请求的用户
     * @param accept 是否接受请求
     * @return 处理成功返回true, 否则返回false
     */
    public static boolean processFriendRequest(String fromUser, String toUser, boolean accept) {
        String updateRequestSQL = "UPDATE friend_requests SET status = ? WHERE from_user = ? AND to_user = ?"; // 更新请求状态SQL
        String insertFriendSQL = "INSERT INTO friend_relationships (user1, user2) VALUES(?, ?)"; // 插入好友关系SQL
        Connection conn = null; // 数据库连接
        PreparedStatement pstmt1 = null; // 第一个预处理语句
        PreparedStatement pstmt2 = null; // 第二个预处理语句
        try{
            conn =DBUtil.getConnection(); // 获取数据库连接
            conn.setAutoCommit(false); // 关闭自动提交, 开启事务

            // 更新好友请求状态
            pstmt1 = conn.prepareStatement(updateRequestSQL); // 创建更新请求状态语句
            pstmt1.setString(1, accept ? "accepted" : "rejected"); // 设置状态参数
            pstmt1.setString(2, fromUser); // 设置发送者参数
            pstmt1.setString(3, toUser); // 设置接收者参数
            pstmt1.executeUpdate(); // 执行更新

            if(accept){ // 如果接受请求
                // 插入好友关系
                pstmt2 = conn.prepareStatement(insertFriendSQL); // 创建插入好友关系语句
                // 确保user1是较小的用户名, 避免重复关系
                String user1 = fromUser.compareTo(toUser) < 0 ? fromUser : toUser; // 较小的用户名作为user1
                String user2 = fromUser.compareTo(toUser) < 0 ? toUser : fromUser; // 较大的用户名作为user2
                pstmt2.setString(1, user1); // 设置第一个用户参数
                pstmt2.setString(2, user2); // 设置第二个用户参数
                pstmt2.executeUpdate(); // 执行插入
            }

            conn.commit(); // 提交事务
            return true;
        } catch (SQLException e){ // 捕获SQL异常
            if(conn != null){ // 检查连接是否不为空
                try{
                    conn.rollback(); // 回滚事务
                } catch(SQLException ex){ // 捕获回滚异常
                    System.out.println("回滚事务失败: " + ex.getMessage()); // 输出错误信息
                    ex.printStackTrace(); // 打印异常堆栈
                }
            }
            System.err.println("处理好友请求失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally {
            DBUtil.closePreparedStatement(pstmt1); // 关闭第一个预处理语句
            DBUtil.closePreparedStatement(pstmt2); // 关闭第二个预处理语句
            DBUtil.closeConnection(conn); // 关闭数据库连接
        }
    }

    /**
     * 获取用户的好友列表
     * @param username 用户名
     * @return 好友列表
     */
    public static List<String> getFriends(String username) {
        List<String> friends = new ArrayList<>(); // 创建好友列表
        // 不依赖关系表的status字段，存在即表示已成为好友
        String sql = "SELECT user1, user2 FROM friend_relationships WHERE (user1 = ? OR user2 = ?)"; // 查询SQL
        Connection conn = null; // 数据库连接
        PreparedStatement pstmt = null; // 预处理语句
        ResultSet rs = null; // 结果集

        try{
            conn = DBUtil.getConnection(); // 获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预处理语句
            pstmt.setString(1, username); // 设置第一个参数
            pstmt.setString(2, username); // 设置第二个参数
            rs = pstmt.executeQuery(); // 执行查询

            while(rs.next()){ // 遍历结果集
                String user1 = rs.getString("user1"); // 获取user1
                String user2 = rs.getString("user2"); // 获取user2
                // 添加不是当前用户的那个用户名
                String friend = user1.equals(username) ? user2 : user1; // 确定好友用户名
                friends.add(friend); // 添加到好友列表
            }
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("获取好友列表失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
        } finally{
            DBUtil.closeAll(conn, pstmt, rs); // 关闭数据库资源
        }

        return friends;
    }

    /**
     * 检查两个用户是否是好友
     * @param user1 第一个用户
     * @param user2 第二个用户
     * @return 如果是好友返回true, 否则返回false
     */
    public static boolean areFriends(String user1, String user2) {
        // 不依赖关系表的status字段，存在即表示已成为好友
        String sql = "SELECT COUNT(*) FROM friend_relationships WHERE ((user1 = ? AND user2 = ?) OR (user1 = ? AND user2 = ?))";

        Connection conn = null; // 数据库连接
        PreparedStatement pstmt = null; // 预处理语句
        ResultSet rs = null; // 结果集

        try{
            conn =DBUtil.getConnection(); // 获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预处理语句
            // 确保参数顺序一致, 避免重复关系
            String u1 = user1.compareTo(user2) < 0 ? user1 : user2; // 较小的用户名
            String u2 = user1.compareTo(user2) < 0 ? user2 : user1; // 较大的用户名

            pstmt.setString(1, u1); // 设置第一个参数
            pstmt.setString(2, u2); // 设置第二个参数
            pstmt.setString(3, u1); // 设置第三个参数
            pstmt.setString(4, u2); // 设置第四个参数

            rs = pstmt.executeQuery(); // 执行查询
            if(rs.next()){ // 如果有结果
                return rs.getInt(1) > 0; // 返回是否存在好友关系
            }
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("检查好友关系失败: "  + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
        } finally{
            DBUtil.closeAll(conn, pstmt, rs); // 关闭数据库资源
        }

        return false; // 返回不是好友
    }

    /**
     * 双向删除好友关系（同时清理双方之间的好友请求记录）
     * @param user1 第一个用户
     * @param user2 第二个用户
     * @return 删除成功返回true，否则返回false
     */
    public static boolean deleteFriendship(String user1, String user2) { // 定义静态方法用于删除好友关系
        // 规范化顺序，确保(user1,user2)以字典序较小在前，便于与插入时的约定一致
        String u1 = user1.compareTo(user2) < 0 ? user1 : user2; // 选择较小的用户名作为u1
        String u2 = user1.compareTo(user2) < 0 ? user2 : user1; // 选择较大的用户名作为u2

        String deleteRelationSQL = "DELETE FROM friend_relationships WHERE (user1 = ? AND user2 = ?)"; // 删除关系SQL（按规范化顺序匹配）
        String deleteRequestsSQL = "DELETE FROM friend_requests WHERE (from_user = ? AND to_user = ?) OR (from_user = ? AND to_user = ?)"; // 双向清理请求SQL

        Connection conn = null; // 声明数据库连接
        PreparedStatement pstmt1 = null; // 删除关系的预处理语句
        PreparedStatement pstmt2 = null; // 删除请求的预处理语句

        try { // 开始异常捕获块
            conn = DBUtil.getConnection(); // 获取数据库连接
            conn.setAutoCommit(false); // 关闭自动提交，开启事务

            pstmt1 = conn.prepareStatement(deleteRelationSQL); // 准备删除关系的SQL
            pstmt1.setString(1, u1); // 绑定第一个参数：user1（较小）
            pstmt1.setString(2, u2); // 绑定第二个参数：user2（较大）
            int affected1 = pstmt1.executeUpdate(); // 执行删除关系语句，返回受影响行数

            pstmt2 = conn.prepareStatement(deleteRequestsSQL); // 准备删除请求的SQL
            pstmt2.setString(1, user1); // 绑定第一个参数：原始方向 from_user=user1
            pstmt2.setString(2, user2); // 绑定第二个参数：原始方向 to_user=user2
            pstmt2.setString(3, user2); // 绑定第三个参数：反向方向 from_user=user2
            pstmt2.setString(4, user1); // 绑定第四个参数：反向方向 to_user=user1
            int affected2 = pstmt2.executeUpdate(); // 执行删除请求语句，返回受影响行数

            conn.commit(); // 提交事务
            return affected1 > 0; // 若关系表删除到行，则视为成功（请求清理非必须）
        } catch (SQLException e) { // 捕获SQL异常
            if (conn != null) { // 若连接不为空
                try { // 尝试回滚
                    conn.rollback(); // 回滚事务，防止部分提交
                } catch (SQLException ex) { // 捕获回滚异常
                    System.err.println("删除好友回滚失败: " + ex.getMessage()); // 打印回滚失败信息
                    ex.printStackTrace(); // 打印回滚异常堆栈
                }
            }
            System.err.println("删除好友关系失败: " + e.getMessage()); // 打印删除失败信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally { // finally块，清理资源
            DBUtil.closePreparedStatement(pstmt1); // 关闭删除关系预处理语句
            DBUtil.closePreparedStatement(pstmt2); // 关闭删除请求预处理语句
            DBUtil.closeConnection(conn); // 关闭数据库连接
        }
    }

    /**
     * 获取待处理的好友请求
     * @param username 用户名
     * @return 待处理的好友请求列表
     */
    @Override
    public List<FriendRequest> getPendingRequests(String username) {
        List<FriendRequest> requests = new ArrayList<>(); // 创建请求列表
        // 兼容历史数据：status 为空也视为 pending
        String sql = "SELECT * FROM friend_requests WHERE to_user = ? AND (status = 'pending' OR status IS NULL)";// 查询SQL
        Connection conn = null; // 数据库连接
        PreparedStatement pstmt = null; // 预处理语句
        ResultSet rs = null; // 结果集

        try{
            conn = DBUtil.getConnection(); // 获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预处理语句
            pstmt.setString(1, username); // 设置参数
            rs = pstmt.executeQuery(); // 执行查询

            while(rs.next()){ // 遍历结果集
                FriendRequest request = new FriendRequest(); // 创建好友请求对象
                request.setId(rs.getLong("id")); // 设置ID
                request.setFromUser(rs.getString("from_user")); // 设置发送者
                request.setToUser(rs.getString("to_user")); // 设置接收者
                request.setStatus(rs.getString("status")); // 设置状态
                request.setCreatedAt(rs.getTimestamp("created_at")); // 设置创建时间
                requests.add(request); // 添加到请求列表
            }
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("获取待处理请求失败: "  + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
        } finally{
            DBUtil.closeAll(conn, pstmt, rs); // 关闭数据库资源
        }

        return requests; // 返回请求列表
    }
}
