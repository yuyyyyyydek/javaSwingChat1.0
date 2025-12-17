package com.nan.dao;

import com.nan.entity.FriendRequest;

import java.util.List;

/**
 * 好友管理DAO接口
 */
public interface FriendDAO {

    /**
     * 添加好友请求
     * @param fromUser 发送请求的用户
     * @param toUser 接收请求的用户
     * @return 添加成功返回true,否则返回false
     */
    //boolean addFriendRequest(String fromUser, String toUser); // 添加好友请求方法


    /**
     * 处理好友请求
     * @param fromUser 发送请求的用户
     * @param toUser 接收请求的用户
     * @param accept 是否接受请求
     * @return 处理成功返回true, 否则返回false
     */
    //boolean processFriendRequest(String fromUser, String toUser, boolean accept); // 处理好友请求方法


    /**
     * 获取用户的好友列表
     * @param username 用户名
     * @return 好友列表
     */
    //List<String> getFriends(String username); // 获取好友列表方法

    /**
     * 检查两个用户是否是好友
     * @param user1 第一个用户
     * @param user2 第二个用户
     * @return 如果是好友返回true, 否则返回false
     */
    //boolean areFriends(String user1, String user2); // 检查好友关系方法

    /**
     * 获取待处理的好友请求
     * @param username 用户名
     * @return 待处理的好友请求列表
     */
    List<FriendRequest> getPendingRequests(String username); // 获取待处理请求方法
}
