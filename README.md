<div align="center">
  <img src="./docs/icon.svg" width="116" height="116" alt="留光 App Icon" />

  # 留光 (Liuguang)

  **将人生中的闪耀瞬间，铸造为可触摸、可翻转的 3D 全息典藏记忆卡。**  
  *Capture life's shining moments as interactive 3D holographic collector cards on Android.*

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white" alt="Platform" />
    <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose" />
    <img src="https://img.shields.io/badge/Release-v2.0.0-FFB800" alt="Release" />
    <img src="https://img.shields.io/badge/AI%20Generated-For%20Fun-FF5C4B" alt="AI Generated" />
    <img src="https://img.shields.io/badge/License-MIT-F4F4F5" alt="License" />
  </p>
</div>

> [!NOTE]
> **声明 / Disclaimer**：本项目代码、图标与文档均由 **AI 辅助生成，仅供个人学习交流与娱乐把玩（AI-generated, for entertainment & learning purposes only）**，不涉及任何商业用途。

---

## 项目简介

**留光 (Liuguang)** 是一款基于 **Kotlin + Jetpack Compose** 原生开发的 Android 全息记忆典藏卡应用。灵感源自赛事纪念铭牌与高阶实体收藏卡工艺，将照片、时间地点、心情天气、手写签名与背后的故事，融合进一张拥有**真实金属菱格折射、彩虹棱镜流光与重力物理交互**的数字藏品卡片中。

无论是旅途中的橘子海日落、演唱会漫天星河，还是人生的重要里程碑，都可以定制专属稀有度与成色编号，放进私密而纯粹的掌上暗黑展柜。

---

## 核心特性

### 1. 六大稀有度全息光学渲染
基于 Compose `Canvas` 与 `drawWithCache` 离屏着色的多层光学叠加管线，实时渲染金属底纹、斜向高光扫掠、全息防伪圆章与虹彩描边：
- **璀璨金 (`GOLD • 非凡绝伦`)**：皇家香槟流金菱格底纹 + 24K 流金相框 + 彩虹全息描边
- **隐秘红 (`COVERT • 传世隐秘`)**：炽焰绯红金属底纹 + 赤金流光相框
- **保密粉 (`CLASSIFIED • 珍稀保密`)**：霓虹品红玫瑰金菱格 + 紫粉流光折射
- **受限紫 (`RESTRICTED • 典藏受限`)**：星云暗紫金属菱格 + 电光紫全息干涉
- **稀有蓝 (`MIL-SPEC • 精选稀有`)**：深海钴蓝金属菱格 + 冰蓝镜面高光
- **棱镜彩 (`PRISMATIC • 永恒璀璨`)**：极光珍珠底纹 + 全幅七彩棱镜全息流光
- 支持 **闪耀成色值 (`0.000100 ~ 0.999900`)** 调节与五段光谱成色游标、独立典藏编号铸造。

### 2. 重力校准级 3D 陀螺仪与双面翻转交互
- **无万向节锁重力感应 (`Tilt`)**：基于重力矢量（`TYPE_GRAVITY`）实现水平零点校准，平放桌面稳如镜面，倾斜手机即可实时驱动卡片 3D 透视倾角与全息流光位移；退至后台自动解绑传感器以实现零待机功耗。
- **丝滑双槽切换舞台**：共享舞台级 3D 倾斜状态与无裁切双槽弹簧过渡引擎，倾斜状态下快速切换卡片依然顺滑自然、无闪白与边角裁切。
- **定向双击 3D 翻面**：根据双击落点（左/右半区）触发符合直觉的 `±180°` 3D 翻转动画。卡片背面采用黑曜石菱格全息底纹与虹彩描边，优雅承载无框精排的记忆故事（60 字凝练寄语）。
- **全屏沉浸检视**：单击卡片进入全屏放大检视模式，支持手指任意角度拖拽把玩与翻面查看。

