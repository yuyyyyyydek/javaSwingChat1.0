package com.nan; // 定义服务器包名为com.nan.server

import java.io.*; // 导入IO相关类
import java.net.*; // 导入网络相关类
import java.util.*; // 导入工具类
import java.util.concurrent.*; // 导入并发工具类
import com.nan.dao.Impl.FriendDAOImpl; // 导入好友DAO
import com.nan.dao.Impl.MessageDAOImpl;
import com.nan.dao.Impl.UserDAOImpl;
import com.nan.entity.FriendRequest; // 导入好友请求实体
import com.nan.entity.User;

/**
 * 聊天服务器类
 */
public class ChatServer3 { // 定义ChatServer2类
    private static final int PORT = 8888; // 定义服务器端口号为8888
    private static Map<String, PrintWriter> clientWriters = new ConcurrentHashMap<>(); // 创建线程安全的客户端写入器映射
    private static final Map<String, String> userNames = new ConcurrentHashMap<>(); // 创建线程安全的用户名映射

    // 创建消息记录DAO实例
    private static MessageDAOImpl messageDAO = new MessageDAOImpl();


    /**
     * 主方法
     * @param args 命令行参数
     */
    public static void main(String[] args) { // main方法开始
        System.out.println("聊天服务器3启动在端口 " + PORT + " ..."); // 输出启动信息到控制台
        ExecutorService pool = Executors.newFixedThreadPool(10); // 创建固定大小的线程池，最大10个线程

        try (ServerSocket serverSocket = new ServerSocket(PORT)) { // 创建服务器套接字，使用try-with-resources
            while (true) { // 无限循环接受客户端连接
                Socket clientSocket = serverSocket.accept(); // 接受客户端连接
                pool.execute(new ClientHandler(clientSocket)); // 创建客户端处理线程并提交到线程池
            } // while循环结束
        } catch (IOException e) { // 捕获IO异常
            System.err.println("服务器错误: " + e.getMessage()); // 输出错误信息到标准错误流
            e.printStackTrace(); // 打印异常堆栈跟踪
        } // try-catch块结束
    } // main方法结束

    /**
     * 客户端处理线程内部类
     */
    private static class ClientHandler implements Runnable { // ClientHandler内部类开始
        private Socket socket; // 客户端套接字
        private BufferedReader in; // 输入流
        private PrintWriter out; // 输出流
        private String userName; // 用户名

        /**
         * 构造函数
         * @param socket 客户端套接字
         */
        public ClientHandler(Socket socket) { // 构造函数开始
            this.socket = socket; // 初始化客户端套接字
        } // 构造函数结束

