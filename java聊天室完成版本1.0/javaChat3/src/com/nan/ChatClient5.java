package com.nan; // 定义包名为com.nan

import com.nan.dao.Impl.FriendDAOImpl; // 导入好友DAO实现类，用于处理好友相关数据库操作
import com.nan.dao.Impl.MessageDAOImpl;

import javax.swing.*; // 导入Swing组件包，用于构建图形用户界面
import javax.swing.border.LineBorder; // 导入边框类，用于设置组件边框样式
import java.awt.*; // 导入AWT组件包，用于基本的图形用户界面设计
import java.awt.event.*; // 导入事件处理包，用于处理各种用户事件
import java.io.BufferedReader; // 导入缓冲读取器，用于高效读取文本数据
import java.io.IOException; // 导入IO异常类，用于处理输入输出异常
import java.io.InputStreamReader; // 导入输入流读取器，用于读取字节流并转换为字符流
import java.io.PrintWriter; // 导入打印写入器，用于向输出流写入格式化数据
import java.net.Socket; // 导入Socket类，用于建立网络连接
import java.net.UnknownHostException;
import java.util.ArrayList; // 导入ArrayList类，用于创建动态数组
import java.util.HashMap; // 导入HashMap类，用于存储键值对数据
import java.util.Map; // 导入Map接口，定义映射关系的基本操作
import java.util.List; // 导入List接口，定义列表的基本操作
import java.util.Set; // 导入Set接口，定义集合的基本操作
import java.util.HashSet; // 导入HashSet类，实现基于哈希表的集合

import static javax.swing.BorderFactory.createLineBorder; // 静态导入创建线边框的方法

/**
 * 聊天客户端主类，继承自JFrame，实现图形用户界面
 */
public class ChatClient5 extends JFrame { // 定义ChatClient4类，继承JFrame


    // 认证相关变量
    private String serverAddress; // 声明服务器地址变量
    private String password; // 声明密码变量
    private boolean isLoginOperation; // 声明操作类型变量(true = 登录, false = 注册)
    // username在下面有定义
    private String lastAuthErrorCode; // 新增：记录最近一次认证错误代码（用于控制注册失败后的返回逻辑）


    // 网络连接相关变量
    private Socket socket; // 声明Socket变量，用于与服务器建立网络连接
    private BufferedReader in; // 声明输入流变量，用于从服务器接收数据
    private PrintWriter out; // 声明输出流变量，用于向服务器发送数据

    // UI组件变量
    private JTextArea chatArea; // 声明文本区域变量，用于显示聊天消息
    private JTextField messageField; // 声明文本字段变量，用于输入聊天消息
    private JButton sendButton; // 声明按钮变量，用于发送消息
    private JList<String> userList; // 声明列表组件变量，显示在线用户列表
    private DefaultListModel<String> userListModel; // 声明列表模型变量，管理用户列表数据

    // 私聊相关按钮
    private JButton sendPrivateButton; // 声明按钮变量，用于发起私聊
    private JButton receivePrivateButton; // 声明按钮变量，用于接收私聊消息

    // 界面控制按钮
    private JButton groupChatButton; // 声明按钮变量，用于切换到群聊界面
    private JButton userListButton; // 声明按钮变量，用于切换到用户列表界面
    private JButton friendTabButton; // 新增：好友列表按钮
    private JButton pendingFriendButton; // 新增：待处理好友请求按钮（顶部提示离线好友请求）

    // 用户信息变量
    private String username; // 声明字符串变量，存储当前用户名

    // 私聊管理相关变量
    private Map<String, PrivateChatInvitation> pendingPrivateChats; // 声明映射变量，存储待处理的私聊邀请
    private Map<String, PrivateChatWindow> privateChatWindows; // 声明映射变量，存储已打开的私聊窗口

    // 界面控制相关变量
    private JPanel mainContentPanel; // 声明面板变量，作为主内容容器
    private JScrollPane chatScrollPane; // 声明滚动面板变量，包装聊天区域
    private JScrollPane userListScrollPane; // 声明滚动面板变量，包装用户列表
    private JPanel bottomPanel; // 声明面板变量，作为底部容器
    private JPanel inputPanel; // 声明面板变量，包含输入组件

    // 私聊按钮闪烁相关变量
    private boolean isPrivateButtonFlashing = false; // 声明布尔变量，标识按钮是否正在闪烁
    private Timer flashTimer; // 声明定时器变量，控制闪烁效果
    private List<String> unreadPrivateSenders = new ArrayList<>(); // 创建列表变量，存储未读私聊发送者
    private Map<String, Integer> unreadPrivateCounts = new HashMap<>(); // 各发送者未读计数
    private java.util.Set<String> suppressNotifySenders = new java.util.HashSet<>(); // 新增：在双方清除后暂时不提示的发送者集合

    // 好友功能相关成员变量
    private JList<String> friendList; // 声明列表组件变量，显示好友列表
    private DefaultListModel<String> friendListModel; // 声明列表模型变量，管理好友列表数据
    private JScrollPane friendListScrollPane; // 声明滚动面板变量，包装好友列表
    private JButton addFriendButton; // 声明按钮变量，用于添加好友
	private JButton addSpecificFriendButton; // 新增按钮：添加指定好友
    private List<String> onlineUsers = new ArrayList<>(); // 创建列表变量，存储在线用户
    // 好友列表短时自动刷新定时器
    private Timer friendRefreshBurstTimer;
    // 待处理好友请求闪烁
    private Timer pendingFriendFlashTimer; // 顶部“新好友”按钮闪烁定时器
    private int pendingFriendRequestCount = 0;
    private boolean pendingListRequestedByUser = false; // 新增：标记最近一次待处理列表请求是否由用户主动触发
    private boolean pendingListAutoRefreshAfterDecision = false; // 新增：标记是否为处理结果后的服务端自动返回用于刷新

    // 窗口尺寸常量
    private static final int NARROW_WIDTH = 330; // 定义常量，窄窗口宽度为300像素
    private static final int WIDE_WIDTH = 800; // 定义常量，宽窗口宽度为950像素
    private static final int WINDOW_HEIGHT = 600; // 定义常量，窗口高度为600像素

    /**
     * 客户端构造函数
     */
    public ChatClient5() { // 构造函数开始



        privateChatWindows = new HashMap<>(); // 初始化私聊窗口映射为空HashMap
        pendingPrivateChats = new HashMap<>(); // 初始化待处理私聊映射为空HashMap
        unreadPrivateSenders = new ArrayList<>(); // 初始化未读私聊发送者列表为空ArrayList
        unreadPrivateCounts = new HashMap<>(); // 初始化未读计数

        setTitle("Chat Client 聊天客户端"); // 设置窗口标题为"Chat Client 聊天客户端"
        setSize(NARROW_WIDTH, WINDOW_HEIGHT); // 设置窗口初始大小为窄窗口
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 设置关闭操退出程序
        setLocationRelativeTo(null); // 设置窗口居中显示

        // 先进行用户认证(登录或注册)
        if(!authenticateUser()){ // 调用用户认证方法
            System.exit(0); // 如果用户取消或认证失败, 直接退出程序
        }

        initializeUI(); // 调用初始化用户界面方法（此处不立即显示窗口，待连接成功后再显示）

        // 新增：将连接与认证放入循环，当注册时遇到“用户名已存在”则返回注册界面重试
        while (true) { // 循环直到连接并完成握手成功或用户放弃
            if (connectToServer()) { // 尝试连接服务器并完成握手
                break; // 成功则跳出循环
            } else { // 连接或认证失败
                if ("REGISTER_USERNAME_EXISTS".equals(lastAuthErrorCode)) { // 如果是注册阶段用户名已存在
                    setVisible(false); // 直接隐藏主窗口，避免背景界面干扰
                    if (!showAuthSwitcherDialogStartRegister()) { // 使用与首次一致的注册界面（同一切换对话框，初始为注册卡片）
                        System.exit(0); // 用户取消则退出
                    } // 成功填写则继续下一轮循环连接
                    lastAuthErrorCode = null; // 重置错误代码，避免误判
                } else if ("LOGIN_BAD_CREDENTIALS".equals(lastAuthErrorCode)) { // 如果是登录时用户名或密码错误
                    setVisible(false); // 隐藏主窗口，回到登录界面重新输入
                    if (!authenticateUser()) { // 再次弹出登录/注册切换对话框，默认显示登录；若用户关闭
                        System.exit(0); // 用户取消则退出
                    } // 成功填写则继续下一轮循环连接
                    lastAuthErrorCode = null; // 重置错误代码
                } else { // 非用户名已存在的错误
                    JOptionPane.showMessageDialog(this, "无法连接到服务器", "错误", JOptionPane.ERROR_MESSAGE); // 显示通用错误
            System.exit(0); // 退出程序
                }
            }
        }
        setVisible(true); // 连接与握手成功后再显示主窗口，避免注册失败时界面停留在后台
        startMessageReader(); // 启动消息读取线程

        updateReceiveButtonText(); // 更新接收私聊按钮文本

        // 登录后检查待处理好友请求（离线期间的请求）
        checkPendingFriendRequests(); // 先立即检查一次，确保立刻更新
        SwingUtilities.invokeLater(this::checkPendingFriendRequests); // 再在EDT中检查一次，确保UI状态正确
    } // 构造函数结束


    /**
     * 用户认证方法(登录或注册)
     * @return 认证成功返回true, 否则返回false
     */
    private boolean authenticateUser(){ // authenticateUser方法开始：单一对话框内切换登录/注册，保持位置不变
        return showAuthSwitcherDialog(); // 调用统一的认证对话框方法并返回结果
    } // authenticateUser方法结束

