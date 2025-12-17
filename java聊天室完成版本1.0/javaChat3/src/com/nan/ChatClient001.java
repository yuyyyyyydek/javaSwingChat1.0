package com.nan;

import javax.swing.*;

public class ChatClient001 {

    /**
     * 主方法
     * @param args 命令行参数
     */
    public static void main(String[] args) { // main方法开始
        SwingUtilities.invokeLater(() -> new ChatClient5()); // 在事件分发线程中启动第一个客户端
    } // main方法结束

}
