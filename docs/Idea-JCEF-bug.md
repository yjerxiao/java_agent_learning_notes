# idea预览md文档报错JCEF连接失败
## 问题描述
平台：mac M1  
IDEA版本：2021.3.2  
系统版本：Tahoe 26.7.3  
问题：idea预览md文档随机几分钟时间报错“JCEF process was disconnected”
## 修复尝试（未能解决）
1. 确认插件启用：检查并确保 Web Browser (JCEF) 插件处于勾选状态。
2. 禁用 GPU 加速：在自定义属性中添加 ide.browser.jcef.gpu.disable=true。
3. 禁用沙箱：添加 ide.browser.jcef.sandbox.enable=false。
4. 清理缓存：执行 Invalidate Caches，仅勾选“Delete embedded browser engine cache and cookies”。
5. 更换 Boot Java Runtime：尝试列表中的标准版本（非 fastdebug、含 JCEF 的运行时）。
## 问题分析
参考：https://youtrack.jetbrains.com/issue/JBR-10027/Intermittent-crashes-of-cefserver
1. 核心问题可能在于CefServer.connect()方法。  
2. 线程池核心 3 个、最大 10 个，60 秒 keep-alive，工作队列是 SynchronousQueue  
3. 线程工厂封装了worker，当非核心线程空闲60秒后正常退出，触发了onCefHandlersThreadFinished() → onDisconnected(null) → disconnect()，把两个 RPC 传输关掉、把 handlers server 停掉。cef_server 因为客户端走了，也跟着退出了 
4. 空闲线程超时 → 线程正常结束 → 误触发断开回调 → 整个连接被关闭
## 临时解决方案
参考：https://youtrack.jetbrains.com/issue/IJPL-244158/Markdown-preview-blank-after-idle-JCEF-java-client-disconnects-from-cefserver
1. idea注册表Registry中将ide.browser.jcef.out-of-process.enabled关掉，重启idea
2. 这样让Chromium内核直接跑在jvm上
3. 缺点：会增加jvm内存占用，网页渲染问题可能会导致ide崩溃，轻度使用没有问题