    // 新增：单一对话框支持在原位置切换显示登录/注册界面
    private boolean showAuthSwitcherDialog(){ // 定义认证切换对话框方法
        final JDialog dialog = new JDialog(this, "用户登录", true); // 创建模态对话框，初始标题“用户登录”
        dialog.setLayout(new BorderLayout(10,10)); // 设置对话框布局为边界布局并留出10像素间距

        final JPanel cards = new JPanel(new CardLayout()); // 创建卡片面板，用于在登录/注册界面之间切换

        // 登录表单组件
        JPanel loginForm = new JPanel(new GridLayout(3,2,5,5)); // 登录表单面板，3行2列，间距5
        JTextField loginServerField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 登录表单：服务器地址输入框
        JTextField loginUserField = new JTextField(this.username == null ? "" : this.username); // 登录表单：用户名输入框
        JPasswordField loginPassField = new JPasswordField(); // 登录表单：密码输入框
        loginForm.add(new JLabel("服务器地址:")); // 登录表单：标签 服务器地址
        loginForm.add(loginServerField); // 登录表单：输入 服务器地址
        loginForm.add(new JLabel("用户名:")); // 登录表单：标签 用户名
        loginForm.add(loginUserField); // 登录表单：输入 用户名
        loginForm.add(new JLabel("密码:")); // 登录表单：标签 密码
        loginForm.add(loginPassField); // 登录表单：输入 密码

        // 注册表单组件
        JPanel registerForm = new JPanel(new GridLayout(3,2,5,5)); // 注册表单面板，3行2列，间距5
        JTextField regServerField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 注册表单：服务器地址输入框
        JTextField regUserField = new JTextField(this.username == null ? "" : this.username); // 注册表单：用户名输入框
        JPasswordField regPassField = new JPasswordField(); // 注册表单：密码输入框
        registerForm.add(new JLabel("服务器地址:")); // 注册表单：标签 服务器地址
        registerForm.add(regServerField); // 注册表单：输入 服务器地址
        registerForm.add(new JLabel("用户名:")); // 注册表单：标签 用户名
        registerForm.add(regUserField); // 注册表单：输入 用户名
        registerForm.add(new JLabel("密码:")); // 注册表单：标签 密码
        registerForm.add(regPassField); // 注册表单：输入 密码

        cards.add(loginForm, "login"); // 将登录表单加入卡片面板并命名为login
        cards.add(registerForm, "register"); // 将注册表单加入卡片面板并命名为register

        dialog.add(cards, BorderLayout.CENTER); // 将卡片面板放入对话框中心区域

        // 底部按钮区域：左=主按钮(登录/注册)，中=取消，右=切换按钮(注册用户/返回登录)
        JPanel buttons = new JPanel(new BorderLayout(5,0)); // 底部按钮采用边界布局，左右分布
        JButton primaryBtn = new JButton("登录"); // 初始主按钮为“登录”
        JButton switchBtn = new JButton("注册用户"); // 初始切换按钮为“注册用户”

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // 左侧面板用于承载主按钮
        leftPanel.add(primaryBtn); // 左侧添加主按钮
        // 取消按钮已按需求移除，不再提供中间面板 // 去掉取消按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 右侧面板用于承载切换按钮
        rightPanel.add(switchBtn); // 右侧添加切换按钮

        buttons.add(leftPanel, BorderLayout.WEST); // 将左侧面板放置在底部区域左侧
        // 中间面板不再添加到底部区域 // 仅保留左右按钮
        buttons.add(rightPanel, BorderLayout.EAST); // 将右侧面板放置在底部区域右侧

        dialog.add(buttons, BorderLayout.SOUTH); // 将按钮区域加入对话框底部

        final boolean[] isLoginMode = new boolean[]{true}; // 使用数组保存当前是否为登录模式，初始为true
        final int[] result = new int[]{0}; // 使用数组保存用户操作结果：1=提交成功，0=未提交（用户关闭窗口）

        // 主按钮事件：根据当前模式读取对应表单并校验
        primaryBtn.addActionListener(e -> { // 添加主按钮点击事件
            if(isLoginMode[0]){ // 如果当前为登录模式
                String srv = loginServerField.getText().trim(); // 读取登录表单中的服务器地址
                String usr = loginUserField.getText().trim(); // 读取登录表单中的用户名
                String pwd = new String(loginPassField.getPassword()).trim(); // 读取登录表单中的密码
                if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 检查是否有空
                    JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                    return; // 不中断对话框，等待用户继续输入
                }
                serverAddress = srv; // 保存服务器地址到成员变量
                username = usr; // 保存用户名到成员变量
                password = pwd; // 保存密码到成员变量
                isLoginOperation = true; // 设置当前操作为登录
                result[0] = 1; // 记录结果为提交
                dialog.dispose(); // 关闭对话框
            } else { // 如果当前为注册模式
                String srv = regServerField.getText().trim(); // 读取注册表单中的服务器地址
                String usr = regUserField.getText().trim(); // 读取注册表单中的用户名
                String pwd = new String(regPassField.getPassword()).trim(); // 读取注册表单中的密码
                if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 检查是否有空
                    JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                    return; // 不中断对话框，等待用户继续输入
                }
                // 新增：注册时禁止用户名与密码包含空格或任意空白字符
                if (usr.matches(".*\\s+.*") || pwd.matches(".*\\s+.*")) { // 使用正则匹配任意空白字符
                    JOptionPane.showMessageDialog(dialog, "用户名和密码不能包含空格", "错误", JOptionPane.ERROR_MESSAGE); // 提示错误
                    return; // 阻止提交
                }
                serverAddress = srv; // 保存服务器地址到成员变量
                username = usr; // 保存用户名到成员变量
                password = pwd; // 保存密码到成员变量
                isLoginOperation = false; // 设置当前操作为注册
                result[0] = 1; // 记录结果为提交
                dialog.dispose(); // 关闭对话框
            }
        }); // 主按钮事件结束

        // 取消按钮已移除，用户可通过窗口右上角关闭 // 保留默认关闭行为

        // 切换按钮事件：切换卡片且不改变对话框位置
        switchBtn.addActionListener(e -> { // 添加切换按钮点击事件
            CardLayout cl = (CardLayout) cards.getLayout(); // 取得卡片布局对象
            if(isLoginMode[0]){ // 如果当前为登录模式
                // 将登录表单的内容预填到注册表单，便于复用输入
                regServerField.setText(loginServerField.getText()); // 复制服务器地址到注册表单
                regUserField.setText(loginUserField.getText()); // 复制用户名到注册表单
                regPassField.setText(new String(loginPassField.getPassword())); // 复制密码到注册表单
                cl.show(cards, "register"); // 显示注册卡片
                isLoginMode[0] = false; // 切换状态为注册
                dialog.setTitle("用户注册"); // 更新对话框标题
                primaryBtn.setText("注册"); // 主按钮改为“注册”
                switchBtn.setText("返回登录"); // 切换按钮改为“返回登录”
            } else { // 如果当前为注册模式
                // 将注册表单的内容预填到登录表单，便于复用输入
                loginServerField.setText(regServerField.getText()); // 复制服务器地址到登录表单
                loginUserField.setText(regUserField.getText()); // 复制用户名到登录表单
                loginPassField.setText(new String(regPassField.getPassword())); // 复制密码到登录表单
                cl.show(cards, "login"); // 显示登录卡片
                isLoginMode[0] = true; // 切换状态为登录
                dialog.setTitle("用户登录"); // 更新对话框标题
                primaryBtn.setText("登录"); // 主按钮改为“登录”
                switchBtn.setText("注册用户"); // 切换按钮改为“注册用户”
            }
        }); // 切换按钮事件结束

        dialog.pack(); // 对话框按内容自适应大小
        dialog.setLocationRelativeTo(this); // 对话框相对主窗口居中（首次显示）
        dialog.setResizable(false); // 禁止调整对话框大小
        dialog.setVisible(true); // 显示模态对话框（切换过程中不销毁，不改变位置）

        return result[0] == 1; // 返回是否提交成功
    } // showAuthSwitcherDialog方法结束

    // 显示登录对话框：返回1=提交登录，2=跳转注册，0=取消
    private int showLoginDialog(){ // 定义登录对话框方法
        final JDialog dialog = new JDialog(this, "用户登录", true); // 创建模态对话框
        dialog.setLayout(new BorderLayout(10,10)); // 设置布局和间距
        JPanel form = new JPanel(new GridLayout(3,2,5,5)); // 表单面板3行2列
        JTextField serverField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 服务器地址输入框
        JTextField userField = new JTextField(this.username == null ? "" : this.username); // 用户名输入框
        JPasswordField passField = new JPasswordField(); // 密码输入框
        form.add(new JLabel("服务器地址:")); // 标签：服务器地址
        form.add(serverField); // 输入：服务器地址
        form.add(new JLabel("用户名:")); // 标签：用户名
        form.add(userField); // 输入：用户名
        form.add(new JLabel("密码:")); // 标签：密码
        form.add(passField); // 输入：密码
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 按钮面板右对齐
        JButton loginBtn = new JButton("登录"); // 登录按钮
        JButton toRegisterBtn = new JButton("注册用户"); // 跳转注册按钮
        JButton cancelBtn = new JButton("取消"); // 取消按钮
        buttons.add(toRegisterBtn); // 添加跳转注册按钮
        buttons.add(cancelBtn); // 添加取消按钮
        buttons.add(loginBtn); // 添加登录按钮
        dialog.add(form, BorderLayout.CENTER); // 添加表单到中部
        dialog.add(buttons, BorderLayout.SOUTH); // 添加按钮到底部
        final int[] result = new int[]{0}; // 结果码数组，默认0取消
        loginBtn.addActionListener(e -> { // 登录按钮点击事件
            String srv = serverField.getText().trim(); // 读取服务器地址
            String usr = userField.getText().trim(); // 读取用户名
            String pwd = new String(passField.getPassword()).trim(); // 读取密码
            if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 校验非空
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 提示错误
                return; // 返回等待继续输入
            }
            this.serverAddress = srv; // 保存服务器地址
            this.username = usr; // 保存用户名
            this.password = pwd; // 保存密码
            result[0] = 1; // 置结果为提交登录
            dialog.dispose(); // 关闭对话框
        }); // 登录事件结束
        toRegisterBtn.addActionListener(e -> { // 跳转注册按钮事件
            result[0] = 2; // 置结果为跳转注册
            dialog.dispose(); // 关闭对话框
        }); // 跳转事件结束
        cancelBtn.addActionListener(e -> { // 取消按钮事件
            result[0] = 0; // 置结果为取消
            dialog.dispose(); // 关闭对话框
        }); // 取消事件结束
        dialog.pack(); // 自适应大小
        dialog.setLocationRelativeTo(this); // 居中显示
        dialog.setResizable(false); // 禁止调整大小
        dialog.setVisible(true); // 显示为模态
        return result[0]; // 返回结果码
    } // showLoginDialog方法结束

    // 显示注册对话框：返回1=提交注册，2=返回登录，0=取消
    private int showRegisterDialog(){ // 定义注册对话框方法
        final JDialog dialog = new JDialog(this, "用户注册", true); // 创建模态对话框
        dialog.setLayout(new BorderLayout(10,10)); // 设置布局和间距
        JPanel form = new JPanel(new GridLayout(3,2,5,5)); // 表单面板3行2列
        JTextField serverField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 服务器地址输入框
        JTextField userField = new JTextField(this.username == null ? "" : this.username); // 用户名输入框
        JPasswordField passField = new JPasswordField(); // 密码输入框
        form.add(new JLabel("服务器地址:")); // 标签：服务器地址
        form.add(serverField); // 输入：服务器地址
        form.add(new JLabel("用户名:")); // 标签：用户名
        form.add(userField); // 输入：用户名
        form.add(new JLabel("密码:")); // 标签：密码
        form.add(passField); // 输入：密码
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 按钮面板右对齐
        JButton backBtn = new JButton("返回登录"); // 返回登录按钮
        JButton cancelBtn = new JButton("取消"); // 取消按钮
        JButton registerBtn = new JButton("注册"); // 注册按钮
        buttons.add(backBtn); // 添加返回登录按钮
        buttons.add(cancelBtn); // 添加取消按钮
        buttons.add(registerBtn); // 添加注册按钮
        dialog.add(form, BorderLayout.CENTER); // 添加表单到中部
        dialog.add(buttons, BorderLayout.SOUTH); // 添加按钮到底部
        final int[] result = new int[]{0}; // 结果码数组，默认0取消
        registerBtn.addActionListener(e -> { // 注册按钮点击事件
            String srv = serverField.getText().trim(); // 读取服务器地址
            String usr = userField.getText().trim(); // 读取用户名
            String pwd = new String(passField.getPassword()).trim(); // 读取密码
            if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 校验非空
                JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 提示错误
                return; // 返回等待继续输入
            }
            this.serverAddress = srv; // 保存服务器地址
            this.username = usr; // 保存用户名
            this.password = pwd; // 保存密码
            result[0] = 1; // 置结果为提交注册
            dialog.dispose(); // 关闭对话框
        }); // 注册事件结束
        backBtn.addActionListener(e -> { // 返回登录按钮事件
            result[0] = 2; // 置结果为返回登录
            dialog.dispose(); // 关闭对话框
        }); // 返回登录事件结束
        cancelBtn.addActionListener(e -> { // 取消按钮事件
            result[0] = 0; // 置结果为取消
            dialog.dispose(); // 关闭对话框
        }); // 取消事件结束
        dialog.pack(); // 自适应大小
        dialog.setLocationRelativeTo(this); // 居中显示
        dialog.setResizable(false); // 禁止调整大小
        dialog.setVisible(true); // 显示为模态
        return result[0]; // 返回结果码
    } // showRegisterDialog方法结束


    /**
     * 连接到服务器方法（修改版）
     * @return 连接成功返回true, 否则返回false
     */
    private boolean connectToServer() { // connectToServer方法开始（连接并完成认证与用户名握手，使服务器标记在线）
        try { // try块开始，捕获可能发生的异常
            socket = new Socket(serverAddress, 8888); // 创建Socket连接指定服务器和端口
            in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // 初始化输入流（读取服务器消息）
            out = new PrintWriter(socket.getOutputStream(), true); // 初始化输出流（自动刷新，发送客户端命令）

            String serverMessage = in.readLine(); // 读取服务器发送的第一条消息（期望为AUTH_REQUEST）
            if ("AUTH_REQUEST".equals(serverMessage)) { // 检查服务器是否要求认证
                if (isLoginOperation) { // 如果是登录操作
                    out.println("LOGIN:" + username + ":" + password); // 发送登录信息（格式：LOGIN:用户名:密码）
                } else { // 如果是注册操作
                    out.println("REGISTER:" + username + ":" + password); // 发送注册信息（格式：REGISTER:用户名:密码）
                } // if-else语句结束

                String authResponse = in.readLine(); // 读取服务器认证响应（LOGIN_SUCCESS/REGISTER_SUCCESS 或失败原因）

                if ((isLoginOperation && "LOGIN_SUCCESS".equals(authResponse)) || // 登录成功
                        (!isLoginOperation && "REGISTER_SUCCESS".equals(authResponse))) { // 或注册成功
                    if(!isLoginOperation){ // 如果是注册成功
                        JOptionPane.showMessageDialog(this, "注册成功", "提示", JOptionPane.INFORMATION_MESSAGE); // 弹出“注册成功”提示
                    } // 结束注册成功提示
                    setTitle("聊天室 - " + username); // 更新窗口标题显示用户名

                    String nextLine = in.readLine(); // 读取认证后的下一条服务器消息（期望为USERNAME_REQUEST）
                    if ("USERNAME_REQUEST".equals(nextLine)) { // 如果服务器请求用户名
                        out.println(username); // 发送用户名，完成握手，便于服务器登记为在线
                        String userCheckResponse = in.readLine(); // 读取用户名检查结果（USERNAME_ACCEPTED/USERNAME_EXISTS）
                        if ("USERNAME_ACCEPTED".equals(userCheckResponse)) { // 用户名被接受
                            return true; // 返回连接成功（此时服务器已登记在线并会广播USERLIST）
                        } else if ("USERNAME_EXISTS".equals(userCheckResponse)) { // 用户名已存在（表示该账号已在线）
                            JOptionPane.showMessageDialog(this, "该用户已在线", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                        return false; // 返回连接失败
                        } else { // 其它未知响应（协议异常）
                            JOptionPane.showMessageDialog(this, "服务器返回未知的用户名校验响应", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                            return false; // 返回连接失败
                        }
                    } else if ("USERNAME_ACCEPTED".equals(nextLine)) { // 兼容直接返回接受（极少数情况下）
                        return true; // 直接认为连接成功
                    } else if ("USERNAME_EXISTS".equals(nextLine)) { // 兼容直接返回已存在
                        JOptionPane.showMessageDialog(this, "该用户已在线", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                        return false; // 返回连接失败
                    } else { // 未按预期的握手流程返回
                        JOptionPane.showMessageDialog(this, "服务器握手流程异常", "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                        return false; // 返回连接失败
                    }
                } else { // 如果认证失败
                    // 新增：针对注册失败且用户名已存在的特殊处理，返回注册界面
                    if (!isLoginOperation && authResponse != null && authResponse.startsWith("REGISTER_FAILED:")) { // 注册失败分支
                        String err = authResponse.substring("REGISTER_FAILED:".length()); // 提取失败原因
                        if ("用户名已存在".equals(err)) { // 判断是否为“用户名已存在”
                            JOptionPane.showMessageDialog(this, err, "错误", JOptionPane.ERROR_MESSAGE); // 弹出具体错误
                            lastAuthErrorCode = "REGISTER_USERNAME_EXISTS"; // 记录特定错误代码
                            safeClose(); // 主动关闭本次连接资源
                            return false; // 返回失败以触发外层重试
                        }
                    }
                    // 新增：针对登录失败“用户名或密码错误”的处理，返回登录界面
                    if (isLoginOperation && authResponse != null && authResponse.startsWith("LOGIN_FAILED:")) { // 登录失败分支
                        String err = authResponse.substring("LOGIN_FAILED:".length()); // 提取失败原因
                        JOptionPane.showMessageDialog(this, err, "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                        lastAuthErrorCode = "LOGIN_BAD_CREDENTIALS"; // 记录登录失败错误代码
                        safeClose(); // 关闭本次socket/IO资源
                        return false; // 返回失败以触发外层循环回到登录
                    }
                    String errorMsg = authResponse != null && authResponse.contains(":") ? // 若带错误原因
                            authResponse.substring(authResponse.indexOf(":") + 1) : "认证失败"; // 提取错误提示
                    JOptionPane.showMessageDialog(this, errorMsg, "错误", JOptionPane.ERROR_MESSAGE); // 弹出错误提示
                    lastAuthErrorCode = null; // 重置错误代码
                    return false; // 返回连接失败
                } // if-else语句结束
            } // if语句结束（未收到AUTH_REQUEST将直接返回true，保持兼容）

            return true; // 返回连接成功（兼容情况）

        } catch (IOException e) { // 捕获IO异常
            System.out.println("连接错误: " + e.getMessage()); // 在控制台输出错误信息
            e.printStackTrace(); // 打印异常堆栈
            return false; // 返回连接失败
        } // try-catch块结束
    } // connectToServer方法结束

    // 新增：安全关闭当前socket与IO资源，供注册失败重试时调用
    private void safeClose() { // 定义安全关闭方法
        try { // 捕获潜在异常
            if (out != null) { // 若输出流存在
                out.close(); // 关闭输出流
            }
        } catch (Exception ignore) { // 忽略异常
        }
        try { // 捕获潜在异常
            if (in != null) { // 若输入流存在
                in.close(); // 关闭输入流
            }
        } catch (Exception ignore) { // 忽略异常
        }
        try { // 捕获潜在异常
            if (socket != null && !socket.isClosed()) { // 若socket存在且未关闭
                socket.close(); // 关闭socket
            }
        } catch (Exception ignore) { // 忽略异常
        }
        out = null; // 清空输出流引用
        in = null; // 清空输入流引用
        socket = null; // 清空socket引用
    }

    // 新增：以注册卡片为初始界面的统一切换对话框（保证与首次注册界面一致）
    private boolean showAuthSwitcherDialogStartRegister(){ // 定义启动在注册界面的切换对话框方法
        final JDialog dialog = new JDialog(this, "用户注册", true); // 创建模态对话框，初始标题“用户注册”
        dialog.setLayout(new BorderLayout(10,10)); // 设置对话框布局为边界布局，留出10像素间距

        final JPanel cards = new JPanel(new CardLayout()); // 创建卡片面板

        // 登录表单（与首次一致）
        JPanel loginForm = new JPanel(new GridLayout(3,2,5,5)); // 登录表单面板
        JTextField loginServerField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 登录：服务器地址
        JTextField loginUserField = new JTextField(this.username == null ? "" : this.username); // 登录：用户名
        JPasswordField loginPassField = new JPasswordField(); // 登录：密码
        loginForm.add(new JLabel("服务器地址:")); // 登录：标签 服务器地址
        loginForm.add(loginServerField); // 登录：输入 服务器地址
        loginForm.add(new JLabel("用户名:")); // 登录：标签 用户名
        loginForm.add(loginUserField); // 登录：输入 用户名
        loginForm.add(new JLabel("密码:")); // 登录：标签 密码
        loginForm.add(loginPassField); // 登录：输入 密码

        // 注册表单（与首次一致）
        JPanel registerForm = new JPanel(new GridLayout(3,2,5,5)); // 注册表单面板
        JTextField regServerField = new JTextField(this.serverAddress == null ? "localhost" : this.serverAddress); // 注册：服务器地址
        JTextField regUserField = new JTextField(this.username == null ? "" : this.username); // 注册：用户名
        JPasswordField regPassField = new JPasswordField(); // 注册：密码
        registerForm.add(new JLabel("服务器地址:")); // 注册：标签 服务器地址
        registerForm.add(regServerField); // 注册：输入 服务器地址
        registerForm.add(new JLabel("用户名:")); // 注册：标签 用户名
        registerForm.add(regUserField); // 注册：输入 用户名
        registerForm.add(new JLabel("密码:")); // 注册：标签 密码
        registerForm.add(regPassField); // 注册：输入 密码

        cards.add(loginForm, "login"); // 加入登录卡片
        cards.add(registerForm, "register"); // 加入注册卡片

        dialog.add(cards, BorderLayout.CENTER); // 中部加入卡片面板

        // 底部按钮区：左=主按钮，右=切换按钮（无取消）
        JPanel buttons = new JPanel(new BorderLayout(5,0)); // 底部按钮区域
        JButton primaryBtn = new JButton("注册"); // 主按钮初始为“注册”
        JButton switchBtn = new JButton("返回登录"); // 切换按钮初始为“返回登录”

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // 左侧面板
        leftPanel.add(primaryBtn); // 放置主按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 右侧面板
        rightPanel.add(switchBtn); // 放置切换按钮
        buttons.add(leftPanel, BorderLayout.WEST); // 底部左侧
        buttons.add(rightPanel, BorderLayout.EAST); // 底部右侧
        dialog.add(buttons, BorderLayout.SOUTH); // 将按钮区加入对话框

        final boolean[] isLoginMode = new boolean[]{false}; // 初始为注册模式
        final int[] result = new int[]{0}; // 结果：1=提交，0=未提交

        // 主按钮：根据当前模式提交
        primaryBtn.addActionListener(e -> { // 主按钮点击事件
            if(isLoginMode[0]){ // 登录模式下提交
                String srv = loginServerField.getText().trim(); // 读取服务器
                String usr = loginUserField.getText().trim(); // 读取用户名
                String pwd = new String(loginPassField.getPassword()).trim(); // 读取密码
                if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 校验必填
                    JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 提示
                    return; // 返回等待
                }
                serverAddress = srv; // 保存服务器
                username = usr; // 保存用户名
                password = pwd; // 保存密码
                isLoginOperation = true; // 设置为登录
                result[0] = 1; // 标记提交
                dialog.dispose(); // 关闭
            } else { // 注册模式下提交
                String srv = regServerField.getText().trim(); // 读取服务器
                String usr = regUserField.getText().trim(); // 读取用户名
                String pwd = new String(regPassField.getPassword()).trim(); // 读取密码
                if(srv.isEmpty() || usr.isEmpty() || pwd.isEmpty()){ // 校验必填
                    JOptionPane.showMessageDialog(dialog, "所有字段都必须填写", "错误", JOptionPane.ERROR_MESSAGE); // 提示
                    return; // 返回等待
                }
                serverAddress = srv; // 保存服务器
                username = usr; // 保存用户名
                password = pwd; // 保存密码
                isLoginOperation = false; // 设置为注册
                result[0] = 1; // 标记提交
                dialog.dispose(); // 关闭
            }
        }); // 主按钮事件结束

        // 切换按钮：在同一位置切换卡片
        switchBtn.addActionListener(e -> { // 切换按钮点击事件
            CardLayout cl = (CardLayout) cards.getLayout(); // 获取卡片布局
            if(isLoginMode[0]){ // 当前是登录 → 切到注册
                regServerField.setText(loginServerField.getText()); // 复用服务器
                regUserField.setText(loginUserField.getText()); // 复用用户名
                regPassField.setText(new String(loginPassField.getPassword())); // 复用密码
                cl.show(cards, "register"); // 显示注册
                isLoginMode[0] = false; // 标记注册
                dialog.setTitle("用户注册"); // 更新标题
                primaryBtn.setText("注册"); // 主按钮文字
                switchBtn.setText("返回登录"); // 切换按钮文字
            } else { // 当前是注册 → 切到登录
                loginServerField.setText(regServerField.getText()); // 复用服务器
                loginUserField.setText(regUserField.getText()); // 复用用户名
                loginPassField.setText(new String(regPassField.getPassword())); // 复用密码
                cl.show(cards, "login"); // 显示登录
                isLoginMode[0] = true; // 标记登录
                dialog.setTitle("用户登录"); // 更新标题
                primaryBtn.setText("登录"); // 主按钮文字
                switchBtn.setText("注册用户"); // 切换按钮文字
            }
        }); // 切换按钮事件结束

        // 初次显示即为注册卡片与相应按钮标题
        ((CardLayout)cards.getLayout()).show(cards, "register"); // 显示注册卡片
        dialog.setTitle("用户注册"); // 设置标题为用户注册
        primaryBtn.setText("注册"); // 主按钮为注册
        switchBtn.setText("返回登录"); // 切换按钮为返回登录

        dialog.pack(); // 自适应大小
        dialog.setLocationRelativeTo(this); // 居中显示一次（位置随后保持不变）
        dialog.setResizable(false); // 禁止调整大小
        dialog.setVisible(true); // 显示对话框

        return result[0] == 1; // 返回是否提交成功
    } // showAuthSwitcherDialogStartRegister方法结束



//    /**
//     * 连接到服务器方法(修改版)
//     * @return 连接成功返回true, 否则返回false
//     */
//    private boolean connectToServer() { // 连接服务器方法开始
//
////            String serverAddress = JOptionPane.showInputDialog( // 显示输入对话框获取服务器地址
////                    this, // 父组件为当前窗口
////                    "输入服务器地址:", // 提示信息
////                    "localhost" // 默认值为localhost
////            ); // 输入对话框结束
////
////            if (serverAddress == null || serverAddress.trim().isEmpty()) { // 检查输入是否为空或取消
////                serverAddress = "localhost"; // 使用默认地址localhost
////            } // if语句结束
//        try { // try块开始，捕获可能发生的异常
//            socket = new Socket(serverAddress, 8888); // 创建Socket连接指定服务器和端口
//            in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // 初始化输入流
//            out = new PrintWriter(socket.getOutputStream(), true); // 初始化输出流，自动刷新
//
//            String serverMessage = in.readLine(); // 读取服务器发送的第一条消息
//            if ("AUTH_REQUEST".equals(serverMessage)) { // 检查服务器是否要求认证
//                // 发送认证信息到服务器
//                if (isLoginOperation) { // 如果是登录操作
//                    out.println("Login:" + username + ":" + password); // 发送登录信息
//                } else { // 如果是注册操作
//                    out.println("REGISTER:" + username + ":" + password); // 发送注册信息
//                }
//
//                String authResponse = in.readLine(); // 读取服务器认证响应
//
//                if ((isLoginOperation && "LOGIN_SUCCESS".equals(authResponse)) || // 登录成功
//                        (!isLoginOperation && "REGISTER_SUCCESS".equals(authResponse))) { // 或注册成功
//                    setTitle("聊天室 - " + username); // 更新窗口标题显示用户名
//
//                    // 继续原有的用户名检查流程
//                    String userCheckResponse = in.readLine(); // 读取用户名检查响应
//                    if ("USERNAME_ACCEPTED".equals(userCheckResponse)) { // 如果用户名被接受
//                        return true; // 返回连接成功
//                    } else if ("USERNAME_EXISTS".equals(userCheckResponse)) { // 如果用户名已存在(已登录)
//                        // 显示错误消息
//                        JOptionPane.showMessageDialog(this, "该用户已在线", "错误", JOptionPane.ERROR_MESSAGE);
//                        return false; // 返回连接失败
//                    }
//                }
//
//            }
//            return true; // 返回连接成功
//        }catch(IOException e){ // 捕获IO异常
//                System.out.println("连接错误: " + e.getMessage()); // 输出错误信息到控制台
//                e.printStackTrace(); // 打印异常堆栈跟踪
//                return false; // 返回连接失败
//            } // try-catch块结束
//        } // connectToServer方法结束




//            } catch (IOException e) { // 捕获IO异常
//                System.out.println("连接错误: " + e.getMessage()); // 输出错误信息到控制台
//                e.printStackTrace(); // 打印异常堆栈跟踪
//                return false; // 返回连接失败
//            } // try-catch块结束


//            if ("USERNAME_REQUEST".equals(serverMessage)) { // 检查服务器是否要求输入用户名
//                while (true) { // 无限循环直到获取有效用户名
//                    username = JOptionPane.showInputDialog(this, "请输入用户名:", "用户" + // 弹出用户名输入对话框
//                            System.currentTimeMillis() % 1000); // 使用时间戳生成默认用户名
//
//                    if (username == null) { // 用户取消操作
//                        return false; // 返回连接失败
//                    } // if语句结束
//
//                    if (username.trim().isEmpty()) { // 用户名不能为空
//                        JOptionPane.showMessageDialog(this, "用户名不能为空", "错误", JOptionPane.ERROR_MESSAGE); // 显示错误消息
//                        continue; // 继续循环要求输入用户名
//                    } // if语句结束
//
//                    out.println(username); // 发送用户名到服务器
//
//                    String response = in.readLine(); // 读取服务器响应
//                    if ("USERNAME_ACCEPTED".equals(response)) { // 用户名被接受
//                        setTitle("聊天室 - " + username); // 更新窗口标题显示用户名
//                        break; // 退出循环
//                    } else if ("USERNAME_EXISTS".equals(response)) { // 用户名已存在
//                        JOptionPane.showMessageDialog(this, "用户名已存在,请选择其它用户名", "错误", JOptionPane.ERROR_MESSAGE); // 显示错误消息
//                    } // if-else语句结束
//                } // while循环结束
//            } // if语句结束
//
//            return true; // 返回连接成功

        /**
     * 初始化用户界面方法 - 实现类似QQ的可伸缩布局
     */
    private void initializeUI() { // 初始化用户界面方法开始
        setLayout(new BorderLayout()); // 设置窗口布局为边界布局

        // 创建顶部按钮面板
        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // 恢复为左对齐流式布局，排列：群聊、用户列表、好友列表、新好友
        topButtonPanel.setBackground(new Color(240, 240, 240)); // 设置面板背景颜色为浅灰色
        topButtonPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY)); // 设置面板底部边框

        // 创建群聊按钮
        groupChatButton = new JButton("群聊"); // 实例化群聊按钮
        groupChatButton.setBackground(Color.WHITE); // 设置按钮背景颜色为白色
        groupChatButton.setFocusPainted(false); // 取消焦点绘制效果

        // 创建用户列表按钮
        userListButton = new JButton("用户列表"); // 实例化用户列表按钮
        userListButton.setBackground(new Color(200, 200, 200)); // 设置按钮背景颜色为灰色（选中状态）
        userListButton.setFocusPainted(false); // 取消焦点绘制效果

        // 创建好友列表按钮（位于右侧）
        friendTabButton = new JButton("好友列表");
        friendTabButton.setBackground(Color.WHITE);
        friendTabButton.setFocusPainted(false);

        // 创建顶部“新好友”按钮（显示待处理好友请求数量并闪烁）
        pendingFriendButton = new JButton("新好友(0)");
        pendingFriendButton.setBackground(Color.WHITE);
        pendingFriendButton.setFocusPainted(false);
        pendingFriendButton.setBorder(createLineBorder(Color.GRAY, 1));

        // 将按钮添加到顶部面板
        topButtonPanel.add(groupChatButton); // 添加群聊按钮到顶部面板
        topButtonPanel.add(userListButton); // 添加用户列表按钮到顶部面板
        topButtonPanel.add(friendTabButton); // 添加好友列表按钮到顶部面板（右侧）
        topButtonPanel.add(pendingFriendButton); // 添加“新好友”按钮到顶部面板（最右侧）

        // 创建主内容面板
        mainContentPanel = new JPanel(new BorderLayout()); // 创建主内容面板，使用边界布局

        // 创建用户列表
        userListModel = new DefaultListModel<>(); // 实例化用户列表数据模型
        userList = new JList<>(userListModel); // 实例化用户列表组件，绑定数据模型
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // 设置列表为单选模式

        // 设置自定义的单元格渲染器，用于高亮显示自己的用户名
        userList.setCellRenderer(new DefaultListCellRenderer() { // 设置列表单元格渲染器
            @Override // 重写父类方法
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { // 渲染方法开始
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); // 调用父类方法获取默认渲染组件

                if (value != null && value.toString().equals(username)) { // 检查当前项是否是自己的用户名
                    setForeground(Color.RED); // 设置文字颜色为红色
                    setText(value.toString() + " [自己]"); // 在用户名后添加"[自己]"文本
                } else { // 如果不是自己的用户名
                    setForeground(Color.BLACK); // 设置文字颜色为黑色
                    setText(value.toString()); // 正常显示用户名
                } // if-else语句结束

                return c; // 返回渲染后的组件
            } // 渲染方法结束
        }); // 设置渲染器结束

        userListScrollPane = new JScrollPane(userList); // 创建用户列表滚动面板

        // 创建聊天区域
        chatArea = new JTextArea(); // 实例化聊天文本区域
        chatArea.setEditable(false); // 设置聊天区域为只读
        chatScrollPane = new JScrollPane(chatArea); // 创建聊天区域滚动面板
        chatScrollPane.setVisible(false); // 初始隐藏聊天区域

        // 创建好友列表
        friendListModel = new DefaultListModel<>(); // 实例化好友列表数据模型
        friendList = new JList<>(friendListModel); // 实例化好友列表组件，绑定数据模型
        friendList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // 设置列表为单选模式
        // 为好友列表添加右键菜单：删除该好友
        JPopupMenu friendPopup = new JPopupMenu();
        JMenuItem deleteFriendItem = new JMenuItem("删除该好友");
        deleteFriendItem.addActionListener(e -> deleteSelectedFriend());
        friendPopup.add(deleteFriendItem);
        friendList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) showFriendPopup(e);
            }
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) showFriendPopup(e);
            }
            private void showFriendPopup(MouseEvent e){
                int index = friendList.locationToIndex(e.getPoint());
                if (index >= 0) friendList.setSelectedIndex(index);
                friendPopup.show(e.getComponent(), e.getX(), e.getY());
            }
        });

        // 设置好友列表的单元格渲染器，用于区分在线和离线好友
        friendList.setCellRenderer(new DefaultListCellRenderer() { // 设置好友列表单元格渲染器
            @Override // 重写父类方法
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) { // 渲染方法开始
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); // 调用父类方法获取默认渲染组件

                if (value != null) { // 确保值不为空
                    String friendName = value.toString(); // 获取好友用户名
                    boolean isOnline = onlineUsers.contains(friendName); // 检查好友是否在线

                    if (isOnline) { // 如果好友在线
                        setForeground(Color.GREEN); // 设置文字颜色为绿色
                        setText(friendName + " ●"); // 添加在线标识
                    } else { // 如果好友离线
                        setForeground(Color.GRAY); // 设置文字颜色为灰色
                        setText(friendName + " ○"); // 添加离线标识
                    } // if-else语句结束

                    if (friendName.equals(username)) { // 如果是自己
                        setForeground(Color.RED); // 设置文字颜色为红色
                        setText(friendName + " [自己] ●"); // 添加自己标识和在线标识
                    } // if语句结束
                } // if语句结束

                return c; // 返回渲染后的组件
            } // 渲染方法结束
        }); // 设置渲染器结束

        friendListScrollPane = new JScrollPane(friendList); // 创建好友列表滚动面板
        friendListScrollPane.setVisible(false); // 初始隐藏好友列表

        // 将用户列表添加到主内容面板
        mainContentPanel.add(userListScrollPane, BorderLayout.CENTER); // 添加用户列表滚动面板到主内容面板中心

        // 创建底部面板
        bottomPanel = new JPanel(new BorderLayout()); // 创建底部面板，使用边界布局
        bottomPanel.setBackground(new Color(240, 240, 240)); // 设置面板背景颜色为浅灰色
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY)); // 设置面板顶部边框

        // 创建消息输入框
        messageField = new JTextField(); // 实例化消息输入框

        // 创建发送按钮
        sendButton = new JButton("发送"); // 实例化发送按钮
        sendButton.setBackground(new Color(0, 153, 255)); // 设置按钮背景颜色为蓝色
        sendButton.setForeground(Color.WHITE); // 设置按钮文字颜色为白色
        sendButton.setFocusPainted(false); // 取消焦点绘制效果

        // 创建输入面板，包含消息输入框和发送按钮
        inputPanel = new JPanel(new BorderLayout()); // 创建输入面板，使用边界布局
        inputPanel.add(messageField, BorderLayout.CENTER); // 添加消息输入框到面板中心
        inputPanel.add(sendButton, BorderLayout.EAST); // 添加发送按钮到面板东部
        inputPanel.setVisible(false); // 初始隐藏输入面板（只在群聊模式显示）

        // 创建发送私聊按钮
        sendPrivateButton = new JButton("发送私聊"); // 实例化发送私聊按钮
        sendPrivateButton.setBackground(Color.WHITE); // 设置按钮背景颜色为白色
        sendPrivateButton.setFocusPainted(false); // 取消焦点绘制效果
        sendPrivateButton.setBorder(createLineBorder(Color.GRAY, 1)); // 设置按钮边框

        // 创建接收私聊按钮
        receivePrivateButton = new JButton("私聊消息(0)"); // 实例化接收私聊按钮
        receivePrivateButton.setBackground(Color.WHITE); // 设置按钮背景颜色为白色
        receivePrivateButton.setFocusPainted(false); // 取消焦点绘制效果
        receivePrivateButton.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1)); // 设置按钮边框
        receivePrivateButton.setForeground(Color.BLACK); // 设置按钮文字颜色为黑色

        // 创建添加好友按钮
        addFriendButton = new JButton("添加好友"); // 实例化添加好友按钮
        addFriendButton.setBackground(Color.WHITE); // 设置按钮背景颜色为白色
        addFriendButton.setFocusPainted(false); // 取消焦点绘制效果
        addFriendButton.setBorder(createLineBorder(Color.GRAY, 1)); // 设置按钮边框

        // 创建私聊按钮面板，包含发送私聊、接收私聊和添加好友按钮
    JPanel privateButtonPanel = new JPanel(new GridLayout(1, 4, 5, 0)); // 恢复为1行4列网格布局
        privateButtonPanel.add(sendPrivateButton); // 添加发送私聊按钮到面板
        privateButtonPanel.add(receivePrivateButton); // 添加接收私聊按钮到面板
        privateButtonPanel.add(addFriendButton); // 添加添加好友按钮到面板

	// 新增：添加指定好友按钮
	addSpecificFriendButton = new JButton("添加指定好友");
	addSpecificFriendButton.setBackground(Color.WHITE);
	addSpecificFriendButton.setFocusPainted(false);
	addSpecificFriendButton.setBorder(createLineBorder(Color.GRAY, 1));
    // 恢复默认尺寸，由网格布局平均分配宽度
	privateButtonPanel.add(addSpecificFriendButton);

        // 添加添加好友按钮的点击事件监听器
        addFriendButton.addActionListener(e -> addFriend()); // 使用Lambda表达式添加点击事件
    	// 添加指定好友按钮事件
    	addSpecificFriendButton.addActionListener(e -> addSpecificFriend());
    	// 顶部“新好友”按钮：点击弹出待处理请求列表
        pendingFriendButton.addActionListener(e -> requestPendingFriendList());

        // 将输入面板和私聊按钮面板添加到底部面板
        bottomPanel.add(inputPanel, BorderLayout.CENTER); // 添加输入面板到底部面板中心
        bottomPanel.add(privateButtonPanel, BorderLayout.EAST); // 添加私聊按钮面板到底部面板东部

        // 将各个面板添加到主窗口
        add(topButtonPanel, BorderLayout.NORTH); // 添加顶部按钮面板到窗口北部
        add(mainContentPanel, BorderLayout.CENTER); // 添加主内容面板到窗口中心
        add(bottomPanel, BorderLayout.SOUTH); // 添加底部面板到窗口南部

        // 添加按钮事件监听器
        groupChatButton.addActionListener(e -> showGroupChat()); // 群聊按钮点击事件，显示群聊界面

        userListButton.addActionListener(e -> showUserList()); // 用户列表按钮点击事件，显示用户列表界面
        friendTabButton.addActionListener(e -> showFriendList()); // 好友列表按钮点击事件，显示好友列表界面

        // 发送私聊按钮点击事件 - 用于主动发起私聊
        sendPrivateButton.addActionListener(e -> { // 添加点击事件监听器
            if (privateChatWindows == null) { // 检查私聊窗口映射是否初始化
                privateChatWindows = new HashMap<>(); // 如果未初始化，则初始化
            } // if语句结束

            String selectedUser = null; // 声明选中用户变量并初始化为null
            String actualUsername = null; // 声明实际用户名变量并初始化为null

            // 首先检查用户列表中是否有选中的用户
            selectedUser = userList.getSelectedValue(); // 获取用户列表中选中的用户
            if(selectedUser != null){ // 如果用户列表有选中的用户
                // 处理用户列表中选中的用户名(可能带有"[自己]"后缀)
                actualUsername = selectedUser; // 保存原始用户名
                if(actualUsername.endsWith(" [自己]")){ // 如果用户名包含"[自己]"后缀
                    actualUsername = actualUsername.substring(0, actualUsername.length() - 5); // 去掉"[自己]"后缀(5个字符)
                }
            } else if(friendListScrollPane.isVisible()){ // 如果用户列表未选中且好友列表可见
                selectedUser = friendList.getSelectedValue(); // 获取好友列表中选中的用户
                if(selectedUser != null){ // 如果好友列表有选中的用户
                    actualUsername = selectedUser; // 保存原始用户名
                    // 处理好友列表中选中的用户名(可能带有在线状态标识和"[自己]" 后缀)
                    if(actualUsername.endsWith(" ●") || actualUsername.endsWith(" ○")){ // 如果用户名包含在线状态标识
                        actualUsername = actualUsername.substring(0, actualUsername.length() - 2); // 去除在线状态标识(2个字符)

                    }
                    if(actualUsername.endsWith(" [自己]")){ // 如果用户名包含"[自己]"后缀
                        actualUsername = actualUsername.substring(0, actualUsername.length() - 5); // 去除"[自己]"后缀(5个字符)
                    }
                }

            }

            // 如果用户列表中没有选中的用户, 则检查好友列表中是否有选中的用户
//            if(selectedUser == null && friendListScrollPane.isVisible()){
//                selectedUser = friendList.getSelectedValue(); // 获取好友列表中选中的用户
//            }

//            String selectedUser = userList.getSelectedValue(); // 获取选中的用户

            if (selectedUser == null) { // 检查是否选择了用户
                JOptionPane.showMessageDialog(this, "请选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
                return; // 直接返回，不执行后续代码
            } // if语句结束

            // 处理带有"[自己]"文本的用户名
//            String actualUsername = selectedUser; // 保存原始用户名
            if (selectedUser.endsWith(" [自己]")) { // 如果用户名包含"[自己]"后缀
                actualUsername = selectedUser.substring(0, selectedUser.length() - 5); // 去除"[自己]"后缀（5个字符）
            } // if语句结束

            // 处理带有在线状态标识的用户名(从好友列表中选中的用户可能带有●或○标识)
            if(actualUsername.endsWith(" ●") || actualUsername.endsWith(" ○")){ // 如果用户名包含在线状态标识
                actualUsername = actualUsername.substring(0, actualUsername.length() - 2); // 去除在线状态标识(2个字符)
            }



            if (actualUsername.equals(username)) { // 检查是否选择了自己
                JOptionPane.showMessageDialog(this, "不能和自己私聊", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
                return; // 直接返回，不执行后续代码
            } // if语句结束
            openPrivateChatWindow(actualUsername); // 打开私聊窗口，使用实际用户名
        }); // 点击事件监听器结束

        // 接收私聊按钮点击事件
        receivePrivateButton.addActionListener(e -> { // 添加点击事件监听器
            stopFlashingReceiveButton(); // 停止闪烁效果

            // 收集所有需要打开窗口的用户
            Set<String> usersToOpen = new HashSet<>(); // 创建用户集合
            usersToOpen.addAll(unreadPrivateSenders); // 添加未读发送者到集合
            usersToOpen.addAll(pendingPrivateChats.keySet()); // 添加待处理私聊用户到集合

            if (!usersToOpen.isEmpty()) { // 如果有需要打开的用户
                for (String user : usersToOpen) { // 遍历所有用户
                    openPrivateChatWindow(user); // 打开私聊窗口
                } // for循环结束
            } else { // 如果没有未读私聊消息
                JOptionPane.showMessageDialog(this, "没有未读私聊消息", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
            } // if-else语句结束
        }); // 点击事件监听器结束

        // 登录后检查离线好友请求，若有则闪烁并启用顶部“新好友”按钮
        checkPendingFriendRequests();

        // 发送按钮点击事件
        sendButton.addActionListener(e -> sendMessage()); // 添加点击事件监听器，调用发送消息方法

        // 回车键发送消息
        messageField.addActionListener(e -> sendMessage()); // 添加动作事件监听器，调用发送消息方法

        // 窗口关闭事件
        addWindowListener(new WindowAdapter() { // 添加窗口监听器
            @Override // 重写父类方法
            public void windowClosing(WindowEvent e) { // 窗口关闭时触发
                disconnect(); // 断开与服务器的连接
            } // windowClosing方法结束
        }); // 窗口监听器结束

        // 创建聊天区域的右键菜单
        JPopupMenu chatPopupMenu = createChatPopupMenu();
        // 为聊天区域添加鼠标监听器以显示右键菜单
        chatArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if(e.isPopupTrigger()){ // 检查是否是弹出菜单触发事件
                    chatPopupMenu.show(e.getComponent(), e.getX(), e.getY()); // 在鼠标位置显示菜单

                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if(e.isPopupTrigger()){ // 检查鼠标按下时是否触发弹出菜单
                    chatPopupMenu.show(e.getComponent(), e.getX(), e.getY()); // 在鼠标位置显示菜单
                }
            }
        });





        // 不在此处设置窗口可见，改由构造函数在连接成功后统一显示

        // 启动后默认显示用户列表界面（窗口显示后由构造函数继续调用逻辑）
        showUserList(); // 仍保持初始化选项，但窗口可见性由构造函数控制
    } // initializeUI方法结束

    /**
     * 创建聊天区域右键菜单
     */
    private JPopupMenu createChatPopupMenu(){
        JPopupMenu popupMenu = new JPopupMenu(); // 创建弹出菜单实例
        JMenuItem clearHistoryItem = new JMenuItem("清除消息记录"); // 创建菜单项
        clearHistoryItem.addActionListener(e -> clearChatHistory()); // 添加点击事件监听器

        popupMenu.add(clearHistoryItem); // 将菜单项添加到弹出菜单
        return popupMenu; // 返回创建的弹出菜单
    }

    /**
     * 清除聊天历史记录方法
     */
    private void clearChatHistory(){
        // 判断当前是在群聊界面还是私聊界面
        if(chatScrollPane.isVisible()){ // 群聊界面
            int result = JOptionPane.showConfirmDialog(this, // 显示确认对话框
                    "确定要清除所有群聊消息记录吗? 此操作将删除数据库中的记录, 但不会影响其它用户", // 提示消息
                    "清除群聊记录", // 对话框标题
                    JOptionPane.YES_NO_OPTION, // 是否/选项
                    JOptionPane.WARNING_MESSAGE); // 警告图标

            if(result == JOptionPane.YES_OPTION){ // 用户选择"是"
                if(out != null){ // 检查输出流是否有效
                    out.println("CLEAR_GROUP_HISTORY:" + username); // 发送清除群聊记录命令到服务器
                }
            }

        } else { // 其它界面, 不显示清除选项或提示
            JOptionPane.showMessageDialog(this,
                    "请在群聊或私聊界面使用清除消息记录功能",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE);

        }
    }




    /**
     * 添加好友方法
     */
    private void addFriend() { // addFriend方法开始
        String selectedUser = userList.getSelectedValue(); // 获取选中的用户

        if (selectedUser == null) { // 检查是否选择了用户
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
            return; // 直接返回
        } // if语句结束

        // 处理带有"[自己]"文本的用户名
        String actualUsername = selectedUser; // 保存原始用户名
        if (selectedUser.endsWith(" [自己]")) { // 如果用户名包含"[自己]"后缀
            actualUsername = selectedUser.substring(0, selectedUser.length() - 5); // 去除"[自己]"后缀（5个字符）
        } // if语句结束

        if (actualUsername.equals(username)) { // 检查是否选择了自己
            JOptionPane.showMessageDialog(this, "不能添加自己为好友", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
            return; // 直接返回
        } // if语句结束

        // 检查是否已经是好友
        if (FriendDAOImpl.areFriends(username, actualUsername)) { // 调用DAO方法检查是否已经是好友
            JOptionPane.showMessageDialog(this, actualUsername + " 已经是您的好友", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示提示信息
            return; // 直接返回
        } // if语句结束

        // 发送好友请求到数据库
        if (FriendDAOImpl.addFriendRequest(username, actualUsername)) { // 尝试添加好友请求到数据库
            // 通过服务器转发好友请求给目标用户
            if (out != null) { // 检查输出流是否有效
                out.println("FRIEND_REQUEST:" + username + ":" + actualUsername + ":REQUEST"); // 发送好友请求到服务器
                JOptionPane.showMessageDialog(this, "好友请求已发送给 " + actualUsername, "成功", JOptionPane.INFORMATION_MESSAGE); // 显示成功信息
            } // if语句结束

            // 启动短时自动刷新机制：每1秒刷新一次，共5次
            refreshFriendList();
        } else { // 如果添加好友请求失败
            JOptionPane.showMessageDialog(this, "发送好友请求失败", "错误", JOptionPane.ERROR_MESSAGE); // 显示错误信息
        } // if-else语句结束
    } // addFriend方法结束

    /**
     * 通过输入用户名添加好友
     */
    private void addSpecificFriend() {
        String inputUser = JOptionPane.showInputDialog(this, "请输入要添加的用户名:", "");
        if (inputUser == null) { // 取消
            return;
        }
        String target = inputUser.trim();
        if (target.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名不能为空", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (target.equals(username)) {
            JOptionPane.showMessageDialog(this, "不能添加自己为好友", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (FriendDAOImpl.areFriends(username, target)) {
            JOptionPane.showMessageDialog(this, target + " 已经是您的好友", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (FriendDAOImpl.addFriendRequest(username, target)) {
            if (out != null) {
                out.println("FRIEND_REQUEST:" + username + ":" + target + ":REQUEST");
                JOptionPane.showMessageDialog(this, "好友请求已发送给 " + target, "成功", JOptionPane.INFORMATION_MESSAGE);
            }
            // 立即刷新一次（如果当前显示好友列表）
            if (friendListScrollPane.isVisible()) {
                refreshFriendList();
            }
        } else {
            JOptionPane.showMessageDialog(this, "发送好友请求失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 启动或停止“添加好友”按钮红色闪烁，并更新数量显示
     */
    private void updateAddFriendFlashAndText() {
        // 顶部“新好友”按钮的基础文本
        String baseText = "新好友"; // 设置基础文字
        if (pendingFriendRequestCount > 0) { // 如果有待处理离线请求
            pendingFriendButton.setText(baseText + "(" + pendingFriendRequestCount + ")"); // 显示数量
            // 始终可点击，此处不再更改启用状态
            if (pendingFriendFlashTimer == null || !pendingFriendFlashTimer.isRunning()) { // 如果未在闪烁
                pendingFriendFlashTimer = new Timer(500, e -> { // 创建500ms闪烁定时器
                    if (pendingFriendButton.getBorder() instanceof LineBorder && // 判断当前边框
                            ((LineBorder) pendingFriendButton.getBorder()).getLineColor().equals(Color.RED)) { // 如果是红色
                        pendingFriendButton.setBorder(createLineBorder(Color.GRAY, 2)); // 切回灰色边框
                        pendingFriendButton.setForeground(Color.BLACK); // 恢复文字颜色
                    } else { // 否则
                        pendingFriendButton.setBorder(createLineBorder(Color.RED, 2)); // 设置红色边框
                        pendingFriendButton.setForeground(Color.RED); // 设置文字为红色
                    }
                }); // 创建定时器结束
                pendingFriendFlashTimer.start(); // 启动闪烁
            }
        } else { // 如果没有待处理（包括0或查询异常）
            pendingFriendButton.setText(baseText + "(0)"); // 重置文字
            if (pendingFriendFlashTimer != null && pendingFriendFlashTimer.isRunning()) { // 如果在闪烁
                pendingFriendFlashTimer.stop(); // 停止闪烁
            }
            pendingFriendButton.setBorder(createLineBorder(Color.GRAY, 1)); // 恢复默认边框
            pendingFriendButton.setForeground(Color.BLACK); // 恢复文字颜色
            // 保持可点击状态，便于用户随时打开查看
        }
    }

    /**
     * 登录或需要时检查数据库中的待处理好友请求数量
     */
    private void checkPendingFriendRequests() {
        // 尝试从数据库查询当前用户的待处理好友请求
        try { // 捕获潜在异常，避免影响登录流程
            java.util.List<com.nan.entity.FriendRequest> pending = new FriendDAOImpl().getPendingRequests(username); // 查询待处理请求
            pendingFriendRequestCount = (pending == null) ? 0 : pending.size(); // 统计数量
        } catch (Exception ignore) { // 如有异常
            pendingFriendRequestCount = 0; // 将计数置0
        }
        updateAddFriendFlashAndText(); // 根据数量更新顶部“新好友”按钮的闪烁与文字
    }

    /**
     * 弹出待处理好友请求列表并处理一条
     */
    private void showPendingFriendRequests() {
        // 由服务器返回待处理列表
        if (out != null) {
            out.println("FRIEND_PENDING_QUERY:" + username);
        }
    }

    // 请求服务器返回待处理好友请求列表
    private void requestPendingFriendList() {
        if (out != null) { // 检查输出流是否有效
            pendingListRequestedByUser = true; // 标记为用户主动请求
            out.println("FRIEND_PENDING_QUERY:" + username); // 发送请求待处理列表指令
        } // if语句结束
    }



    /**
     * 显示群聊界面方法
     */
    private void showGroupChat() { // showGroupChat方法开始
        // 切换按钮状态
        groupChatButton.setBackground(new Color(200, 200, 200)); // 设置群聊按钮为选中状态（灰色）
        userListButton.setBackground(Color.WHITE); // 设置用户列表按钮为未选中状态（白色）

        // 清除用户列表的选中状态
        userList.clearSelection(); // 取消用户列表中所有选中的项


        // 调整窗口大小
        setSize(WIDE_WIDTH, WINDOW_HEIGHT); // 设置窗口为宽窗口

        // 显示聊天区域和好友列表
        mainContentPanel.removeAll(); // 移除主内容面板中的所有组件
        
        // 设置用户列表滚动面板的首选大小
        userListScrollPane.setPreferredSize(new Dimension(200, 0)); // 设置用户列表宽度为200像素，高度自适应
        
        // 群聊界面不显示好友列表
        friendListScrollPane.setVisible(false);

        // 创建中心面板，包含聊天区域
        JPanel centerPanel = new JPanel(new BorderLayout()); // 创建中心面板，使用边界布局
        centerPanel.add(chatScrollPane, BorderLayout.CENTER); // 添加聊天区域滚动面板到中心面板中心

        // 新增：群聊界面右上角添加“删除数据库聊天记录”按钮
        JButton purgeGroupDbButton = new JButton("删除数据库聊天记录"); // 创建按钮
        purgeGroupDbButton.setBackground(new Color(255, 230, 230)); // 浅红色背景提示危险操作
        purgeGroupDbButton.setFocusPainted(false); // 取消焦点绘制
        purgeGroupDbButton.setBorder(createLineBorder(Color.GRAY, 1)); // 设置边框
        JPanel topRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 右上角面板
        topRightPanel.add(purgeGroupDbButton); // 添加按钮到右上角面板
        centerPanel.add(topRightPanel, BorderLayout.NORTH); // 将右上角面板放到中心面板北侧

        // 删除数据库群聊记录的点击事件
        purgeGroupDbButton.addActionListener(e -> { // 添加点击事件监听器
            int ok = JOptionPane.showConfirmDialog(this, // 确认对话框
                    "此操作将物理删除数据库中所有群聊消息，且不可恢复。是否继续？", // 提示语
                    "危险操作确认", // 标题
                    JOptionPane.YES_NO_OPTION, // 选项
                    JOptionPane.WARNING_MESSAGE); // 警告图标
            if (ok != JOptionPane.YES_OPTION) return; // 非确认则返回
            if (out != null) { // 检查输出流
                out.println("PURGE_GROUP_DB"); // 发送物理删除群聊表的服务器指令
            }
        }); // 事件结束

        // 将各个面板添加到主内容面板
        mainContentPanel.add(userListScrollPane, BorderLayout.WEST); // 添加用户列表滚动面板到主内容面板西部
        mainContentPanel.add(centerPanel, BorderLayout.CENTER); // 添加中心面板到主内容面板中心

        chatScrollPane.setVisible(true); // 显示聊天区域

        // 显示输入面板（包含消息输入框和发送按钮）
        inputPanel.setVisible(true); // 显示输入面板

        // 不再在群聊界面刷新或显示好友列表

        // 刷新界面
        mainContentPanel.revalidate(); // 重新验证主内容面板布局
        mainContentPanel.repaint(); // 重新绘制主内容面板
        bottomPanel.revalidate(); // 重新验证底部面板布局
        bottomPanel.repaint(); // 重新绘制底部面板
    } // showGroupChat方法结束

    /**
     * 显示用户列表界面方法
     */
    private void showUserList() { // showUserList方法开始
        // 切换按钮状态
        userListButton.setBackground(new Color(200, 200, 200)); // 设置用户列表按钮为选中状态（灰色）
        groupChatButton.setBackground(Color.WHITE); // 设置群聊按钮为未选中状态（白色）
        friendTabButton.setBackground(Color.WHITE); // 好友列表按钮未选中

        // 清除用户列表的选中状态
        userList.clearSelection(); // 取消用户列表中所有选中的项

        // 调整窗口大小
        setSize(NARROW_WIDTH, WINDOW_HEIGHT); // 设置窗口为窄窗口

        // 隐藏聊天区域和好友列表
        mainContentPanel.removeAll(); // 移除主内容面板中的所有组件
        mainContentPanel.add(userListScrollPane, BorderLayout.CENTER); // 添加用户列表滚动面板到主内容面板中心
        // 显式控制可见性，避免之前被隐藏后不再显示
        userListScrollPane.setVisible(true);
        chatScrollPane.setVisible(false); // 隐藏聊天区域
        friendListScrollPane.setVisible(false); // 隐藏好友列表

        // 隐藏输入面板（包含消息输入框和发送按钮）
        inputPanel.setVisible(false); // 隐藏输入面板

        // 刷新界面
        mainContentPanel.revalidate(); // 重新验证主内容面板布局
        mainContentPanel.repaint(); // 重新绘制主内容面板
        bottomPanel.revalidate(); // 重新验证底部面板布局
        bottomPanel.repaint(); // 重新绘制底部面板
    } // showUserList方法结束

    /**
     * 显示好友列表界面方法
     */
    private void showFriendList() { // showFriendList方法开始
        // 切换按钮状态
        friendTabButton.setBackground(new Color(200, 200, 200)); // 选中
        groupChatButton.setBackground(Color.WHITE); // 未选中
        userListButton.setBackground(Color.WHITE); // 未选中

        // 清除用户列表的选中状态
        userList.clearSelection(); // 取消用户列表中所有选中的项

        // 调整窗口大小（窄窗口）
        setSize(NARROW_WIDTH, WINDOW_HEIGHT);

        // 仅显示好友列表
        mainContentPanel.removeAll();
        mainContentPanel.add(friendListScrollPane, BorderLayout.CENTER);
        // 显式控制可见性
        friendListScrollPane.setVisible(true);
        chatScrollPane.setVisible(false);
        userListScrollPane.setVisible(false);

        // 隐藏输入面板
        inputPanel.setVisible(false);

        // 刷新好友列表
        refreshFriendList();

        // 刷新界面
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
        bottomPanel.revalidate();
        bottomPanel.repaint();
    } // showFriendList方法结束

    /**
     * 刷新好友列表方法
     */
    private void refreshFriendList() { // refreshFriendList方法开始
        friendListModel.clear(); // 清空好友列表模型
        List<String> friends = FriendDAOImpl.getFriends(username); // 从数据库获取好友列表
        System.out.println("刷新好友列表，好友数量: " + friends.size()); // 调试信息

        // 将好友分为在线与离线两组
        java.util.List<String> onlineFriends = new java.util.ArrayList<>();
        java.util.List<String> offlineFriends = new java.util.ArrayList<>();
        for (String friend : friends) { // 遍历好友
            if (onlineUsers.contains(friend)) { // 在线
                onlineFriends.add(friend);
            } else { // 离线
                offlineFriends.add(friend);
            }
        }

        // 各自按名称排序（忽略大小写）
        java.util.Collections.sort(onlineFriends, String::compareToIgnoreCase);
        java.util.Collections.sort(offlineFriends, String::compareToIgnoreCase);

        // 在线在上，离线在下
        for (String f : onlineFriends) {
            friendListModel.addElement(f);
        }
        for (String f : offlineFriends) {
            friendListModel.addElement(f);
        }
    } // refreshFriendList方法结束

    /**
     * 右键菜单项：删除所选好友（双向删除）
     */
    private void deleteSelectedFriend() {
        String selected = friendList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个好友", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String friend = selected;
        if(friend.endsWith(" ●") || friend.endsWith(" ○")){
            friend = friend.substring(0, friend.length() - 2);
        }
        if(friend.endsWith(" [自己]")){
            friend = friend.substring(0, friend.length() - 5);
        }
        if (friend.equals(username)) {
            JOptionPane.showMessageDialog(this, "不能删除自己", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this,
                "确定要删除好友 " + friend + " 吗？此操作为双向删除，双方将不再是好友。",
                "删除好友",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION)



            return;
        if (out != null) {
            out.println("FRIEND_DELETE:" + username + ":" + friend);
            // 立即从本地列表移除一项，给出可见反馈（服务端会随后同步）
            for (int i = 0; i < friendListModel.size(); i++) {
                String item = friendListModel.get(i);
                String normalized = item;
                if(normalized.endsWith(" ●") || normalized.endsWith(" ○")) normalized = normalized.substring(0, normalized.length()-2);
                if(normalized.endsWith(" [自己]")) normalized = normalized.substring(0, normalized.length()-5);
                if (normalized.equals(friend)) {
                    friendListModel.remove(i);

                    FriendDAOImpl.deleteFriendship(normalized, friend);

                    break;
                }
            }
        }
    }

    /**
     * 更新接收私聊按钮文本方法
     */
    private void updateReceiveButtonText() { // updateReceiveButtonText方法开始
        int totalUnread = 0; // 初始化未读消息总数为0
        for (Integer c : unreadPrivateCounts.values()) { // 汇总各发送者未读计数
            if (c != null) totalUnread += c;
        }
        receivePrivateButton.setText("私聊消息(" + Math.max(totalUnread, 0) + ")"); // 更新按钮文本显示未读消息数量
    } // updateReceiveButtonText方法结束

    /**
     * 发送公共消息方法
     */
    private void sendMessage() { // sendMessage方法开始
        String message = messageField.getText().trim(); // 获取消息内容并去除首尾空格
        if (!message.isEmpty() && out != null) { // 检查消息是否非空且输出流有效
            chatArea.append("[我]: " + message + "\n"); // 在本地聊天区域显示消息
            chatArea.setCaretPosition(chatArea.getDocument().getLength()); // 自动滚动到底部
            out.println("MESSAGE:" + message); // 发送消息到服务器
            messageField.setText(""); // 清空输入框
        } // if语句结束
    } // sendMessage方法结束

    /**
     * 断开与服务器的连接方法
     */
    private void disconnect() { // disconnect方法开始
        try { // try块开始
            if (out != null) { // 检查输出流是否有效
                out.println("exit"); // 发送退出命令到服务器
            } // if语句结束
            if (socket != null) { // 检查套接字是否有效
                socket.close(); // 关闭套接字
            } // if语句结束
        } catch (IOException e) { // 捕获IO异常
            e.printStackTrace(); // 打印异常堆栈跟踪
        } // try-catch块结束
    } // disconnect方法结束

    /**
     * 启动消息读取线程方法
     */
    private void startMessageReader() { // startMessageReader方法开始
        Thread readerThread = new Thread(() -> { // 创建新线程，使用Lambda表达式
            try { // try块开始
                String message; // 声明消息变量
                while ((message = in.readLine()) != null) { // 循环读取服务器消息
                    final String finalMessage = message == null ? null : message.trim(); // 去除首尾空格
                    SwingUtilities.invokeLater(() -> processServerMessage(finalMessage)); // 在事件分发线程中处理消息
                } // while循环结束
            } catch (IOException e) { // 捕获IO异常
                SwingUtilities.invokeLater(() -> { // 在事件分发线程中执行
                    chatArea.append("与服务器的连接已断开\n"); // 显示断开连接消息
                }); // invokeLater结束
            } // try-catch块结束
        }); // 线程创建结束
        readerThread.setDaemon(true); // 设置为守护线程
        readerThread.start(); // 启动线程
    } // startMessageReader方法结束

    /**
     * 处理从服务器接收的消息方法
     * @param message 服务器消息
     */
    private void processServerMessage(String message) { // processServerMessage方法开始
        if (message.startsWith("MESSAGE:")) { // 处理公共消息
            String msgContent = message.substring(8); // 提取消息内容（去掉"MESSAGE:"前缀）
            if (!msgContent.startsWith("[" + username + "]:")) { // 只显示其他人的消息（不显示自己发送的消息）
                chatArea.append(msgContent + "\n"); // 显示消息到聊天区域
            } // if语句结束
        } else if (message.startsWith("PRIVATE:")) { // 处理私聊消息
            String msgContent = message.substring(8); // 提取消息内容（去掉"PRIVATE:"前缀）
            String[] parts = msgContent.split(":", 3); // 分割消息为三部分：发送者、接收者、消息内容
            if (parts.length == 3) { // 确保分割成功
                String fromUser = parts[0]; // 获取发送者
                String toUser = parts[1]; // 获取接收者
                String privateMessage = parts[2]; // 获取消息内容


                if(toUser.equals(username)){ // 确定这是发送给我的私聊消息
                    // 检查是否是实时消息(不是从数据库加载的)
                    boolean isRealTimeMessage = !message.contains("FROM_DB"); // 假设实时消息不包含FROM_DB标记

                    if(privateChatWindows.containsKey(fromUser)){ // 检查是否已打开私聊窗口
                        // 如果窗口已经打开,直接按统一格式(含时间)显示消息
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
                        String timeStr = sdf.format(new java.util.Date());
                        String display;
                        if(fromUser.equals(username)){
                            display = String.format("[我] %s: %s", timeStr, privateMessage);
                        } else {
                            display = String.format("[%s] %s: %s", fromUser, timeStr, privateMessage);
                        }
                        privateChatWindows.get(fromUser).appendMessage(display, true);

                        // 启动私聊窗口红色边框闪烁效果
//                        privateChatWindows.get(fromUser).startFlashingBorder();
                    } else { // 未打开私聊窗口
                        if(isRealTimeMessage){ // 如果是实时消息(不是从数据库加载的)
                            // 存储消息到待处理列表
                            if(!pendingPrivateChats.containsKey(fromUser)){ // 如果还没有该用户的待处理消息
                                // 创建新的私聊邀请
                                pendingPrivateChats.put(fromUser, new PrivateChatInvitation(fromUser));
                            }
                            pendingPrivateChats.get(fromUser).addMessage(privateMessage); // 添加消息到待处理列表
                        }
                        // 如果该发送者被设置为“抑制提示”（例如双方已清空记录），则不再触发未读提示与闪烁
                        if(!suppressNotifySenders.contains(fromUser)){ // 仅当不在抑制集合中时才提示
                            unreadPrivateCounts.put(fromUser, unreadPrivateCounts.getOrDefault(fromUser, 0) + 1); // 增加未读计数
                            if(!unreadPrivateSenders.contains(fromUser)){ // 如果发送者不在未读列表
                                unreadPrivateSenders.add(fromUser); // 添加到未读列表
                            }
                            startFlashingReceiveButton(); // 启动接收按钮闪烁效果
                            updateReceiveButtonText(); // 立即更新按钮计数
                        }

                    }
                }
//
//                } // if语句结束
            } // if语句结束
        } else if (message.startsWith("SYSTEM:")) { // 处理系统消息
            chatArea.append(message.substring(7) + "\n"); // 显示系统消息（去掉"SYSTEM:"前缀）
        } else if (message.startsWith("USERLIST:")) { // 处理用户列表更新
            String[] users = message.substring(9).split(","); // 分割用户列表（去掉"USERLIST:"前缀）
            userListModel.clear(); // 清空当前列表
            onlineUsers.clear(); // 清空在线用户列表
            for (String user : users) { // 遍历用户列表
                if (!user.isEmpty()) { // 检查用户是否非空
                    userListModel.addElement(user); // 添加用户到列表
                    onlineUsers.add(user); // 添加到在线用户列表
                } // if语句结束
            } // for循环结束

            // 刷新好友列表显示（更新在线状态）
            if (friendListScrollPane.isVisible()) { // 如果好友列表可见
                refreshFriendList(); // 刷新好友列表
            } // if语句结束
        } else if (message.startsWith("FRIEND_REQUEST:")) { // 处理好友请求
            String[] parts = message.substring(15).split(":"); // 分割好友请求消息（去掉"FRIEND_REQUEST:"前缀）
            if (parts.length >= 2) { // 确保分割成功
                String fromUser = parts[0]; // 获取发送请求的用户
                String action = parts[1]; // 获取动作类型

                if ("REQUEST".equals(action)) { // 如果是好友请求（实时在线）
                    // 在线请求：不影响顶部“新好友”按钮状态，仅弹出确认处理
                    int result = JOptionPane.showConfirmDialog(this, // 显示确认对话框
                            fromUser + " 想添加您为好友,是否同意?", // 对话框消息
                            "好友请求", // 对话框标题
                            JOptionPane.YES_NO_OPTION); // 是/否选项
                    boolean accepted = (result == JOptionPane.YES_OPTION); // 判断是否同意

                    // 处理好友请求
                    if (FriendDAOImpl.processFriendRequest(fromUser, username, accepted)) { // 调用DAO方法处理好友请求
                        if (accepted) { // 如果同意
                            JOptionPane.showMessageDialog(this, "已添加 " + fromUser + " 为好友", "成功", JOptionPane.INFORMATION_MESSAGE); // 显示成功信息
                            // 通知服务器，双方刷新好友列表
                            if (out != null) {
                                out.println("FRIEND_ACCEPTED:" + fromUser + ":" + username);
                            }
                            // 立刻本地刷新，确保当前窗口也能即时看到
                            refreshFriendList();
                        } else { // 如果拒绝
                            JOptionPane.showMessageDialog(this, "已拒绝 " + fromUser + " 的好友请求", "提示", JOptionPane.INFORMATION_MESSAGE); // 显示拒绝信息
                            if (out != null) {
                                out.println("FRIEND_REJECTED:" + fromUser + ":" + username);
                            }
                        } // if-else语句结束

                        // 刷新好友列表
                        if (friendListScrollPane.isVisible()) { // 如果好友列表可见
                            refreshFriendList(); // 刷新好友列表
                        } // if语句结束
                    } else { // 如果处理好友请求失败
                        JOptionPane.showMessageDialog(this, "处理好友请求失败", "错误", JOptionPane.ERROR_MESSAGE); // 显示错误信息
                    } // if-else语句结束
                } // if语句结束
            } // if语句结束
        } else if (message.startsWith("FRIEND_PENDING:")) { // 服务器推送的离线待处理请求（仅更新数量和闪烁）
            // 累加数量并更新顶部“新好友”按钮
            pendingFriendRequestCount += 1;
            updateAddFriendFlashAndText();
        } else if (message.startsWith("FRIEND_PENDING_LIST:")) { // 服务器返回待处理列表
            // 解析列表：FRIEND_PENDING_LIST:user1,user2,...
            String list = message.substring(20); // 提取用户列表字符串
            String[] users = list.isEmpty() ? new String[0] : list.split(","); // 拆分为数组
            if (users.length == 0) { // 如果没有待处理请求
                // 仅当本次列表是由用户主动点击查询触发时，才弹出“暂无”提示；
                // 对于处理结果后的自动刷新，不再弹出该提示，避免多余的一次弹窗
                if (pendingListRequestedByUser) { // 用户主动查询
                    JOptionPane.showMessageDialog(this, "暂无待处理的好友请求", "提示", JOptionPane.INFORMATION_MESSAGE); // 弹出提示
                } // if语句结束
                pendingFriendRequestCount = 0; // 重置计数
                updateAddFriendFlashAndText(); // 刷新顶部提示按钮
                // 重置来源标记
                pendingListRequestedByUser = false; // 重置用户请求标记
                pendingListAutoRefreshAfterDecision = false; // 重置自动刷新标记
            } else { // 存在待处理请求
                String selected = (String) JOptionPane.showInputDialog(
                        this,
                        "选择一条好友请求进行处理:",
                        "待处理好友请求",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        users,
                        users[0]
                );
                if (selected != null) {
                    int result = JOptionPane.showConfirmDialog(this,
                            "是否同意 " + selected + " 的好友请求?",
                            "处理好友请求",
                            JOptionPane.YES_NO_OPTION);
                    boolean accepted = (result == JOptionPane.YES_OPTION);
                    if (out != null) { // 检查输出流
                        pendingListAutoRefreshAfterDecision = true; // 标记接下来会收到一次用于刷新的自动返回
                        pendingListRequestedByUser = false; // 本次来源不再视为用户直接请求
                        out.println("FRIEND_PENDING_DECISION:" + selected + ":" + username + ":" + (accepted ? "YES" : "NO")); // 发送处理决定
                    } // if语句结束
                }
                // 非空列表处理完毕后，不在此处重置标记，等待服务器返回下一次列表时统一处理
            }
            // 若本次收到的是自动刷新且列表非空→保持静默；空→上面已根据来源决定是否提示
            // 最后，安全地清理来源标记：如果是自动刷新，这里统一清零，防止下次残留
            if (pendingListAutoRefreshAfterDecision) { // 若为自动刷新
                pendingListAutoRefreshAfterDecision = false; // 清理自动刷新标记
                pendingListRequestedByUser = false; // 也清理用户请求标记
            } // if语句结束
        } else if (message.equals("FRIEND_UPDATED")) { // 收到服务端提示刷新好友列表
            // 总是刷新好友列表（不再仅限于可见时），以便删除/添加后立即反映
            refreshFriendList();
            checkPendingFriendRequests();
        } else if(message.startsWith("CLEAR_GROUP_DISPLAY")){
            // 服务器确认已清除数据库记录,清空本地显示
            chatArea.setText(""); // 清空聊天区域内容
            JOptionPane.showMessageDialog(this,
                    "群聊消息记录已清除",
                    "成功",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if(message.startsWith("CLEAR_PRIVATE_DISPLAY:")){ // 收到服务端提示清空私聊显示（单方清除）
            String targetUser = message.substring(22); // 提取目标用户名 21
            // 清空对应私聊窗口的显示
            if(privateChatWindows.containsKey(targetUser)){ // 如果窗口已打开
                privateChatWindows.get(targetUser).clearChatArea(); // 调用私聊窗口的清空方法
            }
            JOptionPane.showMessageDialog(this,
                    "与 " + targetUser.replace(":", "") + " 的私聊记录已清除",
                    "成功",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if(message.startsWith("PAIR_FULLY_CLEARED:")){ // 新增：双方都清除了该会话
            String targetUser = message.substring(18); // 提取目标用户名
            suppressNotifySenders.add(targetUser); // 将该用户加入“提示抑制”集合，仅在双方清除后才抑制后续提示
        } else if(message.startsWith("OFFLINE_PRIVATE_NOTIFY:")){ // 处理离线私聊消息通知
            String[] parts = message.substring(23).split(":"); // 分割消息: 发送者: 数量
            if(parts.length == 2){ // 确保分割成功
                String sender = parts[0]; // 获取发送者
                int count = Integer.parseInt(parts[1]); // 获取消息数量
                System.out.println("收到来自 " + sender + " 的 " + count + " 条离线私聊消息" ); // 输出调试信息

                // 只在私聊窗口未打开时标记为未读
                if(!privateChatWindows.containsKey(sender)){
                    unreadPrivateCounts.put(sender, unreadPrivateCounts.getOrDefault(sender, 0) + count);
                    if(!unreadPrivateSenders.contains(sender)){
                        unreadPrivateSenders.add(sender);
                    }
                    // 启动闪烁效果
                    startFlashingReceiveButton(); // 启动接收按钮闪烁
                    updateReceiveButtonText(); // 更新按钮文本


                }else {
                    // 如果窗口已经打开，立即标记为已读
                    if(out != null){
                        out.println("MARK_PRIVATE_READ" + username + ":" + sender);
                    }
                }


                // 显示系统提示（可选）
//                chatArea.append("[系统] 您有来自 " + sender + " 的 " + count + " 条未读私聊消息\n"); // 显示系统提示
            }

        }




        // if-else if链结束

        chatArea.setCaretPosition(chatArea.getDocument().getLength()); // 自动滚动到底部
    } // processServerMessage方法结束

    /**
     * 打开私聊窗口方法
     * @param targetUser 目标用户
     */
    private void openPrivateChatWindow(String targetUser) { // openPrivateChatWindow方法开始
        if (privateChatWindows == null) { // 检查私聊窗口映射是否初始化
            privateChatWindows = new HashMap<>(); // 如果未初始化，则初始化
        } // if语句结束

        if (privateChatWindows.containsKey(targetUser)) { // 检查是否已打开私聊窗口
            privateChatWindows.get(targetUser).toFront(); // 将窗口带到前台
            privateChatWindows.get(targetUser).stopFlashingBorder(); // 停止闪烁，因为用户已经查看

            // 即使窗口已存在,也发送已读标记
            if(out != null){
                out.println("MARK_PRIVATE_READ:" + username + ":" + targetUser);
            }

            // 既然已打开，清零该用户的未读计数
            if(unreadPrivateCounts.containsKey(targetUser)){
                unreadPrivateCounts.remove(targetUser);
                updateReceiveButtonText();
            }

            // 打开窗口视为用户已重新关注该会话，移除“抑制提示”状态
            if(suppressNotifySenders.contains(targetUser)){ // 如果在抑制集合中
                suppressNotifySenders.remove(targetUser); // 移除抑制
            }

            return; // 直接返回
        } // if语句结束

        PrivateChatWindow privateWindow = new PrivateChatWindow(targetUser); // 创建新的私聊窗口
        privateChatWindows.put(targetUser, privateWindow); // 添加到私聊窗口映射
        privateWindow.setVisible(true); // 显示私聊窗口

        // 发送已读标记到服务器
        if(out != null){
            out.println("MARK_PRIVATE_READ:" + username + ":" + targetUser);
        }

        // 新增：首次打开该用户的私聊窗口时，移除“抑制提示”状态，后续新消息恢复按钮提示
        if(suppressNotifySenders.contains(targetUser)){ // 如果该用户处于抑制集合中
            suppressNotifySenders.remove(targetUser); // 移除抑制，使后续消息可再次提示
        }


        // 打开窗口后，不再重复追加待处理实时消息，以避免与数据库历史重复显示
        if(pendingPrivateChats.containsKey(targetUser)){
            pendingPrivateChats.remove(targetUser); // 清空该用户的待处理列表
        }

        // 处理离线消息的闪烁效果
        if(unreadPrivateSenders.contains(targetUser)){ // 如果该用户有未读消息
            // 启动私聊窗口的红色边框闪烁效果
            privateWindow.startFlashingBorder(); // 启动边框闪烁
            unreadPrivateSenders.remove(targetUser); // 从未读列表中移除
            // 打开即视为已读，清零未读计数
            if(unreadPrivateCounts.containsKey(targetUser)){
                unreadPrivateCounts.remove(targetUser);
            }
        }

        // 从未读列表中移除该发送者
//        if(unreadPrivateSenders.contains(targetUser)){ // 检查是否在未读列表中
//            unreadPrivateSenders.remove(targetUser); // 移除发送者
//
//        }

//
//        // 移除未读标记,因为用户已经打开窗口查看
//        if(unreadPrivateSenders.contains(targetUser)){ // 检查是否在未读列表中
//            unreadPrivateSenders.remove(targetUser); // 移除发送者
//        }
//
//        // 移除待处理邀请(如果有的话)
//        if(pendingPrivateChats.containsKey(targetUser)){ // 检查是否有待处理邀请
//            pendingPrivateChats.remove(targetUser); // 移除邀请
//        }


//        if (pendingPrivateChats.containsKey(targetUser)) { // 检查是否有待处理的私聊消息
//            PrivateChatInvitation invitation = pendingPrivateChats.get(targetUser); // 获取私聊邀请
//            for (String message : invitation.getMessages()) { // 遍历所有消息
//                privateWindow.appendMessage("[" + invitation.getFromUser() + "]: " + message); // 显示消息
//            } // for循环结束
//            pendingPrivateChats.remove(targetUser); // 从待处理映射中移除
//        } // if语句结束
//
//        // 新增：处理离线消息的闪烁效果
//        if (unreadPrivateSenders.contains(targetUser)) { // 如果该用户有未读消息
//            // 启动私聊窗口的红色边框闪烁效果
//            privateWindow.startFlashingBorder(); // 启动边框闪烁
//        } // if语句结束
//
//        // 从未读列表中移除该发送者
//        if (unreadPrivateSenders.contains(targetUser)) { // 检查是否在未读列表中
//            unreadPrivateSenders.remove(targetUser); // 移除发送者
//        } // if语句结束
//
//        updateReceiveButtonText(); // 更新按钮文本

        updateReceiveButtonText(); // 更新按钮文本

        // 如果没有未读消息了，停止闪烁
        if (pendingPrivateChats.isEmpty() && unreadPrivateSenders.isEmpty()) { // 检查是否没有未读消息
            stopFlashingReceiveButton(); // 停止闪烁
        } // if语句结束
    } // openPrivateChatWindow方法结束

    /**
     * 启动接收私聊按钮闪烁效果方法
     */
    private void startFlashingReceiveButton() { // startFlashingReceiveButton方法开始
        if (flashTimer != null && flashTimer.isRunning()) { // 如果已经在闪烁
            return; // 则直接返回
        } // if语句结束

        isPrivateButtonFlashing = true; // 设置闪烁状态为true
        updateReceiveButtonText(); // 确保计数是最新的

        // 创建定时器，每隔500毫秒切换一次边框颜色
        flashTimer = new Timer(500, e -> { // 创建定时器，使用Lambda表达式
            if (receivePrivateButton.getBorder() != null && // 检查边框是否存在
                    receivePrivateButton.getBorder() instanceof LineBorder) { // 检查边框类型
                LineBorder border = (LineBorder) receivePrivateButton.getBorder(); // 获取边框
                if (border.getLineColor().equals(Color.RED)) { // 如果当前是红色
                    receivePrivateButton.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2)); // 切换为灰色
                    receivePrivateButton.setForeground(Color.BLACK); // 切换文字颜色为黑色
                } else { // 如果当前不是红色
                    receivePrivateButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2)); // 切换为红色
                    receivePrivateButton.setForeground(Color.RED); // 切换文字颜色为红色
                } // if-else语句结束
            } else { // 如果边框不存在或不是LineBorder类型
                receivePrivateButton.setBorder(BorderFactory.createLineBorder(Color.RED, 2)); // 设置为红色边框
                receivePrivateButton.setForeground(Color.RED); // 设置文字颜色为红色
            } // if-else语句结束
        }); // 定时器创建结束

        flashTimer.start(); // 启动定时器
    } // startFlashingReceiveButton方法结束

    /**
     * 停止接收私聊按钮闪烁效果方法
     */
    private void stopFlashingReceiveButton() { // stopFlashingReceiveButton方法开始
        if (flashTimer != null && flashTimer.isRunning()) { // 如果定时器正在运行
            flashTimer.stop(); // 停止定时器
        } // if语句结束
        receivePrivateButton.setBorder(createLineBorder(Color.GRAY, 2)); // 恢复灰色边框
        receivePrivateButton.setForeground(Color.BLACK); // 恢复文字颜色为黑色
        isPrivateButtonFlashing = false; // 设置闪烁状态为false
    } // stopFlashingReceiveButton方法结束

    /**
     * 私聊邀请内部类
     */
    private class PrivateChatInvitation { // 私聊邀请内部类开始
        private String fromUser; // 发送者用户名
        private List<String> messages; // 存储多条消息的列表

        /**
         * 构造函数
         * @param fromUser 发送者用户名
         */
        public PrivateChatInvitation(String fromUser) { // 构造函数开始
            this.fromUser = fromUser; // 初始化发送者用户名
            this.messages = new ArrayList<>(); // 初始化消息列表为空ArrayList
        } // 构造函数结束

        /**
         * 添加消息方法
         * @param message 消息内容
         */
        public void addMessage(String message) { // addMessage方法开始
            this.messages.add(message); // 添加消息到列表
        } // addMessage方法结束

        /**
         * 获取发送者用户名方法
         * @return 发送者用户名
         */
        public String getFromUser() { // getFromUser方法开始
            return fromUser; // 返回发送者用户名
        } // getFromUser方法结束

        /**
         * 获取消息列表方法
         * @return 消息列表
         */
        public List<String> getMessages() { // getMessages方法开始
            return messages; // 返回消息列表
        } // getMessages方法结束

        /**
         * 检查是否有消息方法
         * @return 如果有消息返回true，否则返回false
         */
        public boolean hasMessages() { // hasMessages方法开始
            return !messages.isEmpty(); // 返回消息列表是否为空的反值
        } // hasMessages方法结束
    } // PrivateChatInvitation内部类结束

    /**
     * 私聊窗口内部类
     */
    private class PrivateChatWindow extends JFrame { // 私聊窗口内部类开始
        MessageDAOImpl messageDAO = new MessageDAOImpl();
        private String targetUser; // 目标用户
        private JTextArea chatArea; // 聊天区域
        private JTextField messageField; // 消息输入框
        private JButton sendButton; // 发送按钮
        private Timer borderFlashTimer; // 声明边框闪烁定时器
        private boolean isBorderFlashing = false; // 声明边框闪烁状态标志
        private String lastAppendedText = null; // 最近一次追加的文本
        private long lastAppendAtMs = 0L; // 最近一次追加的时间戳
        private boolean hasAcknowledgedNonFriendWarning = false; // 新增：是否已在本窗口会话中确认“非好友关系”提示（仅显示一次）




        /**
         * 构造函数
         * @param targetUser 目标用户
         */
        public PrivateChatWindow(String targetUser) { // 构造函数开始

            messageDAO.purgeAllFullyDeletedPrivateMessages();

            this.targetUser = targetUser; // 初始化目标用户

            setTitle("与 " + targetUser + " 的私聊"); // 设置窗口标题
            setSize(500, 400); // 设置窗口大小
            setLocationRelativeTo(ChatClient5.this); // 设置窗口位置相对于主窗口
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // 设置关闭操作为销毁窗口

            // 新增：初始化窗口边框
            getRootPane().setBorder(BorderFactory.createLineBorder(Color.GRAY, 2)); // 设置默认灰色边框

            initializeUI2(); // 调用初始化UI方法

            // 新增: 打开窗口时加载历史记录
            loadChatHistory(); // 加载聊天历史记录

            addWindowListener(new WindowAdapter() { // 添加窗口监听器

                public void windowOpened(WindowEvent e) {
                    // 窗口打开时发送已读标记
                    if (ChatClient5.this.out != null) {
                        ChatClient5.this.out.println("MARK_PRIVATE_READ:" + ChatClient5.this.username + ":" + targetUser);
                    }
                }

                @Override // 重写父类方法
                public void windowClosed(WindowEvent e) { // 窗口关闭时触发
                    privateChatWindows.remove(targetUser); // 从私聊窗口映射中移除
                    // 窗口关闭时确保发送已读标记
                    if(ChatClient5.this.out != null){
                        ChatClient5.this.out.println("MARK_PRIVATE_READ:" + ChatClient5.this.username + ":" + targetUser);
                    }
                    // 重置“非好友关系”提示标记，使下次打开该对话时首次发送再次提示一次
                    hasAcknowledgedNonFriendWarning = false; // 下次打开窗口重新提示一次


                } // windowClosed方法结束
            }); // 窗口监听器结束

            // 新增：添加窗口焦点监听器，获得焦点时停止闪烁
            addWindowFocusListener(new WindowAdapter() { // 添加窗口焦点监听器
                @Override // 重写父类方法
                public void windowGainedFocus(WindowEvent e) { // 窗口获得焦点时触发
                    stopFlashingBorder(); // 停止边框闪烁效果
                    // 获得焦点时发送已读标记
                    if (ChatClient5.this.out != null) {
                        ChatClient5.this.out.println("MARK_PRIVATE_READ:" + ChatClient5.this.username + ":" + targetUser);
                    }
                } // windowGainedFocus方法结束
            }); // 窗口焦点监听器结束
        } // 构造函数结束


        /**
         * 从数据库加载聊天历史记录
         */
        private void loadChatHistory() {
            try{
                System.out.println("正在加载与 " + targetUser + " 的聊天记录...");
                // 使用MessageDAO从数据库加载私聊历史记录
                List<com.nan.entity.PrivateMessage> history = messageDAO.getPrivateMessagesBetweenUsers(ChatClient5.this.username, targetUser);

                System.out.println("查询到历史记录条数:" + (history != null ? history.size() : 0)); // 调试信息


                if(history != null && !history.isEmpty()) { // 如果有历史记录
                    for(com.nan.entity.PrivateMessage msg : history){ // 遍历所有消息
                    // 检查消息是否被当前用户删除
                        boolean isDeleted = false; // 初始化删除状态为false
                        if(ChatClient5.this.username.equals(msg.getSender())){ // 如果当前用户是发送者
                            isDeleted = msg.isDeletedBySender(); // 获取发送者删除状态
                        } else { // 如果当前用户是接收者
                            isDeleted = msg.isDeletedByReceiver(); // 获取接收者删除状态
                        }

                        System.out.println("消息ID: " + msg.getId() + ", 发送者: " + msg.getSender() +
                                ", 删除状态: " + isDeleted); // 调试信息

                        // 如果消息没有被当前用户删除,则显示
                        if(!isDeleted){ // 检查消息未被删除
                            String sender = msg.getSender(); // 获取发送者
                            String content = msg.getMessage(); // 获取消息内容// 修正  使用getMessage(),而不是getContent

                            java.util.Date timestamp = msg.getTimestamp(); // 获取时间戳

                            String displayMsg = formatMessage(sender, content, timestamp); // 格式化消息

                            // 使用新的appendMessage方法,标记为历史消息(false)
                            appendMessage(displayMsg, false); // 调用新方法, 传入false表示历史记录
//                            chatArea.append(displayMsg + "\n"); // 添加到聊天区域
                        }
                    }
                    chatArea.setCaretPosition(chatArea.getDocument().getLength()); // 滚动到底部

                    // 新增: 在加载完历史记录后,检查是否有未读消息并启动闪烁
                    if(ChatClient5.this.unreadPrivateSenders.contains(targetUser)){ // 如果该用户有未读消息
                        startFlashingBorder(); // 启动边框闪烁
                    }

                } else{ // 如果没有历史记录
                    System.out.println("未找到历史记录或记录为空"); // 输出调试信息
                }
            } catch (Exception e){
                System.err.println("加载私聊历史记录失败: " + e.getMessage()); // 输出错误信息
            }
        }

        /**
         * 格式化消息显示
         * @param sender
         * @param content
         * @param timestamp
         * @return
         */
        private String formatMessage(String sender, String content, java.util.Date timestamp) {
            String timeStr = formatTimestamp(timestamp);

            if(sender.equals(username)){
                return String.format("[我] %s: %s", timeStr, content);
            } else {
                return String.format("[%s] %s: %s", sender, timeStr, content);
            }
        }

        /**
         * 格式化时间戳
         * @param timestamp
         * @return
         */
        private String formatTimestamp(java.util.Date timestamp) {
            if(timestamp == null) return "";
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss");
            return sdf.format(timestamp);
        }



        /**
         * 初始化UI组件方法
         */
        private void initializeUI2() { // initializeUI2方法开始
            JPanel mainPanel = new JPanel(new BorderLayout()); // 创建主面板，使用边界布局

            chatArea = new JTextArea(); // 实例化聊天文本区域
            chatArea.setEditable(false); // 设置聊天区域为只读
            JScrollPane scrollPane = new JScrollPane(chatArea); // 创建滚动面板包装聊天区域

            // 创建私聊窗口的右键菜单
            JPopupMenu privateChatPopupMenu = createPrivateChatPopupMenu();// 创建右键菜单
            // 为私聊聊天区域添加鼠标监听器
            chatArea.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    if(e.isPopupTrigger()){ // 检查是否是弹出菜单触发事件
                        privateChatPopupMenu.show(e.getComponent(), e.getX(), e.getY()); // 显示菜单

                    }
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if(e.isPopupTrigger()){ // 检查鼠标按下时是否触发弹出菜单
                        privateChatPopupMenu.show(e.getComponent(), e.getX(), e.getY()); // 显示菜单
                    }
                }
            });


            JPanel bottomPanel = new JPanel(new BorderLayout()); // 创建底部面板，使用边界布局
            messageField = new JTextField(); // 实例化消息输入框
            sendButton = new JButton("发送"); // 实例化发送按钮

            // 新增: 设置私聊窗口发送按钮样式,与群聊发送按钮保持一致
            sendButton.setBackground(new Color(0,153,255)); // 设置按钮背景颜色为蓝色
            sendButton.setForeground(Color.WHITE); // 设置按钮文字颜色为白色
            sendButton.setFocusPainted(false); // 取消焦点绘制效果

            bottomPanel.add(messageField, BorderLayout.CENTER); // 添加消息输入框到底部面板中心
            bottomPanel.add(sendButton, BorderLayout.EAST); // 添加发送按钮到底部面板东部

            mainPanel.add(scrollPane, BorderLayout.CENTER); // 添加滚动面板到主面板中心
            mainPanel.add(bottomPanel, BorderLayout.SOUTH); // 添加底部面板到主面板南部

            add(mainPanel); // 将主面板添加到窗口

            sendButton.addActionListener(e -> sendPrivateMessage()); // 发送按钮点击事件
            messageField.addActionListener(e -> sendPrivateMessage()); // 回车键发送消息
        } // initializeUI2方法结束


        /**
         * 创建私聊窗口右键菜单
         */
        private JPopupMenu createPrivateChatPopupMenu(){
            JPopupMenu popupMenu = new JPopupMenu(); // 创建弹出菜单实例

            JMenuItem clearHistoryItem = new JMenuItem("清除消息记录"); // 创建清除记录菜单项
            clearHistoryItem.addActionListener(e -> clearPrivateHistory()); // 添加点击事件监听器

            popupMenu.add(clearHistoryItem); // 将菜单项添加到弹出菜单
            return popupMenu; // 返回创建的弹出菜单

        }

        /**
         * 清除私聊历史记录方法
         */
        private void clearPrivateHistory(){
            int result = JOptionPane.showConfirmDialog(this, // 显示确认对话框
                    "确定要清除与 " + targetUser +" 的私聊消息记录吗？此操作不会影响对方的消息记录", // 提示信息
                    "清除私聊记录", // 对话框标题
                    JOptionPane.YES_NO_OPTION, //  是/否选项
                    JOptionPane.WARNING_MESSAGE); // 警告图标
            if(result == JOptionPane.YES_OPTION){ // 用户选择"是"
                if(ChatClient5.this.out != null){ // 检查主窗口的输出流是否有效
                    // 发送清除私聊记录命令到服务器
                    ChatClient5.this.out.println("CLEAR_PRIVATE_HISTORY:" + ChatClient5.this.username + ":" + targetUser);
                    chatArea.setText("");
                }
            }
        }

        /**
         * 清空聊天区域显示方法(供服务器调用)
         */
        public void clearChatArea(){
            // 在EDT中执行UI更新
            SwingUtilities.invokeLater(() -> {
                chatArea.setText(""); // 清空聊天区域内容
                // 清空后可以添加一条系统提示
                chatArea.append("--- 聊天记录已清除 ---");
            });
        }

        /**
         * 启动私聊窗口红色边框闪烁效果
         */
        public void startFlashingBorder() { // startFlashingBorder方法开始
            if (borderFlashTimer != null && borderFlashTimer.isRunning()) { // 如果已经在闪烁
                return; // 直接返回
            } // if语句结束

            isBorderFlashing = true; // 设置闪烁状态为true

            // 创建定时器，每隔500毫秒切换一次边框颜色
            borderFlashTimer = new Timer(500, e -> { // 创建定时器，使用Lambda表达式
                SwingUtilities.invokeLater(() -> { // 在EDT中执行UI更新
                    if (getRootPane().getBorder() != null && // 检查边框是否存在
                            getRootPane().getBorder() instanceof LineBorder) { // 检查边框类型
                        LineBorder border = (LineBorder) getRootPane().getBorder(); // 获取边框
                        if (border.getLineColor().equals(Color.RED)) { // 如果当前是红色
                            getRootPane().setBorder(BorderFactory.createLineBorder(Color.GRAY, 2)); // 切换为灰色
                        } else { // 如果当前不是红色
                            getRootPane().setBorder(BorderFactory.createLineBorder(Color.RED, 2)); // 切换为红色
                        } // if-else语句结束
                    } else { // 如果边框不存在或不是LineBorder类型
                        getRootPane().setBorder(BorderFactory.createLineBorder(Color.RED, 2)); // 设置为红色边框
                    } // if-else语句结束
                }); // SwingUtilities.invokeLater结束
            }); // 定时器创建结束

            borderFlashTimer.start(); // 启动定时器
        } // startFlashingBorder方法结束

        /**
         * 停止私聊窗口红色边框闪烁效果
         */
        public void stopFlashingBorder() { // stopFlashingBorder方法开始
            if (borderFlashTimer != null) { // 如果定时器存在
                borderFlashTimer.stop(); // 停止定时器
                borderFlashTimer = null; // 清空定时器引用
            } // if语句结束
            isBorderFlashing = false; // 设置闪烁状态为false
            SwingUtilities.invokeLater(() -> { // 在EDT中执行UI更新
                getRootPane().setBorder(BorderFactory.createLineBorder(Color.GRAY, 2)); // 恢复默认灰色边框
            }); // SwingUtilities.invokeLater结束
        } // stopFlashingBorder方法结束


        /**
         * 发送私聊消息方法
         */
        private void sendPrivateMessage() { // sendPrivateMessage方法开始
            String message = messageField.getText().trim(); // 获取消息内容并去除首尾空格
            if (!message.isEmpty() && ChatClient5.this.out != null) { // 检查消息是否非空且输出流有效

                // 检查是否是好友：仅在本窗口会话首次发送且非好友时提示一次
                if (!FriendDAOImpl.areFriends(ChatClient5.this.username, targetUser) // 判断双方不是好友
                        && !hasAcknowledgedNonFriendWarning) { // 且尚未在本窗口确认过提示
                    int result = JOptionPane.showConfirmDialog(this, // 显示确认对话框
                            "您和 " + targetUser + " 不是好友关系,是否继续发送消息?", // 对话框消息
                            "非好友关系", // 对话框标题
                            JOptionPane.YES_NO_OPTION); // 是/否选项
                    if (result != JOptionPane.YES_OPTION) { // 如果选择“否”，则不发送
                        return; // 直接返回，保持下次发送仍会再次提示（直到选择“是”）
                    } // if语句结束
                    hasAcknowledgedNonFriendWarning = true; // 选择“是”后标记为已确认，本窗口后续不再提示
                } // if语句结束

                // 自己发送的消息也按统一格式带时间戳显示
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm:ss"); // 创建时间格式化器
                String timeStr = sdf.format(new java.util.Date()); // 获取当前时间字符串
                appendMessage(String.format("[我] %s: %s", timeStr, message)); // 在私聊窗口中显示消息
                ChatClient5.this.out.println("PRIVATE:" + targetUser + ":" + message); // 发送私聊消息到服务器
                messageField.setText(""); // 清空输入框
            } // if语句结束
        } // sendPrivateMessage方法结束


        /**
         * 专门用于实时消息的显示方法（兼容旧代码）
         * @param message 消息内容
         */
        public void appendMessage(String message){
            // 调用新方法,标记为实时消息
            appendMessage(message, true); // 调用新方法, 传入true标识实时消息
        }


        /**
         * 生成消息的唯一标识键
         * @param message 消息内容
         * @return 消息唯一标识
         */
        private String generateMessageKey(String message){
            // 已不再使用基于集合的全局去重，这里保留占位
            return message;
        }




        /**
         * 添加消息到聊天区域方法
         * @param message 消息内容
         */
        public void appendMessage(String message, boolean isRealtime) { // appendMessage方法开始
            long now = System.currentTimeMillis();
            // 仅抑制1秒内连续重复的相同文本，允许内容相同的多次发送在稍后再次显示
            if (lastAppendedText != null && lastAppendedText.equals(message) && (now - lastAppendAtMs) < 1000) {
                return;
            }
            lastAppendedText = message;
            lastAppendAtMs = now;

            chatArea.append(message + "\n"); // 追加消息到聊天区域
            chatArea.setCaretPosition(chatArea.getDocument().getLength()); // 自动滚动到底部

            // 如果是实时消息,启动闪烁效果提醒用户
//            if(isRealtime){ // 检查是否为实时消息
//                startFlashingBorder(); // 启动边框闪烁效果
//            }


//            chatArea.append(message + "\n"); // 追加消息到聊天区域
//            chatArea.setCaretPosition(chatArea.getDocument().getLength()); // 自动滚动到底部
        } // appendMessage方法结束
    } // PrivateChatWindow内部类结束








    /**
     * 主方法
     * @param args 命令行参数
     */
    public static void main(String[] args) { // main方法开始


        SwingUtilities.invokeLater(() -> new ChatClient5()); // 在事件分发线程中启动第一个客户端
//        SwingUtilities.invokeLater(() -> new ChatClient5()); // 在事件分发线程中启动第二个客户端
//        SwingUtilities.invokeLater(() -> new ChatClient5()); // 在事件分发线程中启动第三个客户端
    } // main方法结束






} // ChatClient4类结束