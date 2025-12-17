package com.nan.dao.Impl;

import com.nan.dao.MessageDAO;
import com.nan.entity.GroupMessage;
import com.nan.entity.PrivateMessage;
import com.nan.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息记录DAO实现类
 */
public class MessageDAOImpl implements MessageDAO {


    @Override
    public boolean saveGroupMessage(String sender, String message) { // 保存群聊消息方法开始
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        String sql = "INSERT INTO group_messages(sender, message) VALUES(?,?)"; // 定义SQL插入语句

        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, sender); // 设置第一个参数: 发送者
            pstmt.setString(2, message); // 设置第二个参数: 消息内容
            int rowsAffected = pstmt.executeUpdate(); // 执行更新操作
            return rowsAffected > 0; // 返回是否成功插入(影响行数大于0)
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("保存群聊消息失败:" + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false;
        } finally{ // finally块开始, 确保资源被关闭
            DBUtil.closeAll(conn, pstmt, null); // 使用DBUtil关闭所有数据库资源(无ResultSet)
        }
    }

    // 保存私聊消息方法开始
    @Override
    public boolean savePrivateMessage(String sender, String receiver, String message) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        String sql = "INSERT INTO private_messages(sender, receiver, message) VALUES(?,?,?)"; // 定义SQL插入语句

        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, sender); // 设置第一个参数: 发送者
            pstmt.setString(2, receiver); // 设置第二个参数: 接收者
            pstmt.setString(3, message); // 设置第三个参数: 消息内容
            int rowsAffected = pstmt.executeUpdate(); // 执行更新操作
            return rowsAffected > 0; // 返回是否成功插入
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("保存私聊消息失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally {
            DBUtil.closeAll(conn, pstmt, null); // 使用DBUtil关闭所有数据库资源(无ResultSet)
        }
    }

    // 标记群聊消息删除方法开始
    @Override
    public boolean markGroupMessagesDeletedByUser(String username) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement checkStmt = null; // 声明检查语句变量,初始化为null
        PreparedStatement updateStmt = null; // 声明更新语句变量, 初始化为null
        ResultSet rs = null; // 声明结果集变量,初始化为null

        // 先查询用户是否已经删除过这些消息
        String checkSql = "SELECT id FROM group_messages WHERE deleted_by LIKE ? LIMIT 1"; // 定义检查SQL
        // 定义更新SQL
        String updateSql = "UPDATE group_messages SET deleted_by = CONCAT(COALESCE(deleted_by, ''), ?)" +
                "WHERE deleted_by NOT LIKE ? OR deleted_by IS NULL"; // 条件:未删除或删除列表不包含该用户
        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            checkStmt = conn.prepareStatement(checkSql); // 创建检查语句
            checkStmt.setString(1, "%" + username + "%"); // 设置模糊查询参数
            rs = checkStmt.executeQuery(); // 执行查询
            boolean hasRecordsToUpdate = rs.next(); // 检查是否有需要更新的记录

            if(!hasRecordsToUpdate){ // 如果没有需要更新的记录
                System.out.println("用户: " + username + "已删除过所有群聊消息"); // 输出提示信息
                return true; // 返回成功(无需操作)
            } // if语句结束

            DBUtil.closeResultSet(rs); // 关闭结果集
            DBUtil.closePreparedStatement(checkStmt); // 关闭检查语句

            // 执行更新操作
            updateStmt = conn.prepareStatement(updateSql); // 创建更新语句
            updateStmt.setString(1, username + ","); // 设置要添加的用户名(加逗号)
            updateStmt.setString(2, "%" + username + "%"); // 设置排除条件参数

            int rowsAffected = updateStmt.executeUpdate(); // 执行更新操作
            System.out.println("用户 " + username + " 标记删除了 " + rowsAffected + " 条群聊消息"); // 输出操作结果
            return rowsAffected >= 0; // 返回是否成功(>=0表示执行成功, 可能影响0行)

        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("标记群聊消息删除失败: "  + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally {
            // 注意: 检查语句和结果集可能已经提前关闭,所以需要分别处理
            DBUtil.closeResultSet(rs); // 确保结果集被关闭
            DBUtil.closePreparedStatement(checkStmt); // 关闭检查语句
            DBUtil.closePreparedStatement(updateStmt); // 关闭更新语句
            DBUtil.closeConnection(conn); // 关闭数据库连接
        }
    }

    // 标记私聊消息删除方法开始
    @Override
    public boolean markPrivateMessagesDeletedByUser(String username, String targetUser) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
