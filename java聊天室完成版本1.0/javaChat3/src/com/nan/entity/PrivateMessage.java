package com.nan.entity;

import java.util.Date;

/**
 * 私聊消息实体类
 */
public class PrivateMessage {
    private Long id; // 消息ID
    private String sender; // 发送者用户名
    private String receiver; // 接收者用户名
    private String message; // 消息内容
    private Date timestamp; // 发送时间
    private boolean deletedBySender; // 发送者是否删除
    private boolean deletedByReceiver; // 接收者是否删除
    private boolean read;

    @Override
    public String toString() {
        return "PrivateMessage{" +
                "id=" + id +
                ", sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", deletedBySender=" + deletedBySender +
                ", deletedByReceiver=" + deletedByReceiver +
                ", read=" + read +
                '}';
    }

    public PrivateMessage() {
    }

    public PrivateMessage(Long id, String sender, String receiver, String message, Date timestamp, boolean deletedBySender, boolean deletedByReceiver, boolean read) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
        this.timestamp = timestamp;
        this.deletedBySender = deletedBySender;
        this.deletedByReceiver = deletedByReceiver;
        this.read = read;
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

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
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

    public boolean isDeletedBySender() {
        return deletedBySender;
    }

    public void setDeletedBySender(boolean deletedBySender) {
        this.deletedBySender = deletedBySender;
    }

    public boolean isDeletedByReceiver() {
        return deletedByReceiver;
    }

    public void setDeletedByReceiver(boolean deletedByReceiver) {
        this.deletedByReceiver = deletedByReceiver;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
