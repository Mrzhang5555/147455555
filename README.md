# 原子工作台 Android 项目源码

类似 vivo OriginOS 原子工作台的多窗口实时渲染系统架构工程。

### 核心特性
1. **零拉伸点对点映射**：`AtomicTextureViewport` 使用 Matrix 动态纠正视口宽高比，彻底避免拉伸变形。
2. **多 Display 并发渲染**：基于 `DisplayManager.createVirtualDisplay` 建立独立虚拟硬件通道，挂载独立任务栈。
3. **无缝平滑切换**：主副屏平滑缩放与位置插值，避免销毁/重建 View 引起的黑屏或掉帧。
4. **防后台冻结**：配置 `FLAG_ACTIVITY_MULTIPLE_TASK` 及 Presentation 模式保障多窗口高帧率运行。