        @Override // 重写父类方法
        public void run() { // run方法开始
            try { // try块开始
                in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // 初始化输入流
                out = new PrintWriter(socket.getOutputStream(), true); // 初始化输出流，自动刷新

                // 创建用户DAO实例, 用于用户认证
                UserDAOImpl userDAO = new UserDAOImpl(); // 实例化用户DAO

                // 确保 users 表大小写敏感且唯一（只在第一次命中时执行，失败忽略）
                try { // 保护性调用
                    com.nan.util.DatabaseVerifier.ensureUsersTableCaseSensitive(); // 确保用户名大小写敏感与唯一索引
                } catch (Throwable ignore) { // 忽略所有异常，避免影响正常认证流程
                }

                // 首先处理认证(登录或注册)
                out.println("AUTH_REQUEST"); // 发送认证请求到客户端
                String authCommand = in.readLine(); // 读取认证命令

                if(authCommand == null){ // 检查认证命令是否为空
                    return; // 如果为空,直接返回
                }

                if(authCommand.startsWith("LOGIN:")){ // 处理登录请求
                    // 格式: LOGIN:username:password
                    String[] loginParts = authCommand.substring(6).split(":", 2); // 分割登录信息
                    if(loginParts.length == 2){ // 确保分割成功
                        String inputUsername = loginParts[0]; // 获取输入的用户名
                        String password = loginParts[1]; // 获取输入的密码

                        // 验证用户登录信息
                        if(userDAO.login(inputUsername, password)){ // 调用DAO验证登录
                            userName = inputUsername; // 设置用户名
                            out.println("LOGIN_SUCCESS"); // 发送登录成功消息
                        } else { // 如果登录失败
                            out.println("LOGIN_FAILED:用户名或密码错误"); // 发送登录失败消息
                            return; // 直接返回
                        }
                    }
                } else if(authCommand.startsWith("REGISTER:")){ // 处理注册请求
                    // 格式: REGISTER:username:password
                    String[] registerParts = authCommand.substring(9).split(":",2); // 分割注册信息
                    if(registerParts.length == 2){ // 确保分割成功
                        String inputUsername = registerParts[0]; // 获取输入的用户名
                        String password = registerParts[1]; // 获取输入的密码

                        // 新增：服务端校验用户名/密码不能包含空白字符
                        if (inputUsername == null || password == null || inputUsername.matches(".*\\s+.*") || password.matches(".*\\s+.*")) { // 匹配任意空白
                            out.println("REGISTER_FAILED:用户名和密码不能包含空格"); // 返回失败原因
                            return; // 结束处理
                        }

                        // 检查用户名是否已存在
                        if(userDAO.userExist(inputUsername)){ // 调用DAO检查用户是否存在
                            out.println("REGISTER_FAILED:用户名已存在"); // 发送注册失败消息
                            return; // 直接返回
                        } else { // 如果用户名不存在
                            // 创建新用户并注册
                            User newUser = new User(inputUsername, password); // 创建用户对象
                            if(userDAO.register(newUser)){ // 调用DAO注册用户
                                userName = inputUsername; // 设置用户名
                                out.println("REGISTER_SUCCESS"); // 发送注册成功信息
                            } else { // 如果注册失败
                                out.println("REGISTER_FAILED:注册失败, 请重试"); // 发送注册消息失败信息
                                return; // 直接返回
                            }
                        }
                    }
                } else { // 如果不是登录或注册命令
                    out.println("AUTH_FAILED:无效的认证命令"); // 发送认证失败消息
                    return; // 直接返回
                }




                // 处理用户名
                out.println("USERNAME_REQUEST"); // 发送用户名请求到客户端
                userName = in.readLine(); // 读取客户端发送的用户名

                if (userName == null) { // 检查用户名是否为空（客户端断开连接）
                    return; // 直接返回
                } // if语句结束

                // 认证成功后，继续原有的用户名处理逻辑(确保不重复登录)
                synchronized (userNames) { // 同步代码块，确保线程安全
                    if (userNames.containsValue(userName)) { // 检查用户名是否已存在 // 检查用户名是否已在线
                        out.println("USERNAME_EXISTS"); // 发送用户名已存在消息
                        return; // 直接返回
                    } else { // 用户名可用 // 如果用户名不在线
                        userNames.put(socket.getRemoteSocketAddress().toString(), userName); // 添加用户名到映射
                        clientWriters.put(userName, out); // 添加客户端写入器到映射
                        out.println("USERNAME_ACCEPTED"); // 发送用户名接受消息
                    } // if-else语句结束
                } // 同步代码块结束

                // 广播用户加入消息
                broadcast("SYSTEM:用户 " + userName + " 加入了聊天室"); // 广播系统消息
                // 在显示用户列表前，先清理双方都删除的私聊记录
                try {
                    int purgedBeforeUserList = messageDAO.purgeAllFullyDeletedPrivateMessages();
                    if (purgedBeforeUserList > 0) {
                        System.out.println("显示用户列表前清理，物理删除记录数: " + purgedBeforeUserList);
                    }
                } catch (Exception ignore) {}
                broadcastUserList(); // 广播用户列表更新

                // 用户登录后，推送其离线期间的待处理好友请求（仅提示，不弹窗）
                try { // try块开始
                    java.util.List<FriendRequest> pending = new FriendDAOImpl().getPendingRequests(userName); // 获取待处理的好友请求列表
                    if (pending != null) { // 如果列表不为空
                        for (FriendRequest fr : pending) { // 遍历所有待处理请求
                            out.println("FRIEND_PENDING:" + fr.getFromUser()); // 发送好友请求待处理消息
                        } // for循环结束
                    } // if语句结束
                } catch (Exception ignore) { // 捕获异常
                    // 忽略异常，避免影响登录流程
                } // try-catch块结束

                // 新增：用户登录后，推送其离线期间的私聊消息
                // 在ClientHandler的run方法中，修改推送离线私聊消息的代码段
// 新增：用户登录后，推送其离线期间的私聊消息计数
                try { // try块开始
                    java.util.List<com.nan.entity.PrivateMessage> offlineMessages = messageDAO.getOfflinePrivateMessages(userName); // 获取离线期间的私聊消息
                    if (offlineMessages != null && !offlineMessages.isEmpty()) { // 如果有离线消息
                        System.out.println("用户 " + userName + " 上线，有 " + offlineMessages.size() + " 条离线私聊消息"); // 输出日志信息

                        // 统计不同发送者的未读消息数量
                        Map<String, Integer> senderCountMap = new HashMap<>(); // 创建发送者计数映射
                        for (com.nan.entity.PrivateMessage msg : offlineMessages) { // 遍历所有离线消息
                            String sender = msg.getSender(); // 获取发送者
                            senderCountMap.put(sender, senderCountMap.getOrDefault(sender, 0) + 1); // 计数加1
                        } // for循环结束

                        // 为每个有未读消息的发送者发送通知
                        for (Map.Entry<String, Integer> entry : senderCountMap.entrySet()) { // 遍历发送者计数映射
                            String sender = entry.getKey(); // 获取发送者
                            int count = entry.getValue(); // 获取消息数量
                            out.println("OFFLINE_PRIVATE_NOTIFY:" + sender + ":" + count); // 发送离线消息通知
                        } // for循环结束
                    } // if语句结束
                } catch (Exception e) { // 捕获异常
                    System.err.println("推送离线私聊消息通知失败: " + e.getMessage()); // 输出错误信息
                } // try-catch块结束

                // 登录后补充触发一次全表清理：删除双方都已删除的记录
                try {
                    int purgedAllOnLogin = messageDAO.purgeAllFullyDeletedPrivateMessages();
                    if (purgedAllOnLogin > 0) {
                        System.out.println("登录后全表清理，物理删除记录数: " + purgedAllOnLogin);
                    }
                } catch (Exception ignore) {}

                String message; // 声明消息变量
                while ((message = in.readLine()) != null) { // 循环读取客户端消息
                    System.out.println("收到消息: " + message); // 输出收到的消息到控制台

                    if (message.startsWith("MESSAGE:")) { // 处理公共消息
                        String content = message.substring(8); // 提取消息内容（去掉"MESSAGE:"前缀）

                        // 使用DAO保存群聊消息到数据库
                        messageDAO.saveGroupMessage(userName, content); // 调用DAO保存群聊消息
                        broadcast("MESSAGE:[" + userName + "]: " + content); // 广播消息
                    } else if (message.startsWith("PRIVATE:")) { // 处理私聊消息
                        String[] parts = message.substring(8).split(":", 2); // 分割消息为两部分：目标用户和消息内容
                        if (parts.length == 2) { // 确保分割成功
                            String targetUser = parts[0]; // 获取目标用户
                            String privateMessage = parts[1]; // 获取私聊消息

                            // 使用DAO保存私聊消息到数据库
                            messageDAO.savePrivateMessage(userName, targetUser, privateMessage); // 调用DAO保存私聊消息
                            sendPrivateMessage(userName, targetUser, privateMessage); // 发送私聊消息
                        } // if语句结束
                    } else if (message.startsWith("FRIEND_REQUEST:")) { // 处理好友请求
                        String[] parts = message.substring(15).split(":"); // 分割好友请求消息（去掉"FRIEND_REQUEST:"前缀）
                        if (parts.length >= 3) { // 确保分割成功
                            String fromUser = parts[0]; // 获取发送者
                            String toUser = parts[1]; // 获取接收者
                            String action = parts[2]; // 获取动作类型

                            // 查找目标用户的输出流并发送好友请求
                            PrintWriter targetWriter = clientWriters.get(toUser); // 获取目标用户的写入器
                            if (targetWriter != null) { // 检查目标用户是否在线
                                targetWriter.println("FRIEND_REQUEST:" + fromUser + ":" + action); // 发送好友请求
                            } // if语句结束
                        } // if语句结束
					} else if (message.startsWith("FRIEND_ACCEPTED:")) { // 好友请求被同意
						String[] parts = message.substring(16).split(":"); // fromUser:toUser
						if (parts.length >= 2) {
							String fromUser = parts[0];
							String toUser = parts[1];
							// 通知双方刷新好友列表
							PrintWriter fromWriter = clientWriters.get(fromUser);
							PrintWriter toWriter = clientWriters.get(toUser);
							if (fromWriter != null) fromWriter.println("FRIEND_UPDATED");
							if (toWriter != null) toWriter.println("FRIEND_UPDATED");
						}
					} else if (message.startsWith("FRIEND_REJECTED:")) { // 好友请求被拒绝
						String[] parts = message.substring(16).split(":"); // fromUser:toUser
						if (parts.length >= 2) {
							String fromUser = parts[0];
							// 可选：通知发起方被拒绝（这里仅提示，无强制刷新）
							PrintWriter fromWriter = clientWriters.get(fromUser);
							if (fromWriter != null) fromWriter.println("SYSTEM:您的好友请求被拒绝");
						}
                    } else if (message.startsWith("FRIEND_PENDING_QUERY:")) { // 客户端请求待处理好友列表
                        String user = message.substring(21);
                        try {
                            java.util.List<FriendRequest> pending = new FriendDAOImpl().getPendingRequests(user);
                            String payload;
                            if (pending == null || pending.isEmpty()) {
                                payload = "";
                            } else {
                                java.util.List<String> froms = new java.util.ArrayList<>();
                                for (FriendRequest fr : pending) {
                                    froms.add(fr.getFromUser());
                                }
                                payload = String.join(",", froms);
                            }
                            out.println("FRIEND_PENDING_LIST:" + payload);
                        } catch (Exception ignore) {
                            out.println("FRIEND_PENDING_LIST:");
                        }
                    } else if (message.startsWith("FRIEND_PENDING_DECISION:")) { // 客户端提交处理结果
                        String[] ps = message.substring(24).split(":"); // fromUser:toUser:YES|NO
                        if (ps.length >= 3) {
                            String fromUser = ps[0];
                            String toUser = ps[1];
                            boolean accepted = "YES".equalsIgnoreCase(ps[2]);
                            boolean ok = com.nan.dao.Impl.FriendDAOImpl.processFriendRequest(fromUser, toUser, accepted);
                            if (ok) {
                                if (accepted) {
                                    PrintWriter f = clientWriters.get(fromUser);
                                    PrintWriter t = clientWriters.get(toUser);
                                    if (f != null) f.println("FRIEND_UPDATED");
                                    if (t != null) t.println("FRIEND_UPDATED");
                                }
                                // 返回最新待处理列表，便于客户端更新数量
                                try {
                                    java.util.List<FriendRequest> pending = new FriendDAOImpl().getPendingRequests(toUser);
                                    String payload = (pending == null || pending.isEmpty()) ? "" : String.join(",", pending.stream().map(FriendRequest::getFromUser).toArray(String[]::new));
                                    out.println("FRIEND_PENDING_LIST:" + payload);
                                } catch (Exception ignore) {
                                    out.println("FRIEND_PENDING_LIST:");
                                }
                            }
                        }
                    } else if (message.startsWith("FRIEND_DELETE:")) { // 双向删除好友
                        String[] ps = message.substring(14).split(":"); // user:friend
                        if (ps.length >= 2) {
                            String user = ps[0];
                            String friend = ps[1];
                            System.out.println("收到好友删除请求: user=" + user + ", friend=" + friend);
                            boolean beforeAreFriends = com.nan.dao.Impl.FriendDAOImpl.areFriends(user, friend);
                            System.out.println("删除前是否好友: " + beforeAreFriends);
                            if (com.nan.dao.Impl.FriendDAOImpl.deleteFriendship(user, friend)) {
                                // 通知双方刷新好友列表
                                PrintWriter u = clientWriters.get(user);
                                PrintWriter f = clientWriters.get(friend);
                                if (u != null) u.println("FRIEND_UPDATED");
                                if (f != null) f.println("FRIEND_UPDATED");
                                if (u != null) u.println("SYSTEM:已删除与 " + friend + " 的好友关系");
                                if (f != null) f.println("SYSTEM:对方已删除与你的好友关系");
                                // 也广播一次用户列表，保证 UI 同步
                                broadcastUserList();
                                boolean afterAreFriends = com.nan.dao.Impl.FriendDAOImpl.areFriends(user, friend);
                                System.out.println("删除后是否好友: " + afterAreFriends);
                            } else {
                                PrintWriter u = clientWriters.get(user);
                                if (u != null) u.println("SYSTEM:删除好友失败，请稍后重试");
                                System.out.println("删除好友数据库操作返回失败，未删除任何行");
                            }
                        }
					} else if(message.startsWith("CLEAR_GROUP_HISTORY:")){ // 处理清除群聊历史记录请求
                        String requestingUser = message.substring(20); // 提取请求用户名
                        // 使用DAO标记群聊消息删除
                        if(messageDAO.markGroupMessagesDeletedByUser(requestingUser)){ // 调用DAO标记删除
                            System.out.println("用户 " + requestingUser + " 清除了群聊历史记录"); // 输出操作日志

                            // 通知请求用户清空显示
                            out.println("CLEAR_GROUP_DISPLAY"); // 发送清空显示命令
                        } else { // 如果操作失败
                            out.println("SYSTEM:清除群聊记录失败,请重试"); // 发送失败消息
                        }

                    } else if(message.equals("PURGE_GROUP_DB")){ // 新增：处理物理删除群聊表请求
                        int deleted = messageDAO.purgeAllGroupMessages(); // 调用DAO物理删除群聊表全部数据
                        System.out.println("管理员请求物理删除群聊消息，删除行数: " + deleted); // 输出日志
                        // 删除后可选：通知发起方清空显示
                        out.println("CLEAR_GROUP_DISPLAY"); // 统一清空本地显示

                    } else if(message.startsWith("CLEAR_PRIVATE_HISTORY:")){ // 处理清除私聊历史记录请求
                        String[] parts = message.substring(22).split(":"); // 分割消息
                        if(parts.length == 2){ // 确保分割成功
                            String requestingUser = parts[0]; // 获取请求用户名
                            String targetUser = parts[1]; // 获取目标用户名
                            // 使用DAO标记私聊消息删除
                            if(messageDAO.markPrivateMessagesDeletedByUser(requestingUser, targetUser)){ // 调用DAO标记删除
                                System.out.println("用户 " + requestingUser + " 清除了与" + targetUser + " 的私聊记录"); // 输出操作日志
                                // 通知请求用户清空对应私聊窗口显示
                                out.println("CLEAR_PRIVATE_DISPLAY:" + targetUser); // 发送清空显示命令
                                // 双方都删除后尝试物理清理（按两人范围与全表补充清理）
                                try {
                                    int purged = messageDAO.purgeFullyDeletedPrivateMessagesBetween(requestingUser, targetUser);
                                    int purgedAll = messageDAO.purgeAllFullyDeletedPrivateMessages();
                                    if (purged + purgedAll > 0) {
                                        System.out.println("已物理删除双方都删除的记录: 本对话=" + purged + ", 全表补充=" + purgedAll);
                                    }
                                    // 若双方均已标记删除，则提示双方“完全清除”用于进入抑制模式
                                    boolean requesterCleared = true; // 发起方本次已清除
                                    boolean counterpartCleared = messageDAO.hasDeletedAllPrivateMessages(targetUser, requestingUser); // 检查对方是否也清除
                                    if (requesterCleared && counterpartCleared) { // 若双方都清除
                                        PrintWriter requesterWriter = clientWriters.get(requestingUser); // 发起方写入器
                                        PrintWriter counterpartWriter = clientWriters.get(targetUser); // 对方写入器
                                        if (requesterWriter != null) requesterWriter.println("PAIR_FULLY_CLEARED:" + targetUser); // 通知发起方进入抑制
                                        if (counterpartWriter != null) counterpartWriter.println("PAIR_FULLY_CLEARED:" + requestingUser); // 通知对方进入抑制
                                    }
                                } catch (Exception ignore) {}
                            } else { // 如果操作失败
                                out.println("SYSTEM:清除私聊记录失败,请重试"); // 发送失败消息
                            }
                        }

                    } else if(message.startsWith("MARK_PRIVATE_READ")){
                        String[] parts = message.substring(18).split(":");
                        if(parts.length == 2){
                            String reader = parts[0];
                            String sender = parts[1];
                            // 标记该用户已读取自sender的私聊消息
                            messageDAO.markPrivateMessagesAsRead(reader, sender);
                            System.out.println("用户 " + reader + " 已读取来自 " + sender + " 的私聊消息");
                            // 打开窗口/已读后尝试执行清理（双方范围 + 全表兜底）
                            try {
                                int purgedPair = messageDAO.purgeFullyDeletedPrivateMessagesBetween(reader, sender);
                                int purgedAll = messageDAO.purgeAllFullyDeletedPrivateMessages();
                                if (purgedPair + purgedAll > 0) {
                                    System.out.println("已读后清理：对话删除=" + purgedPair + ", 全表补充=" + purgedAll);
                                }
                            } catch (Exception ignore) {}
                        }
                    }




                    else if (message.equals("exit")) { // 处理退出命令
                        break; // 退出循环
                    } // if-else if链结束
                } // while循环结束
            } catch (IOException e) { // 捕获IO异常
                System.err.println("客户端处理错误: " + e.getMessage()); // 输出错误信息到标准错误流
                e.printStackTrace(); // 打印异常堆栈跟踪
            } finally { // finally块开始
                try { // try块开始
                    socket.close(); // 关闭套接字
                } catch (IOException e) { // 捕获IO异常
                    e.printStackTrace(); // 打印异常堆栈跟踪
                } // try-catch块结束

                // 移除客户端
                if (userName != null) { // 检查用户名是否不为空
                    clientWriters.remove(userName); // 从客户端写入器映射中移除
                    userNames.values().remove(userName); // 从用户名映射中移除
                    broadcast("SYSTEM:用户 " + userName + " 离开了聊天室"); // 广播用户离开消息
                    broadcastUserList(); // 广播用户列表更新
                } // if语句结束
            } // try-catch-finally块结束
        } // run方法结束