### 3. 四大场景预设与 1:1 贝塞尔手写签名
- **照片构图与意境插画**：支持系统相册选图、EXIF 方向自动校正、无损缩放与偏移微调；未上传照片时内置 4 幅矢量意境插画（橘子海日落、漫天星河、日照金山、春日樱吹雪）。
- **四大记忆模板预设**：内置 **生活高光 / 旅行足迹 / 挚爱纪念 / 荣耀时刻** 四套主题预设，配备日历选择器（`MM/dd`）与心情、天气快捷标签，所有字段标签与内容均可自由编辑。
- **手写签名画板**：内置 `3.4 : 1` 等比锁定的二阶贝塞尔平滑手写画板，在卡面实现 1:1 无畸变金属烫印签名还原。

### 4. 记忆展墙与高清无损导出
- **记忆墙 (`Wall`) & 高光精选 (`Highlights`)**：支持按六大稀有度筛选、快速检视、二次编辑与管理。
- **高清 PNG 保存与分享**：一键渲染平展无透视畸变的高清圆角全息卡片，直存系统相册 `Pictures/ShiningMemory` 或调用系统分享面板。

---

## 技术栈与架构

- **开发语言**：Kotlin `2.0.21`
- **UI 框架**：Jetpack Compose (BOM `2024.10.01`) + Material 3 + Apple G2 连续曲率圆角体系 (`AppleContinuousCornerShape`)
- **图形与动效**：Compose `Canvas`、`Brush` 多重渐变着色器、`graphicsLayer` 3D 相机透视变换、`Animatable` 物理弹簧动画
- **传感器交互**：Android `SensorManager` (`TYPE_GRAVITY` / 低通滤波 `TYPE_ACCELEROMETER`) + `LifecycleEventObserver` 生命周期感知功耗控制
- **数据与存储**：`kotlinx-serialization-json` 本地持久化、`LruCache` 内存图片缓存、`MediaStore` 分区存储导出与 `FileProvider` 安全分享

```text
app/src/main/java/com/shiningmemory/cards/
├── MainActivity.kt                  # 沉浸式边到边暗黑展柜入口
├── data/
│   ├── MemoryRepository.kt          # 本地 JSON 持久化与历史版本数据迁移
│   └── PhotoStorage.kt              # EXIF 照片导入、LruCache 与高清 PNG 导出分享
├── model/
│   ├── CardRarity.kt                # 六大稀有度配色与全息光学参数定义
│   └── MemoryCard.kt                # 卡片数据模型、四大场景预设与示例卡片
└── ui/
    ├── MainViewModel.kt             # 状态管理与同步图片预热
    ├── components/
    │   ├── HolographicMemoryCard.kt # 3D 正反双面全息卡片核心渲染与手势引擎
    │   ├── ProceduralMemoryArt.kt   # 内置程序化意境插画绘制
    │   ├── SignaturePadDialog.kt    # 3.4:1 等比贝塞尔平滑手写签名板
    │   └── TiltSensorController.kt  # 重力矢量校准陀螺仪控制器
    ├── screens/
    │   ├── MainShowcaseScreen.kt    # 主展柜双槽无裁切切换舞台与全屏检视弹窗
    │   ├── CardWallScreen.kt        # 记忆墙与高光精选稀有度筛选视图
    │   └── CardEditorScreen.kt      # 卡片铸造与全字段可视化编辑器
    └── theme/
        └── AppleContinuousCornerShape.kt # G2 连续曲率圆角几何实现
```

---

## 构建与安装

### 环境要求
- **JDK**：17 及以上
- **Android SDK**：`compileSdk 35`（最低支持 Android 8.0 / `minSdk 26`）

### 命令行构建
```bash
# 克隆仓库
git clone https://github.com/yuban6125/liuguang.git
cd liuguang

# 编译 Release 安装包 (Windows PowerShell)
.\gradlew.bat assembleRelease

# 编译 Release 安装包 (macOS / Linux)
./gradlew assembleRelease
```
编译产物位于 `app/build/outputs/apk/release/`；也可以直接前往仓库的 [**Releases**](https://github.com/yuban6125/liuguang/releases) 页面下载最新编译好的 `留光-v2.0.0.apk` 安装体验。

---

## 说明与开源协议

- 本项目由 **AI 生成，仅供娱乐与技术学习交流**。
- 基于 [MIT License](./LICENSE) 开源，欢迎 Star 与 Fork。
