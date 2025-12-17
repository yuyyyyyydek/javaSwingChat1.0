package com.nan.entity;

import java.util.Date;

/**
 * 群聊消息实体类
 */
public class GroupMessage {
    private Long id; // 消息ID
    private String sender; // 发送者用户名
    private String message; // 消息内容
    private Date timestamp; // 发送时间
    private String deletedBy; // 已删除此消息的用户列表(逗号分隔)

    public GroupMessage() {
    }

    public GroupMessage(Long id, String sender, String message, Date timestamp, String deletedBy) {
        this.id = id;
        this.sender = sender;
        this.message = message;
        this.timestamp = timestamp;
        this.deletedBy = deletedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getDeletedBy() {
        return deletedBy;
    }

    public void setDeletedBy(String deletedBy) {
        this.deletedBy = deletedBy;
    }

    @Override
    public String toString() {
        return "GroupMessage{" +
                "id=" + id +
                ", sender='" + sender + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", deletedBy='" + deletedBy + '\'' +
                '}';
    }
}
