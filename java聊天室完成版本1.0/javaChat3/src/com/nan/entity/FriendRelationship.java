package com.nan.entity;

import java.sql.Timestamp;

/**
 * 好友关系实体类
 */
public class FriendRelationship {

    private Long id; // 关系ID
    private String user1; // 用户1
    private String user2; // 用户2
    private String status; // 状态(pending/accepted/rejected)
    // pending = 待定的  accepted = 接受  rejected = 拒绝
    private Timestamp createdAt; // 创建时间

    public FriendRelationship() {
    }

    public FriendRelationship(Long id, String user1, String user2, String status, Timestamp createdAt) {
        this.id = id;
        this.user1 = user1;
        this.user2 = user2;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUser1() {
        return user1;
    }

    public void setUser1(String user1) {
        this.user1 = user1;
    }

    public String getUser2() {
        return user2;
    }

    public void setUser2(String user2) {
        this.user2 = user2;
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
        return "FriendRelationship{" +
                "id=" + id +
                ", user1='" + user1 + '\'' +
                ", user2='" + user2 + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