        /**
         * 广播消息给所有客户端方法
         * @param message 要广播的消息
         */
        private void broadcast(String message) { // broadcast方法开始
            for (PrintWriter writer : clientWriters.values()) { // 遍历所有客户端写入器
                writer.println(message); // 发送消息
            } // for循环结束
        } // broadcast方法结束

        /**
         * 发送私聊消息方法
         * @param fromUser 发送者
         * @param toUser 接收者
         * @param message 消息内容
         */
        private void sendPrivateMessage(String fromUser, String toUser, String message) { // sendPrivateMessage方法开始
            PrintWriter targetWriter = clientWriters.get(toUser); // 获取目标用户的写入器
            if (targetWriter != null) { // 检查目标用户是否在线
                targetWriter.println("PRIVATE:" + fromUser + ":" + toUser + ":" + message); // 发送私聊消息给在线用户
            } else { // 如果目标用户离线
                System.out.println("用户 " + toUser + " 离线，消息已存储到数据库"); // 输出日志信息，消息已在前面保存到数据库
            } // if-else语句结束
        } // sendPrivateMessage方法结束

        /**
         * 广播用户列表更新方法
         */
        private void broadcastUserList() { // broadcastUserList方法开始
            String userList = "USERLIST:" + String.join(",", clientWriters.keySet()); // 构建用户列表消息
            broadcast(userList); // 广播用户列表
        } // broadcastUserList方法结束
    } // ClientHandler内部类结束
} // ChatServer2类结束