//        String sql = "UPDATE private_messages SET" + // 定义更新SQ;
//                "deleted_by_sender = CASE WHEN sender ? THEN TRUE ELSE deleted_by_sender END," + // 更新发送者删除状态
//                "deleted_by_receiver = CASE WHEN receiver = ? THEN TRUE ELSE deleted_by_receiver END" + // 更新接受者删除状态
//                "WHERE (sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)"; // 条件: 两人之间的消息

        // 修复SQL语法错误：添加空格和修正条件
        String sql = "UPDATE private_messages SET " +
                "deleted_by_sender = CASE WHEN sender = ? THEN TRUE ELSE deleted_by_sender END, " +
                "deleted_by_receiver = CASE WHEN receiver = ? THEN TRUE ELSE deleted_by_receiver END " +
                "WHERE (sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)";
        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            pstmt = conn.prepareStatement(sql); // 创建预编译语句

            // 设置参数(注意参数顺序与SQL中的问号对位)
            pstmt.setString(1, username); // 第一个参数: 判断发送者
            pstmt.setString(2, username); // 第二个参数: 判断接受者
            pstmt.setString(3, username); // 第三个参数: 发送者是当前用户
            pstmt.setString(4, targetUser); // 第四个参数: 接收者是目标用户
            pstmt.setString(5, targetUser); // 第五个参数: 发送者是目标用户
            pstmt.setString(6,username); // 第六个参数: 接收者是当前用户

            int rowsAffected = pstmt.executeUpdate(); // 执行更新操作
            // 输出操作结果
            System.out.println("用户 " + username + " 标记删除了与 " + targetUser + " 的 " + rowsAffected + "条私聊消息");
            return rowsAffected >= 0; // 返回是否成功
        }  catch (SQLException e){ // 捕获SQL异常
            System.err.println("标记私聊消息删除失败:" + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回失败
        } finally {
            DBUtil.closeAll(conn, pstmt, null); // 使用DBUtil关闭所有数据库资源(无ResultSet)
        }
    }

    // 获取可见群聊消息方法开始
    @Override
    public List<GroupMessage> getVisibleGroupMessagesForUser(String username) {
        Connection conn = null; // 声明数据库连接变量, 初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        ResultSet rs = null; // 声明结果集变量, 初始化为null
        List<GroupMessage> messages = new ArrayList<>(); // 创建消息列表

        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            String sql = "SELECT id, sender, message, timestamp, deleted_by FROM group_messages " + // 定义查询SQL
                    "WHERE deleted_by NOT LIKE ? OR deleted_by IS NULL " + // 条件: 用户未删除或删除列表为空
                    "ORDER BY timestamp ASC"; // 按时间升序排列

            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, "%" + username + "%"); // 设置排除参数: 不包含该用户的删除标记
            rs = pstmt.executeQuery(); // 执行查询

            while(rs.next()){ // 遍历结果集
                GroupMessage msg = new GroupMessage(); // 创建群聊消息对象
                msg.setId(rs.getLong("id")); // 设置消息ID
                msg.setSender(rs.getString("sender")); // 设置发送者
                msg.setMessage(rs.getString("message")); // 设置消息内容
                msg.setTimestamp(rs.getTimestamp("timestamp")); // 设置时间戳
                msg.setDeletedBy(rs.getString("deleted_by")); // 设置删除者列表
                messages.add(msg); // 添加到消息列表
            } // while循环结束
            return messages; // 返回消息列表
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("获取可见群聊消息失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return messages; // 返回空列表(而不是null)
        } finally {
            DBUtil.closeAll(conn, pstmt, rs); // 使用DBUtil关闭所有数据库资源
        }
    } // 获取可见群聊消息方法结束

    // 获取可见私聊消息方法开始
    @Override
    public List<PrivateMessage> getVisiblePrivateMessagesForUser(String username, String targetUser) {
        Connection conn = null; // 声明数据库连接变量,初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量, 初始化为null
        ResultSet rs = null; // 声明结果集变量,初始化为null
        List<PrivateMessage> messages = new ArrayList<>(); // 创建消息列表

        try{
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            String sql = "SELECT id, sender, receiver, message, timestamp, deleted_by_sender, deleted_by_receiver " + // 定义查询SQL
                    "FROM private_messages " + // 从私聊消息表查询
                    "WHERE ((sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)) " + // 条件: 两个人之间的消息
                    "AND ((sender = ? AND deleted_by_sender = FALSE) OR (receiver = ? AND deleted_by_receiver = FALSE)) " + // 条件:用户未删除
                    "ORDER BY timestamp ASC"; // 按时间升序排列

            pstmt = conn.prepareStatement(sql); // 创建预编译语句

            // 设置参数(注意参数顺序)
            pstmt.setString(1, username); // 第一个参数: 发送者是当前用户
            pstmt.setString(2, targetUser); // 第二个参数: 接收者是目标用户
            pstmt.setString(3, targetUser); // 第三个参数: 发送者是目标用户
            pstmt.setString(4, username); // 第四个参数: 接收者是当前用户
            pstmt.setString(5, username); // 第五个参数: 检查当前用户的删除状态
            pstmt.setString(6, username); // 第六个参数: 检查当前用户的删除状态

            rs = pstmt.executeQuery(); // 执行查询

            while(rs.next()){ // 遍历结果集
                PrivateMessage msg = new PrivateMessage(); // 创建私聊消息对象
                msg.setId(rs.getLong("id")); // 设置消息ID
                msg.setSender(rs.getString("sender")); // 设置发送者
                msg.setReceiver(rs.getString("receiver")); // 设置接收者
                msg.setMessage(rs.getString("message")); // 设置消息内容
                msg.setTimestamp(rs.getTimestamp("timestamp")); // 设置时间戳
                msg.setDeletedBySender(rs.getBoolean("deleted_by_sender")); // 设置发送者删除状态
                msg.setDeletedByReceiver(rs.getBoolean("deleted_by_receiver")); // 设置接收者删除状态
                messages.add(msg); // 添加到消息列表
            } // while循环结束
            return messages; // 返回消息列表
        } catch (SQLException e){ // 捕获SQL异常
            System.err.println("获取可见私聊消息失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return messages; // 返回空列表(而不是null)
        } finally {
            DBUtil.closeAll(conn, pstmt, rs); // 使用DBUtil关闭所有数据库资源
        }
    }

    /**
     * 获取两个用户之间的私聊消息(按时间顺序排序)
     * @param user1
     * @param user2
     * @return
     */
    public List<PrivateMessage> getPrivateMessagesBetweenUsers(String user1, String user2){
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<PrivateMessage> messages = new ArrayList<>();

        try{
            conn =DBUtil.getConnection();
            // 修改SQL语句,获取两个用户之间的所有消息, 按时间升序排列
            String sql = "SELECT id, sender, receiver, message, timestamp, deleted_by_sender, deleted_by_receiver " +
                    "FROM private_messages " +
                    "WHERE ((sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)) " +
                    "ORDER BY timestamp ASC"; // 按时间顺序排列

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user1);
            pstmt.setString(2, user2);
            pstmt.setString(3, user2);
            pstmt.setString(4, user1);

            rs = pstmt.executeQuery();

            while(rs.next()){
                PrivateMessage msg = new PrivateMessage();
                msg.setId(rs.getLong("id"));
                msg.setSender(rs.getString("sender"));
                msg.setReceiver(rs.getString("receiver"));
                msg.setMessage(rs.getString("message"));
                msg.setTimestamp(rs.getTimestamp("timestamp"));
                msg.setDeletedBySender(rs.getBoolean("deleted_by_sender"));
                msg.setDeletedByReceiver(rs.getBoolean("deleted_by_receiver"));
                messages.add(msg);
            }
            return messages;

        } catch (SQLException e){
            System.err.println("获取私聊消息失败: "  + e.getMessage());
            e.printStackTrace();
            return messages; // 返回空列表而不是null
        } finally {
            DBUtil.closeAll(conn, pstmt, rs);
        }


    }



    //  以下是复制下来的内容：

    /**
     * 获取用户未删除的群聊消息数量（用于调试和监控）
     * @param username 用户名
     * @return 未删除的消息数量
     */
    public int getVisibleGroupMessageCount(String username) { // 获取可见群聊消息数量方法开始
        Connection conn = null; // 声明数据库连接变量，初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量，初始化为null
        ResultSet rs = null; // 声明结果集变量，初始化为null

        try { // try块开始
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            String sql = "SELECT COUNT(*) FROM group_messages WHERE deleted_by NOT LIKE ? OR deleted_by IS NULL"; // 定义计数SQL
            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, "%" + username + "%"); // 设置排除参数
            rs = pstmt.executeQuery(); // 执行查询

            if (rs.next()) { // 如果结果集有数据
                return rs.getInt(1); // 返回第一列的值（计数结果）
            } // if语句结束

            return 0; // 如果没有结果，返回0
        } catch (SQLException e) { // 捕获SQL异常
            System.err.println("获取群聊消息数量失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return 0; // 返回0表示失败
        } finally { // finally块开始，确保资源被关闭
            DBUtil.closeAll(conn, pstmt, rs); // 使用DBUtil关闭所有数据库资源
        } // try-catch-finally块结束
    } // 获取可见群聊消息数量方法结束

    /**
     * 检查用户是否已经删除了与目标用户的所有私聊消息
     * @param username 用户名
     * @param targetUser 目标用户名
     * @return 如果已全部删除返回true，否则返回false
     */
    public boolean hasDeletedAllPrivateMessages(String username, String targetUser) { // 检查是否删除所有私聊消息方法开始
        Connection conn = null; // 声明数据库连接变量，初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量，初始化为null
        ResultSet rs = null; // 声明结果集变量，初始化为null

        try { // try块开始
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            // 查询是否存在用户未删除的消息
            String sql = "SELECT COUNT(*) FROM private_messages " + // 定义查询SQL
                    "WHERE ((sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)) " + // 条件：两人之间的消息
                    "AND ((sender = ? AND deleted_by_sender = FALSE) OR (receiver = ? AND deleted_by_receiver = FALSE))"; // 条件：用户未删除

            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, username); // 第一个参数：发送者是当前用户
            pstmt.setString(2, targetUser); // 第二个参数：接收者是目标用户
            pstmt.setString(3, targetUser); // 第三个参数：发送者是目标用户
            pstmt.setString(4, username); // 第四个参数：接收者是当前用户
            pstmt.setString(5, username); // 第五个参数：检查当前用户的删除状态
            pstmt.setString(6, username); // 第六个参数：检查当前用户的删除状态

            rs = pstmt.executeQuery(); // 执行查询

            if (rs.next()) { // 如果结果集有数据
                return rs.getInt(1) == 0; // 如果未删除的消息数量为0，返回true（已全部删除）
            } // if语句结束

            return true; // 如果没有结果，认为已全部删除
        } catch (SQLException e) { // 捕获SQL异常
            System.err.println("检查私聊消息删除状态失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回false表示检查失败
        } finally { // finally块开始，确保资源被关闭
            DBUtil.closeAll(conn, pstmt, rs); // 使用DBUtil关闭所有数据库资源
        } // try-catch-finally块结束
    } // 检查是否删除所有私聊消息方法结束

    /**
     * 获取用户离线期间的私聊消息
     * @param username 用户名
     * @return 离线私聊消息列表
     */
    public List<PrivateMessage> getOfflinePrivateMessages(String username) { // getOfflinePrivateMessages方法开始
        Connection conn = null; // 声明数据库连接变量，初始化为null
        PreparedStatement pstmt = null; // 声明预编译语句变量，初始化为null
        ResultSet rs = null; // 声明结果集变量，初始化为null
        List<PrivateMessage> messages = new ArrayList<>(); // 创建消息列表

        try { // try块开始
            conn = DBUtil.getConnection(); // 使用DBUtil获取数据库连接
            // 查询接收者是当前用户且接收者未删除的消息，按时间降序排列，限制数量避免过多消息
//            String sql = "SELECT id, sender, receiver, message, timestamp, deleted_by_sender, deleted_by_receiver " + // 定义查询SQL
//                    "FROM private_messages " + // 从私聊消息表查询
//                    "WHERE receiver = ? " + // 条件：接收者是当前用户
//                    "AND deleted_by_receiver = FALSE " + // 条件：接收者未删除
//                    "ORDER BY timestamp DESC " + // 按时间降序排列，最新的消息在前
//                    "LIMIT 50"; // 限制最多返回50条消息，避免过多消息影响性能

            // 只查询未读的消息
            String sql = "SELECT * FROM private_messages WHERE receiver = ? AND is_read = 0 ORDER BY timestamp";


            pstmt = conn.prepareStatement(sql); // 创建预编译语句
            pstmt.setString(1, username); // 设置第一个参数：接收者用户名
            rs = pstmt.executeQuery(); // 执行查询

            while (rs.next()) { // 遍历结果集
                PrivateMessage msg = new PrivateMessage(); // 创建私聊消息对象
                msg.setId(rs.getLong("id")); // 设置消息ID
                msg.setSender(rs.getString("sender")); // 设置发送者
                msg.setReceiver(rs.getString("receiver")); // 设置接收者
                msg.setMessage(rs.getString("message")); // 设置消息内容
                msg.setTimestamp(rs.getTimestamp("timestamp")); // 设置时间戳
                msg.setDeletedBySender(rs.getBoolean("deleted_by_sender")); // 设置发送者删除状态
                msg.setDeletedByReceiver(rs.getBoolean("deleted_by_receiver")); // 设置接收者删除状态
                msg.setRead(rs.getBoolean("is_read"));
                messages.add(msg); // 添加到消息列表
            } // while循环结束
            
            // 反转列表，使消息按时间升序排列（从旧到新）
            java.util.Collections.reverse(messages); // 反转消息列表
            return messages; // 返回消息列表
        } catch (SQLException e) { // 捕获SQL异常
            System.err.println("获取离线私聊消息失败: " + e.getMessage()); // 输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return messages; // 返回空列表
        } finally { // finally块开始
            DBUtil.closeAll(conn, pstmt, rs); // 使用DBUtil关闭所有数据库资源
        } // try-catch-finally块结束
    } // getOfflinePrivateMessages方法结束


    // 以下新增: 解决 私聊消息依旧登录显示的问题
    /**
     * 标记私聊消息为已读
     * @param reader 读取者
     * @param sender 发送者
     */
    public void markPrivateMessagesAsRead(String reader, String sender) {
        String sql = "UPDATE private_messages SET is_read = 1 WHERE receiver = ? AND sender = ? AND is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reader);
            pstmt.setString(2, sender);
            int updated = pstmt.executeUpdate();
            System.out.println("标记了 " + updated + " 条来自 " + sender + " 给 " + reader + " 的私聊消息为已读");
        } catch (SQLException e) {
            System.err.println("标记私聊消息为已读失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 物理删除双方都已删除的两人之间的私聊消息
     */
    @Override
    public int purgeFullyDeletedPrivateMessagesBetween(String user1, String user2) {
        // 简化：针对单条记录模型，只删除双方标记均为 TRUE 的记录
        String sql = "DELETE FROM private_messages " +
                "WHERE ((sender = ? AND receiver = ?) OR (sender = ? AND receiver = ?)) " +
                "AND COALESCE(deleted_by_sender, 0) = 1 AND COALESCE(deleted_by_receiver, 0) = 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user1);
            pstmt.setString(2, user2);
            pstmt.setString(3, user2);
            pstmt.setString(4, user1);
            int deleted = pstmt.executeUpdate();
            if (deleted > 0) {
                System.out.println("物理删除了 " + deleted + " 条 " + user1 + " 与 " + user2 + " 之间的私聊消息");
            }
            return deleted;
        } catch (SQLException e) {
            System.err.println("物理删除私聊消息失败: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 全表清理：物理删除所有双方都已删除的私聊记录
     */
    @Override
    public int purgeAllFullyDeletedPrivateMessages() {
        String sql = "DELETE FROM private_messages WHERE COALESCE(deleted_by_sender, 0) = 1 AND COALESCE(deleted_by_receiver, 0) = 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int deleted = pstmt.executeUpdate();
            if (deleted > 0) {
                System.out.println("全表清理物理删除了 " + deleted + " 条双方已删除的私聊消息");
            }
            return deleted;
        } catch (SQLException e) {
            System.err.println("全表物理删除私聊消息失败: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 物理删除群聊表中的所有消息
     * @return 删除的行数
     */
    @Override
    public int purgeAllGroupMessages() { // 新增：删除群聊表全部记录
        String sql = "DELETE FROM group_messages"; // 定义删除SQL
        try (Connection conn = DBUtil.getConnection(); // 获取连接
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // 预处理语句
            return pstmt.executeUpdate(); // 执行删除并返回受影响行数
        } catch (Exception e) { // 捕获异常
            System.err.println("删除群聊消息失败: " + e.getMessage()); // 打印错误
            return 0; // 返回0表示未删除
        }
    }
}
