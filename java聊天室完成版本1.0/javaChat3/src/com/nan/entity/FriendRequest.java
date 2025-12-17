package com.nan.entity;

import java.sql.Timestamp;

/**
 * 好友请求实体类
 */
public class FriendRequest {

    private Long id; // 请求ID
    private String fromUser; // 发送请求的用户
    private String toUser; // 接收请求的用户
    private String status; // 状态(pending/accepted/rejected)
    // pending = 待定的  accepted = 接受  rejected = 拒绝
    private Timestamp createdAt; // 创建时间

    public FriendRequest() {
    }

    public FriendRequest(Long id, String fromUser, String toUser, String status, Timestamp createdAt) {
        this.id = id;
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFromUser() {
        return fromUser;
    }

    public void setFromUser(String fromUser) {
        this.fromUser = fromUser;
    }

    public String getToUser() {
        return toUser;
    }

    public void setToUser(String toUser) {
        this.toUser = toUser;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "FriendRequest{" +
                "id=" + id +
                ", fromUser='" + fromUser + '\'' +
                ", toUser='" + toUser + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
