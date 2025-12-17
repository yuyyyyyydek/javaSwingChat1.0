package com.nan.dao;

import com.nan.entity.GroupMessage;
import com.nan.entity.PrivateMessage;

import java.util.List;

/**
 * 消息记录DAO
 */
public interface MessageDAO {

    /**
     * 保存群聊消息到数据库
     * @param sender 发送者用户名
     * @param message 消息内容
     * @return 保存成功返回true, 否则返回false
     */
    boolean saveGroupMessage(String sender, String message); // 保存群聊消息方法声明

    /**
     * 保存私聊消息到数据库
     * @param sender 发送者用户名
     * @param receiver 接收者用户名
     * @param message 消息内容
     * @return 保存成功返回true,否则返回false
     */
    boolean savePrivateMessage(String sender, String receiver, String message); // 保存私聊消息方法声明

    /**
     * 标记用户已删除群聊历史记录
     * @param username 用户名
     * @return 操作成功返回true, 否则返回false
     */
    boolean markGroupMessagesDeletedByUser(String username); // 标记群聊消息删除方法声明

    /**
     * 标记用户已删除与特定用户的私聊历史记录
     * @param username 用户名
     * @param targetUser 目标用户名
     * @return 操作成功返回true,否则返回false
     */
    boolean markPrivateMessagesDeletedByUser(String username, String targetUser); // 标记私聊消息删除方法声明


    /**
     * 获取用户可见的群聊消息(排除用户已删除的)
     * @param username 用户名
     * @return 可见的群聊消息列表
     */
    List<GroupMessage> getVisibleGroupMessagesForUser(String username); // 获取可见群聊消息方法声明


    /**
     * 获取用户与特定用户的可见私聊消息
     * @param username
     * @param targetUser
     * @return
     */
    List<PrivateMessage> getVisiblePrivateMessagesForUser(String username, String targetUser);// 获取可见私聊消息方法声明

    /**
     * 获取用户离线期间的私聊消息
     * @param username 用户名
     * @return 离线私聊消息列表
     */
    List<PrivateMessage> getOfflinePrivateMessages(String username); // 声明获取离线私聊消息方法

    // 以下新增内容：为了解决私聊消息登录后依旧存在问题
    public void markPrivateMessagesAsRead(String sender, String receiver);

    /**
     * 物理删除双方都已删除的两人之间的私聊消息
     * @param user1 用户1
     * @param user2 用户2
     * @return 删除的行数
     */
    int purgeFullyDeletedPrivateMessagesBetween(String user1, String user2);

    /**
     * 物理删除所有双方都已删除的私聊记录（全表范围）
     * @return 删除的行数
     */
    int purgeAllFullyDeletedPrivateMessages();

    /**
     * 物理删除群聊表中的所有消息
     * @return 删除的行数
     */
    int purgeAllGroupMessages();
}
