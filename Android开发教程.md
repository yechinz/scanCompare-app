# Android 扫码对比应用开发教程

## 目录

1. [项目概述](#1-项目概述)
2. [开发环境搭建](#2-开发环境搭建)
3. [项目结构详解](#3-项目结构详解)
4. [核心功能实现](#4-核心功能实现)
5. [UI设计与实现](#5-ui设计与实现)
6. [相机扫码功能](#6-相机扫码功能)
7. [动画效果实现](#7-动画效果实现)
8. [屏幕自适应](#8-屏幕自适应)
9. [APK打包与发布](#9-apk打包与发布)
10. [签名密钥详解](#10-签名密钥详解)
11. [安装部署指南](#11-安装部署指南)
12. [应用图标配置](#12-应用图标配置)
13. [启动页（Splash）实现](#13-启动页splash实现)
14. [常见问题与解决方案](#14-常见问题与解决方案)
15. [版本配套方案](#15-版本配套方案)

---

## 1. 项目概述

### 1.1 功能需求

本应用实现条码/二维码对比功能：
- **相机扫码**：使用设备相机实时扫描条码
- **扫码枪输入**：支持外接扫码枪通过键盘输入
- **对比验证**：比较两个条码是否匹配，显示动画结果

### 1.2 技术栈

| 技术 | 用途 |
|------|------|
| Java | 主要开发语言 |
| CameraX | 相机预览和图像捕获 |
| ML Kit | 条码识别（Google机器学习套件） |
| Material Design | UI组件库 |

---

## 2. 开发环境搭建

### 2.1 安装 Android Studio

1. 下载地址：https://developer.android.com/studio
2. 安装后启动，下载必要的 SDK 组件
3. 配置 JDK 路径（需要 JDK 11 或更高版本）

### 2.2 创建新项目

```
File → New → New Project
→ Empty Activity
→ Name: CodeCompare
→ Package name: com.yc.codecompare
→ Language: Java
→ Minimum SDK: API 24 (Android 7.0)
```

### 2.3 项目配置文件

#### build.gradle (Project级)

```gradle
plugins {
    id 'com.android.application' version '7.1.2' apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

#### build.gradle (Module级)

```gradle
plugins {
    id 'com.android.application'
}

android {
    compileSdk 32

    defaultConfig {
        applicationId "com.yc.codecompare"
        minSdk 24
        targetSdk 32
        versionCode 1
        versionName "1.0"
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.8.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // CameraX
    def camerax_version = "1.2.3"
    implementation "androidx.camera:camera-core:${camerax_version}"
    implementation "androidx.camera:camera-camera2:${camerax_version}"
    implementation "androidx.camera:camera-lifecycle:${camerax_version}"
    implementation "androidx.camera:camera-view:${camerax_version}"
    
    // ML Kit 条码扫描
    implementation 'com.google.mlkit:barcode-scanning:17.2.0'
}
```

---

## 3. 项目结构详解

```
app/
├── src/main/
│   ├── java/com/yc/codecompare/
│   │   ├── MainActivity.java      # 主界面逻辑
│   │   └── ScanActivity.java      # 扫码界面逻辑
│   │
│   ├── res/
│   │   ├── drawable/              # 图形资源
│   │   │   ├── bg_card.xml        # 卡片背景
│   │   │   ├── bg_input.xml       # 输入框背景
│   │   │   ├── ic_result_success.xml  # 成功图标
│   │   │   └── ic_result_error.xml    # 错误图标
│   │   │
│   │   ├── layout/                # 布局文件
│   │   │   ├── activity_main.xml  # 主界面布局
│   │   │   └── activity_scan.xml  # 扫码界面布局
│   │   │
│   │   ├── anim/                  # 动画资源
│   │   │   ├── anim_success.xml   # 成功动画
│   │   │   └── anim_error.xml     # 错误动画
│   │   │
│   │   ├── values/                # 值资源
│   │   │   ├── colors.xml         # 颜色定义
│   │   │   ├── strings.xml        # 文本资源
│   │   │   └── themes.xml         # 主题样式
│   │   │
│   │   └── mipmap/                # 应用图标
│   │
│   └── AndroidManifest.xml        # 应用清单
│
└── build.gradle                   # 模块构建配置
```

---

## 4. 核心功能实现

### 4.1 MainActivity 核心逻辑

```java
public class MainActivity extends AppCompatActivity {

    // 视图组件
    private EditText etCode1, etCode2;
    private ImageView ivResultIcon;
    private TextView tvResultText;
    
    // 数据
    private String code1 = "";
    private String code2 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();      // 初始化视图
        setupListeners(); // 设置监听器
    }

    // 对比逻辑
    private void performCompare() {
        boolean isMatch = code1.equals(code2);
        
        if (isMatch) {
            // 显示成功状态 + 动画
            ivResultIcon.setImageResource(R.drawable.ic_result_success);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.anim_success);
            ivResultIcon.startAnimation(anim);
        } else {
            // 显示错误状态 + 动画
            ivResultIcon.setImageResource(R.drawable.ic_result_error);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.anim_error);
            ivResultIcon.startAnimation(anim);
        }
    }
}
```

### 4.2 文本输入监听

```java
etCode1.addTextChangedListener(new TextWatcher() {
    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        code1 = s.toString().trim();
        updateUI(); // 更新界面状态
    }
    
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
    
    @Override
    public void afterTextChanged(Editable s) {}
});
```

### 4.3 Activity结果处理

使用现代的 ActivityResultLauncher API：

```java
private final ActivityResultLauncher<Intent> scanLauncher = registerForActivityResult(
    new ActivityResultContracts.StartActivityForResult(),
    result -> {
        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
            String scanResult = result.getData().getStringExtra("scan_result");
            // 处理扫描结果
        }
    }
);

// 启动扫码
Intent intent = new Intent(this, ScanActivity.class);
scanLauncher.launch(intent);
```

---

## 5. UI设计与实现

### 5.1 颜色资源 (colors.xml)

采用黑白灰色系，简洁专业：

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 主色调 -->
    <color name="primary">#1a1a1a</color>
    <color name="background">#f5f5f5</color>
    <color name="surface">#ffffff</color>
    
    <!-- 文字色 -->
    <color name="text_primary">#1a1a1a</color>
    <color name="text_secondary">#666666</color>
    <color name="text_hint">#999999</color>
    
    <!-- 状态色 -->
    <color name="success">#22c55e</color>
    <color name="error">#ef4444</color>
    
    <!-- 边框 -->
    <color name="border">#e5e5e5</color>
</resources>
```

### 5.2 形状资源 (drawable)

#### 卡片背景

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
        android:shape="rectangle">
    <solid android:color="#ffffff" />
    <corners android:radius="16dp" />
    <stroke android:width="1dp" android:color="#e5e5e5" />
</shape>
```

#### 输入框背景

```xml
<shape android:shape="rectangle">
    <solid android:color="#f5f5f5" />
    <corners android:radius="12dp" />
    <stroke android:width="1.5dp" android:color="#e5e5e5" />
</shape>
```

### 5.3 布局文件 (activity_main.xml)

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/background">

    <ScrollView
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:fillViewport="true">

        <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

            <!-- 结果卡片 - 优先展示 -->
            <LinearLayout
                    android:id="@+id/resultCard"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_result_waiting"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:padding="32dp">

                <ImageView
                        android:id="@+id/ivResultIcon"
                        android:layout_width="80dp"
                        android:layout_height="80dp" />

                <TextView
                        android:id="@+id/tvResultText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:textSize="18sp" />
            </LinearLayout>

            <!-- 条码输入区域... -->

        </LinearLayout>
    </ScrollView>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
```

---

## 6. 相机扫码功能

### 6.1 AndroidManifest.xml 权限配置

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
        package="com.yc.codecompare">

    <uses-permission android:name="android.permission.CAMERA" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />

    <application ...>
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <activity android:name=".ScanActivity" 
                android:exported="false"
                android:screenOrientation="portrait" />
    </application>
</manifest>
```

### 6.2 ScanActivity 实现

```java
public class ScanActivity extends AppCompatActivity {

    private PreviewView previewView;
    private BarcodeScanner barcodeScanner;
    private ExecutorService cameraExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        previewView = findViewById(R.id.previewView);
        barcodeScanner = BarcodeScanning.getClient();
        cameraExecutor = Executors.newSingleThreadExecutor();

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.CAMERA}, 10);
        }
    }

    private void startCamera() {
        ProcessCameraProvider.getInstance(this).addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = 
                    ProcessCameraProvider.getInstance(this).get();

                // 预览配置
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // 图像分析配置
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();
                imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImage);

                // 绑定生命周期
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, 
                    CameraSelector.DEFAULT_BACK_CAMERA, 
                    preview, imageAnalysis);

            } catch (Exception e) {
                Log.e("ScanActivity", "Camera init failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyzeImage(ImageProxy imageProxy) {
        InputImage image = InputImage.fromMediaImage(
            imageProxy.getImage(),
            imageProxy.getImageInfo().getRotationDegrees()
        );

        barcodeScanner.process(image)
            .addOnSuccessListener(barcodes -> {
                for (Barcode barcode : barcodes) {
                    String value = barcode.getRawValue();
                    if (value != null && !value.isEmpty()) {
                        returnResult(value);
                        break;
                    }
                }
            })
            .addOnCompleteListener(task -> imageProxy.close());
    }

    private void returnResult(String result) {
        Intent intent = new Intent();
        intent.putExtra("scan_result", result);
        setResult(RESULT_OK, intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
        barcodeScanner.close();
    }
}
```

### 6.3 扫码界面布局 (activity_scan.xml)

```xml
<androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="#000000">

    <!-- 相机预览 -->
    <androidx.camera.view.PreviewView
            android:id="@+id/previewView"
            android:layout_width="match_parent"
            android:layout_height="match_parent" />

    <!-- 扫描框 -->
    <View
            android:layout_width="280dp"
            android:layout_height="280dp"
            android:background="@drawable/scan_frame"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent" />

    <!-- 提示文字 -->
    <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="将条码放入框内自动扫描"
            android:textColor="#ffffff"
            app:layout_constraintTop_toTopOf="parent"
            android:layout_marginTop="32dp" />

    <!-- 取消按钮 -->
    <Button
            android:id="@+id/btnCancel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="取消"
            app:layout_constraintBottom_toBottomOf="parent"
            android:layout_marginBottom="32dp" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## 7. 动画效果实现

### 7.1 成功动画 (anim_success.xml)

```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- 缩放动画：从0放大到1，带弹性效果 -->
    <scale
            android:duration="300"
            android:fromXScale="0.0"
            android:fromYScale="0.0"
            android:toXScale="1.0"
            android:toYScale="1.0"
            android:pivotX="50%"
            android:pivotY="50%"
            android:interpolator="@android:anim/overshoot_interpolator" />
    
    <!-- 透明度动画 -->
    <alpha
            android:duration="200"
            android:fromAlpha="0.0"
            android:toAlpha="1.0" />
</set>
```

### 7.2 错误动画 (anim_error.xml)

```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android">
    <scale
            android:duration="300"
            android:fromXScale="0.0"
            android:fromYScale="0.0"
            android:toXScale="1.0"
            android:toYScale="1.0"
            android:pivotX="50%"
            android:pivotY="50%"
            android:interpolator="@android:anim/overshoot_interpolator" />
    <alpha
            android:duration="200"
            android:fromAlpha="0.0"
            android:toAlpha="1.0" />
</set>
```

### 7.3 在代码中使用动画

```java
// 加载并播放动画
Animation successAnim = AnimationUtils.loadAnimation(this, R.anim.anim_success);
ivResultIcon.startAnimation(successAnim);
```

### 7.4 矢量图标

成功图标 (ic_result_success.xml)：

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="80dp"
        android:height="80dp"
        android:viewportWidth="24"
        android:viewportHeight="24">
    <path
            android:fillColor="#22c55e"
            android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z" />
</vector>
```

---

## 8. 屏幕自适应

### 8.1 使用 dp/sp 单位

- **dp (density-independent pixels)**：用于尺寸，自动适配屏幕密度
- **sp (scale-independent pixels)**：用于字体，考虑用户字体设置

```xml
<!-- 推荐：使用 dp/sp 单位 -->
<View
        android:layout_width="280dp"
        android:layout_height="280dp" />

<TextView
        android:textSize="16sp" />
```

### 8.2 使用 ConstraintLayout

ConstraintLayout 提供灵活的约束布局，自动适配不同屏幕：

```xml
<androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent">

    <View
            android:layout_width="0dp"
            android:layout_height="0dp"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintWidth_percent="0.8"
            app:layout_constraintHeight_percent="0.5" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 8.3 使用 match_parent 和权重

```xml
<LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

    <View
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1" />

    <View
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="2" />

</LinearLayout>
```

### 8.4 ScrollView 处理小屏幕

```xml
<ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:fillViewport="true">

    <!-- 内容超出屏幕时可滚动 -->

</ScrollView>
```

### 8.5 自适应最佳实践

| 实践 | 说明 |
|------|------|
| 使用 dp/sp | 避免使用 px |
| match_parent | 填充父容器 |
| 0dp + weight | 按比例分配 |
| ConstraintLayout | 灵活约束定位 |
| ScrollView | 处理内容溢出 |
| 避免硬编码尺寸 | 使用 dimens.xml |

---

## 9. APK打包与发布

### 9.1 哪些文件会被打包成 APK

APK 本质上是一个 ZIP 压缩包，了解哪些文件会进入 APK 非常重要，这样可以避免无关文件干扰打包。

#### APK 内部结构

```
APK 结构：
├── classes.dex          # 编译后的 Java/Kotlin 代码（Dalvik字节码）
├── resources.arsc       # 编译后的资源索引
├── res/                 # 编译后的资源文件（布局、图片、字符串等）
├── assets/              # 原始资源文件（如果有）
├── lib/                 # Native库（.so文件，如ML Kit的条码识别库）
├── META-INF/            # 签名信息
├── AndroidManifest.xml  # 编译后的清单文件
└── 其他资源...
```

#### 会被打包的源文件

| 目录 | 内容 | 说明 |
|------|------|------|
| `app/src/main/java/` | Java/Kotlin代码 | 编译成 classes.dex |
| `app/src/main/res/` | 资源文件 | 编译后打包到 res/ |
| `app/src/main/assets/` | 原始资源 | 直接复制到 APK 内 |
| `app/src/main/jniLibs/` | Native库(.so) | 复制到 lib/ 目录 |
| `app/src/main/AndroidManifest.xml` | 清单文件 | 必需，定义应用信息 |

#### 不会被打包的文件

| 目录/文件 | 说明 |
|-----------|------|
| `app/build/` | 构建中间产物，每次重新生成 |
| `.idea/` | IDE配置，不影响APK |
| `*.iml` | 模块配置文件 |
| `gradle/` | Gradle wrapper |
| `local.properties` | 本地SDK路径配置 |
| `.git/` | Git版本控制数据 |
| `test/`、`androidTest/` | 测试代码，仅用于测试 |
| 项目根目录的 `.md` 文件 | 文档文件，不在 assets 中就不会打包 |

#### 本项目会被打包的内容

```
app/src/main/
├── java/com/yc/codecompare/
│   ├── MainActivity.java      ✅ 打包
│   └── ScanActivity.java      ✅ 打包
├── res/
│   ├── layout/                ✅ 打包
│   ├── drawable/              ✅ 打包
│   ├── anim/                  ✅ 打包
│   ├── values/                ✅ 打包
│   └── mipmap/                ✅ 打包
└── AndroidManifest.xml        ✅ 打包
```

### 9.2 调试版 APK vs 发布版 APK

| 对比项 | 调试版 (Debug) | 发布版 (Release) |
|--------|----------------|-------------------|
| **签名** | 自动使用调试签名（所有开发者共享） | 需要你自己的正式签名密钥 |
| **混淆** | 代码未混淆，可反编译查看源码 | 可启用 ProGuard/R8 代码混淆 |
| **优化** | 未优化，体积较大 | 优化过，体积更小，运行更快 |
| **调试** | 可调试，支持断点、Logcat | 不可调试 |
| **性能** | 较慢 | 更快 |
| **体积** | 较大 | 较小（混淆+优化后） |
| **用途** | 开发测试阶段 | 正式发布、上架应用商店 |

#### 什么时候用哪个版本？

| 场景 | 推荐版本 |
|------|----------|
| 自己开发调试 | 调试版 |
| 给同事内部测试 | 调试版即可 |
| 发给客户演示 | 发布版更专业 |
| 上架应用商店 | **必须发布版** |
| 正式对外发布 | **必须发布版** |

### 9.3 在 Android Studio 中打包 APK

#### 方法一：生成调试版 APK（快速测试）

适用场景：快速测试，不需要签名密钥

1. 菜单栏：**Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. 等待构建完成，右下角弹出提示
3. 点击提示中的 **locate** 链接找到 APK

APK 输出位置：
```
app/build/outputs/apk/debug/app-debug.apk
```

#### 方法二：生成发布版 APK（正式发布，需要签名密钥）

适用场景：正式发布、上架应用商店

**步骤 1：生成签名密钥（首次需要）**

1. 菜单栏：**Build** → **Generate Signed Bundle / APK...**
2. 选择 **APK**，点击 **Next**
3. 点击 **Create new...** 创建新密钥

填写密钥信息：

| 字段 | 说明 | 示例 |
|------|------|------|
| **Key store path** | 密钥文件保存位置 | `D:\keystore\codecompare.jks` |
| **Password** | 密钥库密码（至少6位） | `abc123456` |
| **Confirm** | 确认密码 | `abc123456` |
| **Alias** | 密钥别名 | `codecompare` |
| **Key Password** | 密钥密码（可与库密码相同） | `abc123456` |
| **Confirm** | 确认密码 | `abc123456` |
| **Validity (years)** | 有效年限 | **25**（建议25年以上） |
| **First and Last Name** | 姓名 | `Zhang San` |
| **Organization** | 组织 | `MyCompany` |
| **City** | 城市 | `Beijing` |
| **Country Code** | 国家代码 | `CN` |

点击 **OK** 保存密钥文件。

**步骤 2：使用密钥打包**

1. 菜单栏：**Build** → **Generate Signed Bundle / APK...**
2. 选择 **APK**，点击 **Next**
3. 密钥信息已自动填入（或选择已有密钥文件），点击 **Next**
4. 选择 **release** 构建类型
5. 勾选 **V1 (Jar Signature)** 和 **V2 (Full APK Signature)**
6. 点击 **Create**，等待构建完成

APK 输出位置：
```
app/release/app-release.apk
```

#### 打包前建议操作

1. **清理项目**：**Build** → **Clean Project**，清除旧的构建缓存
2. **检查依赖**：确认所有依赖都已正确配置
3. **测试功能**：在模拟器或真机上完整测试一遍功能

---

## 10. 签名密钥详解

### 10.1 为什么需要签名？

**所有 APK 都必须签名才能安装**，这是 Android 系统的强制要求，与是否开启开发者模式无关。

签名的作用：

| 作用 | 说明 |
|------|------|
| **验证身份** | 证明 APK 来自同一开发者，防止伪造 |
| **防止篡改** | APK 被篡改后签名会失效，系统拒绝安装 |
| **应用更新** | 更新版本必须使用相同签名，否则无法覆盖安装 |
| **权限共享** | 相同签名的多个应用可以共享数据和权限 |

### 10.2 调试签名 vs 发布签名

| 对比项 | 调试签名 | 发布签名 |
|--------|----------|----------|
| 来源 | Android Studio 自动生成 | 开发者自己创建 |
| 唯一性 | 所有开发者共享同一个 | 每个开发者/项目唯一 |
| 安全性 | 公开的，不安全 | 私密的，必须保管好 |
| 用途 | 开发测试 | 正式发布 |

### 10.3 签名对安装的影响

#### 常见误解澄清

> ❌ 误解：需要签名 = 需要开启开发者模式
> ✅ 事实：签名是所有APK的必需步骤，与开发者模式无关

> ❌ 误解：调试版APK不能安装到普通手机
> ✅ 事实：调试版和发布版都能安装到任何手机

#### 安装行为对比

| 行为 | 调试版 | 发布版 |
|------|--------|--------|
| 安装到普通手机 | ✅ 可以 | ✅ 可以 |
| 需要确认"未知来源" | ✅ 需要（首次） | ✅ 需要（首次） |
| 上架应用商店 | ❌ 不接受 | ✅ 可以 |
| 覆盖更新（相同签名） | ✅ 可以 | ✅ 可以 |
| 覆盖更新（不同签名） | ❌ 不行 | ❌ 不行 |

### 10.4 密钥文件管理

密钥文件（.jks）是发布APK的核心资产，**丢失后无法恢复**。

#### 密钥丢失的后果

```
密钥丢失 = 无法发布更新版本 = 用户必须卸载旧版重新安装 = 等于发布了一个全新的应用
```

#### 密钥管理建议

| 建议 | 说明 |
|------|------|
| **多处备份** | 至少备份到2个不同位置（如网盘 + 本地硬盘 + U盘） |
| **密码记录** | 使用密码管理器或纸质记录，防止忘记 |
| **有效期25年** | 创建时设置25年以上有效期 |
| **不要提交Git** | 密钥文件绝对不要提交到版本控制系统 |
| **专人保管** | 团队中指定专人管理密钥 |

#### 在 .gitignore 中排除密钥

```
# .gitignore
*.jks
*.keystore
keystore.properties
```

### 10.5 在 build.gradle 中配置签名（可选）

为了避免每次打包都手动输入密码，可以在 `app/build.gradle` 中配置签名信息：

```gradle
android {
    ...

    signingConfigs {
        release {
            storeFile file("D:/keystore/codecompare.jks")
            storePassword "your_store_password"
            keyAlias "codecompare"
            keyPassword "your_key_password"
        }
    }

    buildTypes {
        release {
            minifyEnabled false
            signingConfig signingConfigs.release
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

> ⚠️ 注意：密码明文写在 gradle 文件中有安全风险，更安全的做法是使用 `keystore.properties` 文件（同样不要提交到 Git）。

#### 使用 keystore.properties（推荐）

创建 `keystore.properties` 文件（放在项目根目录）：

```properties
storeFile=D:/keystore/codecompare.jks
storePassword=abc123456
keyAlias=codecompare
keyPassword=abc123456
```

在 `app/build.gradle` 中读取：

```gradle
def keystorePropertiesFile = rootProject.file("keystore.properties")
def keystoreProperties = new Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(new FileInputStream(keystorePropertiesFile))
}

android {
    ...

    signingConfigs {
        release {
            storeFile file(keystoreProperties['storeFile'])
            storePassword keystoreProperties['storePassword']
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
        }
    }
}
```

---

## 11. 安装部署指南

### 11.1 安装到未开启开发者模式的手机

**任何普通手机都能安装 APK**，不需要开启开发者模式，不需要 root。

唯一的区别是：首次安装非应用商店的 APK 时，系统会提示**"允许安装未知应用"**，这是 Android 安全机制，所有非商店来源的 APK 都需要确认一次。

#### 方法 1：USB 数据线连接

1. 手机用 USB 数据线连接电脑
2. 手机上弹出提示，点击**"允许传输文件"**（MTP模式）
3. 电脑上打开文件管理器，将 APK 复制到手机存储（如 `Download/` 目录）
4. 手机上打开**文件管理器**，找到 APK 文件
5. 点击 APK，系统弹出安装确认
6. 如果提示"未知来源"，勾选**"允许此来源"**，点击**安装**
7. 安装完成后点击**打开**

#### 方法 2：即时通讯工具传输

1. 通过微信、QQ、钉钉等工具将 APK 发送到手机
2. 手机上点击接收到的文件
3. 同样需要确认"允许安装未知应用"
4. 点击安装

#### 方法 3：U盘/OTG 拷贝

1. 将 APK 复制到 U盘
2. U盘通过 OTG 转接头连接手机
3. 手机文件管理器中打开 U盘，找到 APK
4. 点击安装

#### 方法 4：局域网传输

1. 手机和电脑连接同一 WiFi
2. 使用工具（如 ADB Wireless、局域网共享等）传输 APK
3. 安装

### 11.2 "未知来源"安装确认详解

这是 Android 的安全机制，从 Android 8.0 开始引入，目的是防止恶意应用自动安装。

| Android 版本 | 行为 |
|-------------|------|
| **Android 7.0 及以下** | 全局设置一次"允许未知来源"，所有APK都可安装 |
| **Android 8.0 - 12** | 每个来源确认一次（如浏览器确认一次，微信确认一次，之后同一来源不再提示） |
| **Android 13+** | 同上，每个来源确认一次 |

**用户操作非常简单**：安装时弹窗点击一下"允许"或"设置"即可，不影响后续使用。

### 11.3 应用更新

#### 通过相同签名覆盖安装

1. 打包新版本 APK（必须使用相同签名密钥）
2. 将新 APK 传到手机
3. 直接安装，系统会提示"更新应用"而非"新安装"
4. 用户数据会保留

#### 签名不同无法更新

如果新版本使用了不同的签名密钥：
- ❌ 无法覆盖安装
- ⚠️ 系统提示"签名冲突"或"应用已存在"
- 🔧 必须先卸载旧版本，再安装新版本
- ⚠️ 卸载后用户数据会丢失

### 11.4 上架应用商店

如果要上架到应用商店（如华为应用市场、小米应用商店、应用宝等）：

1. **必须使用发布版 APK**（调试版不接受）
2. **必须使用正式签名**
3. 注册开发者账号（各商店要求不同）
4. 提交应用信息和 APK
5. 等待审核（通常1-7个工作日）

---

## 12. 应用图标配置

### 12.1 Android 图标体系

Android 应用图标分为两种类型：

| 类型 | 适用版本 | 说明 |
|------|----------|------|
| **自适应图标 (Adaptive Icon)** | Android 8.0+ (API 26+) | 由前景层 + 背景层组成，系统可裁剪为不同形状 |
| **传统图标** | Android 7.1 及以下 | 单张静态图片 |

### 12.2 图标尺寸规范

Android 要求为不同屏幕密度提供不同尺寸的图标：

| 密度 | 目录 | 尺寸 (px) | 用途 |
|------|------|-----------|------|
| mdpi | `mipmap-mdpi/` | 48×48 | 低密度屏幕 |
| hdpi | `mipmap-hdpi/` | 72×72 | 中密度屏幕 |
| xhdpi | `mipmap-xhdpi/` | 96×96 | 超高密度屏幕 |
| xxhdpi | `mipmap-xxhdpi/` | 144×144 | 超超高密度屏幕 |
| xxxhdpi | `mipmap-xxxhdpi/` | 192×192 | 超超超高密度屏幕 |

> 每种密度都需要同时提供 `ic_launcher.png`（普通图标）和 `ic_launcher_round.png`（圆形图标）。

### 12.3 自适应图标配置

自适应图标由两层组成，系统会根据设备主题（圆形、圆角方形、方形等）自动裁剪。

#### 前景层 (ic_launcher_foreground.xml)

前景层是图标的主要图形，放在 `res/drawable-v24/` 目录下（v24 表示 API 24+）：

```xml
<!-- res/drawable-v24/ic_launcher_foreground.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">

    <!-- 你的图标图形，居中在 108x108 的画布上 -->
    <!-- 安全区为中间 72x72dp（即 26dp-82dp 范围） -->
    <path
            android:fillColor="#FFFFFF"
            android:pathData="M30,30h4v48h-4z" />
    <!-- 更多图形元素... -->
</vector>
```

> **重要**：自适应图标的画布是 108×108dp，但安全区域只有中间 72×72dp（从 26dp 到 82dp）。超出安全区域的内容可能被系统裁剪。

#### 背景层 (ic_launcher_background.xml)

背景层是图标的底色，放在 `res/drawable/` 目录下：

```xml
<!-- res/drawable/ic_launcher_background.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:height="108dp"
        android:width="108dp"
        android:viewportHeight="108"
        android:viewportWidth="108">
    <path
            android:fillColor="#1a1a1a"
            android:pathData="M0,0h108v108h-108z" />
</vector>
```

#### 自适应图标定义 (ic_launcher.xml)

放在 `res/mipmap-anydpi-v26/` 目录下，将前景和背景组合：

```xml
<!-- res/mipmap-anydpi-v26/ic_launcher.xml -->
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

#### AndroidManifest.xml 中引用图标

```xml
<application
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher_round"
        ... >
```

系统会自动根据 API 版本选择：
- API 26+：使用 `mipmap-anydpi-v26/ic_launcher.xml`（自适应图标）
- API 25 及以下：使用 `mipmap-xxxhdpi/ic_launcher.png`（传统位图）

### 12.4 使用 Android Studio 的 Image Studio 生成图标

Android Studio 内置了图标生成工具，可以自动生成所有尺寸：

1. 右键 `res` 目录 → **New** → **Image Asset**
2. **Icon Type**：选择 **Launcher Icons (Adaptive and Legacy)**
3. **Source Asset**：选择图片源（可以是图片文件、剪贴板图片、文字等）
4. **Foreground Layer**：调整前景图形
5. **Background Layer**：设置背景颜色或图片
6. **Next** → **Finish**

工具会自动生成所有密度尺寸的图标文件。

### 12.5 使用 Python 脚本批量生成图标

如果已有高分辨率图标（如 512×512），可以用 Python 脚本批量缩放：

```python
from PIL import Image
import os

src = "path/to/your/icon_512x512.png"
base = "app/src/main/res"

sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

img = Image.open(src).convert("RGB")

for folder, size in sizes.items():
    path = os.path.join(base, folder)
    resized = img.resize((size, size), Image.LANCZOS)
    resized.save(os.path.join(path, "ic_launcher.png"), "PNG")
    resized.save(os.path.join(path, "ic_launcher_round.png"), "PNG")
    print(f"Generated {size}x{size} for {folder}")
```

### 12.6 图标设计最佳实践

| 实践 | 说明 |
|------|------|
| **简洁明了** | 图标应一眼就能看出应用的功能 |
| **高对比度** | 前景和背景要有足够对比度 |
| **避免文字** | 图标尺寸很小，文字难以辨认 |
| **安全区域内设计** | 自适应图标的安全区域是中间 72dp |
| **测试多种形状** | 系统可能裁剪为圆形、方形、圆角方形 |
| **避免过度细节** | 小尺寸下细节会丢失 |

---

## 13. 启动页（Splash）实现

### 13.1 启动页的作用

- 展示品牌形象（Logo、应用名称）
- 遮挡应用初始化加载过程
- 提升应用启动的视觉体验

### 13.2 实现方式

推荐使用独立的 SplashActivity，而非第三方库：

#### 步骤 1：创建启动页布局

```xml
<!-- res/layout/activity_splash.xml -->
<androidx.constraintlayout.widget.ConstraintLayout
        xmlns:android="http://schemas.android.com/apk/res/android"
        xmlns:app="http://schemas.android.com/apk/res-auto"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/background">

    <!-- 应用图标 -->
    <ImageView
            android:layout_width="120dp"
            android:layout_height="120dp"
            android:src="@mipmap/ic_launcher"
            app:layout_constraintBottom_toTopOf="@+id/tvAppName"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintVertical_chainStyle="packed" />

    <!-- 应用名称 -->
    <TextView
            android:id="@+id/tvAppName"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:text="@string/app_name"
            android:textColor="@color/text_primary"
            android:textSize="24sp"
            android:textStyle="bold"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/ivSplashIcon" />

    <!-- 加载进度条 -->
    <ProgressBar
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="32dp"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintEnd_toEndOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintTop_toBottomOf="@+id/tvAppName" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

#### 步骤 2：创建 SplashActivity

```java
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 1500; // 1.5秒

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 延迟后跳转到主界面
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // 销毁启动页，防止按返回键回到启动页
        }, SPLASH_DELAY);
    }
}
```

> **注意**：`finish()` 必须调用，否则用户按返回键会回到启动页而不是退出应用。

#### 步骤 3：配置启动页主题

在 `res/values/themes.xml` 中添加启动页专用主题：

```xml
<style name="Theme.CodeCompare.Splash" parent="Theme.MaterialComponents.DayNight.NoActionBar">
    <!-- 状态栏颜色与背景一致 -->
    <item name="android:statusBarColor">@color/background</item>
    <!-- 窗口背景（应用启动瞬间显示，防止白屏） -->
    <item name="android:windowBackground">@drawable/bg_splash</item>
    <!-- 无标题栏 -->
    <item name="android:windowNoTitle">true</item>
</style>
```

启动页背景（`res/drawable/bg_splash.xml`）：

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:drawable="@color/background" />
    <item
            android:width="120dp"
            android:height="120dp"
            android:gravity="center">
        <shape android:shape="rectangle">
            <solid android:color="#1a1a1a" />
            <corners android:radius="24dp" />
        </shape>
    </item>
</layer-list>
```

> `android:windowBackground` 设置为 `bg_splash` 的作用：应用启动瞬间（Activity 还没加载完时），系统会先显示这个背景，避免白屏闪烁。

#### 步骤 4：在 AndroidManifest.xml 中注册

```xml
<application ...>
    <!-- 启动页设为 LAUNCHER -->
    <activity
            android:name=".SplashActivity"
            android:exported="true"
            android:theme="@style/Theme.CodeCompare.Splash">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <!-- 主界面不再是 LAUNCHER -->
    <activity
            android:name=".MainActivity"
            android:exported="false" />

</application>
```

**关键变化**：
- `SplashActivity` 设为 `LAUNCHER`（应用入口）
- `MainActivity` 的 `exported` 改为 `false`（不再是入口）
- `SplashActivity` 使用专用主题 `Theme.CodeCompare.Splash`

### 13.3 启动页最佳实践

| 实践 | 说明 |
|------|------|
| **延迟不宜过长** | 建议 1-2 秒，太长影响用户体验 |
| **调用 finish()** | 防止返回键回到启动页 |
| **设置 windowBackground** | 避免冷启动白屏闪烁 |
| **不要放广告** | 启动页应简洁，不要放广告或复杂内容 |
| **预加载资源** | 可以在启动页期间预初始化 SDK 等 |

---

## 14. 常见问题与解决方案

### 14.1 相机权限问题

**问题**：应用崩溃，提示没有相机权限

**解决方案**：
1. 在 AndroidManifest.xml 声明权限
2. 运行时动态请求权限（Android 6.0+）

```java
if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
        != PackageManager.PERMISSION_GRANTED) {
    ActivityCompat.requestPermissions(this, 
        new String[]{Manifest.permission.CAMERA}, REQUEST_CODE);
}
```

### 14.2 依赖下载慢

**解决方案**：使用国内镜像源

```gradle
allprojects {
    repositories {
        maven { url 'https://maven.aliyun.com/repository/google' }
        maven { url 'https://maven.aliyun.com/repository/central' }
        google()
        mavenCentral()
    }
}
```

### 14.3 JDK 版本问题

**问题**：Gradle 构建失败，提示 JDK 版本不匹配

**解决方案**：
在 gradle.properties 中指定 JDK 路径：

```properties
org.gradle.java.home=D:/Softwares/Java/jdk17
```

### 12.4 ML Kit 条码识别不准确

**解决方案**：
1. 确保图像清晰，光线充足
2. 调整扫描框大小
3. 使用合适的相机分辨率

### 14.5 内存泄漏

**问题**：应用长时间运行后内存占用过高

**解决方案**：
1. 在 onDestroy 中释放资源
2. 关闭 BarcodeScanner
3. 关闭 ExecutorService

```java
@Override
protected void onDestroy() {
    super.onDestroy();
    if (cameraExecutor != null) {
        cameraExecutor.shutdown();
    }
    if (barcodeScanner != null) {
        barcodeScanner.close();
    }
}
```

### 14.6 Release APK 安装失败：INSTALL_PARSE_FAILED_NO_CERTIFICATES

**问题**：打包 release APK 后安装到设备时，报错：

```
Installation did not succeed.
The application could not be installed: INSTALL_PARSE_FAILED_NO_CERTIFICATES
APK signature verification failed.
```

**原因**：`app/build.gradle` 中定义了 `signingConfigs.release`，但 `buildTypes.release` 没有关联这个签名配置，导致 release APK 没有被签名。

**错误写法**（缺少 `signingConfig`）：

```gradle
android {
    signingConfigs {
        release {
            storeFile file("D:/keystore/codecompare.jks")
            storePassword "abc123456"
            keyAlias "codecompare"
            keyPassword "abc123456"
        }
    }

    buildTypes {
        release {
            minifyEnabled false
            // ❌ 缺少 signingConfig，APK 不会签名！
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

**正确写法**（添加 `signingConfig`）：

```gradle
android {
    signingConfigs {
        release {
            storeFile file("D:/keystore/codecompare.jks")
            storePassword "abc123456"
            keyAlias "codecompare"
            keyPassword "abc123456"
        }
    }

    buildTypes {
        release {
            minifyEnabled false
            signingConfig signingConfigs.release  // ✅ 关联签名配置
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

**排查清单**：

| 检查项 | 说明 |
|--------|------|
| `signingConfigs.release` 是否定义 | 密钥文件路径、密码、别名是否正确 |
| `signingConfig signingConfigs.release` 是否添加 | buildTypes.release 中必须关联 |
| 密钥文件是否存在 | `storeFile` 指向的 .jks 文件必须存在 |
| 密码是否正确 | `storePassword` 和 `keyPassword` 必须匹配 |
| Clean 后重新构建 | 修改后执行 Build → Clean Project 再重新打包 |

### 14.7 Kotlin 插件未找到

**问题**：打开项目时报错：

```
Plugin [id: 'org.jetbrains.kotlin.android', version: '1.7.1', apply: false] was not found
```

**原因**：Android Studio 自动在 `build.gradle`（项目根目录）中添加了 Kotlin 插件，但纯 Java 项目不需要它。

**解决方案**：打开项目根目录的 `build.gradle`，删除 Kotlin 插件行：

```gradle
plugins {
    id 'com.android.application' version '7.1.2' apply false
    id 'com.android.library' version '7.1.2' apply false
    // ❌ 删除下面这行
    // id 'org.jetbrains.kotlin.android' version '1.7.1' apply false
}
```

### 14.8 clean 任务重复

**问题**：同步项目时报错：

```
Cannot add task 'clean' as a task with that name already exists.
```

**原因**：项目根目录的 `build.gradle` 中 `clean` 任务被定义了两次（Android Studio 可能自动重复添加）。

**解决方案**：打开项目根目录的 `build.gradle`，只保留一个 `clean` 任务：

```gradle
// 只保留一个
task clean(type: Delete) {
    delete rootProject.buildDir
}
```

---

## 附录：完整文件清单

### Java 文件
- `MainActivity.java` - 主界面
- `ScanActivity.java` - 扫码界面
- `SplashActivity.java` - 启动页

### 布局文件
- `activity_main.xml` - 主界面布局
- `activity_scan.xml` - 扫码界面布局
- `activity_splash.xml` - 启动页布局

### 资源文件
- `colors.xml` - 颜色定义
- `strings.xml` - 文本资源
- `themes.xml` - 主题样式
- `anim_success.xml` / `anim_error.xml` - 动画
- `ic_result_success.xml` / `ic_result_error.xml` - 结果图标
- `bg_card.xml` / `bg_input.xml` - 背景
- `bg_splash.xml` - 启动页背景
- `ic_launcher_foreground.xml` - 图标前景
- `ic_launcher_background.xml` - 图标背景

### 配置文件
- `AndroidManifest.xml` - 应用清单
- `build.gradle` - 构建配置

---

## 15. 版本配套方案

Android 开发中，版本不匹配是构建失败最常见的原因之一。本章节整理了各版本之间的兼容关系，并提供几套推荐配置方案。

### 15.1 核心版本概念

| 概念 | 说明 |
|------|------|
| **AGP (Android Gradle Plugin)** | Android 构建插件，版本号如 7.1.2、8.5 |
| **Gradle** | 构建工具本身，版本号如 7.5、8.4 |
| **JDK** | Java 开发工具包，AGP 8.0+ 要求 JDK 17 |
| **compileSdk** | 编译时使用的 Android SDK 版本，决定可用的 API |
| **targetSdk** | 应用目标适配的 Android 版本，影响系统行为 |
| **minSdk** | 应用支持的最低 Android 版本 |
| **Android Studio** | IDE，不同版本内置不同 AGP |

### 15.2 AGP ↔ Gradle ↔ JDK 兼容性对照表

| AGP 版本 | 最低 Gradle | 推荐 Gradle | JDK 要求 | Android Studio | compileSdk 范围 | 状态 |
|-----------|-------------|-------------|----------|----------------|----------------|------|
| **8.6** | 8.6 | 8.6 | 11-17 | Jellyfish 2024.1.1 | API 21-35 | 开发中 |
| **8.5** | 8.4 | 8.4-8.6 | 11-17 | Iguana 2024.1.1 | API 21-35 | ✅ 稳定 |
| **8.4** | 8.4 | 8.4-8.6 | 11-17 | Iguana 2024.1.1 | API 21-35 | ✅ 稳定 |
| **8.3** | 8.4 | 8.4 | 11-17 | Iguana 2024.1.1 | API 21-34 | ✅ 稳定 |
| **8.2** | 8.2 | 8.2-8.4 | 11-17 | Hedgehog 2023.1.1 | API 21-34 | ✅ 稳定 |
| **8.1** | 8.0 | 8.0-8.2 | 11-17 | Giraffe 2023.1.1 | API 21-34 | ✅ 稳定 |
| **8.0** | 8.0 | 8.0 | 11-17 | Flamingo 2022.2.1 | API 21-34 | ✅ 稳定 |
| **7.4** | 7.5 | 7.5-7.6 | 11(推荐)/8(最低) | Electric Eel 2022.1.1 | API 16-33 | ✅ 稳定 |
| **7.3** | 7.4 | 7.4-7.5 | 11(推荐)/8(最低) | Dolphin 2021.3.1 | API 16-33 | ✅ 稳定 |
| **7.2** | 7.3.3 | 7.3.3-7.4 | 11(推荐)/8(最低) | Chipmunk 2021.2.1 | API 16-32 | ✅ 稳定 |
| **7.1** | 7.2 | 7.2 | 11(推荐)/8(最低) | Bumblebee 2021.1.1 | API 16-31 | ⚠️ 已弃用 |
| **7.0** | 7.0 | 7.0-7.1 | 11(推荐)/8(最低) | Arctic Fox 2020.3.1 | API 16-31 | ⚠️ 已弃用 |

### 15.3 Android 系统版本 ↔ SDK API Level 对照表

| Android 版本 | API Level | 代号 | 发布年份 |
|-------------|-----------|------|----------|
| Android 15 | 35 | Vanilla Ice Cream | 2024 |
| Android 14 | 34 | Upside Down Cake | 2023 |
| Android 13 | 33 | Tiramisu | 2022 |
| Android 12L | 32 | Snow Cone | 2022 |
| Android 12 | 31 | Snow Cone | 2021 |
| Android 11 | 30 | Red Velvet Cake | 2020 |
| Android 10 | 29 | Quince Tart | 2019 |
| Android 9 | 28 | Pie | 2018 |
| Android 8.1 | 27 | Oreo | 2017 |
| Android 8.0 | 26 | Oreo | 2017 |
| Android 7.1 | 25 | Nougat | 2016 |
| Android 7.0 | 24 | Nougat | 2016 |
| Android 6.0 | 23 | Marshmallow | 2015 |
| Android 5.0 | 21/22 | Lollipop | 2014 |

### 15.4 推荐版本配套方案

#### 方案一：最新稳定版（推荐新项目）

适合：新项目、想使用最新 API、Android Studio 较新

```
Android Studio:  Iguana 2024.1.1 或 Jellyfish 2024.1.1
JDK:             JDK 17
AGP:             8.5
Gradle:          8.4
compileSdk:      35
targetSdk:       35
minSdk:          24 (Android 7.0)
```

**build.gradle (项目根目录)**：
```gradle
plugins {
    id 'com.android.application' version '8.5' apply false
}
```

**gradle/wrapper/gradle-wrapper.properties**：
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
```

**app/build.gradle**：
```gradle
android {
    compileSdk 35
    defaultConfig {
        applicationId "com.example.myapp"
        minSdk 24
        targetSdk 35
    }
}
```

#### 方案二：主流稳定版（兼容性最好）

适合：已有项目升级、团队协作、需要广泛的设备兼容

```
Android Studio:  Hedgehog 2023.1.1 或 Giraffe 2023.1.1
JDK:             JDK 17
AGP:             8.2
Gradle:          8.2
compileSdk:      34
targetSdk:       34
minSdk:          24 (Android 7.0)
```

**build.gradle (项目根目录)**：
```gradle
plugins {
    id 'com.android.application' version '8.2' apply false
}
```

**gradle/wrapper/gradle-wrapper.properties**：
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.2-bin.zip
```

#### 方案三：保守稳定版（旧电脑/低配置）

适合：旧版 Android Studio、低配置电脑、JDK 8 环境

```
Android Studio:  Bumblebee 2021.1.1 或 Chipmunk 2021.2.1
JDK:             JDK 11 (推荐) 或 JDK 8 (最低)
AGP:             7.2
Gradle:          7.3.3
compileSdk:      32
targetSdk:       32
minSdk:          24 (Android 7.0)
```

**build.gradle (项目根目录)**：
```gradle
plugins {
    id 'com.android.application' version '7.2' apply false
}
```

**gradle/wrapper/gradle-wrapper.properties**：
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-7.3.3-bin.zip
```

#### 方案四：本项目当前配置

本项目使用的配置（可正常构建运行）：

```
Android Studio:  任意版本
JDK:             JDK 17
AGP:             7.1.2
Gradle:          7.5
compileSdk:      32
targetSdk:       32
minSdk:          24 (Android 7.0)
```

> ⚠️ AGP 7.1.2 已标记为弃用状态，建议后续升级到方案二或方案一。

### 15.5 版本升级指南

#### 从 AGP 7.x 升级到 8.x

1. **升级 JDK**：安装 JDK 17（AGP 8.0+ 必需）
2. **升级 Gradle**：修改 `gradle-wrapper.properties` 中的 `distributionUrl`
3. **升级 AGP**：修改项目根 `build.gradle` 中的插件版本
4. **升级 compileSdk**：在 SDK Manager 中下载新的 SDK Platform
5. **替换已废弃 API**：AGP 8.0 移除了一些旧 API

```gradle
// AGP 8.0+ 需要在 gradle.properties 中添加
android.defaults.buildfeatures.buildconfig=true
android.nonTransitiveRClass=true
```

#### 从低版本 Gradle 升级

修改 `gradle/wrapper/gradle-wrapper.properties`：

```properties
# 修改这一行即可
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
```

### 15.6 版本冲突排查清单

遇到构建失败时，按以下顺序排查：

| 步骤 | 检查项 | 常见错误 |
|------|--------|----------|
| 1 | JDK 版本是否匹配 AGP 要求 | AGP 8.x 必须用 JDK 17 |
| 2 | Gradle 版本是否 >= AGP 最低要求 | Gradle 版本太低 |
| 3 | AGP 版本是否支持目标 compileSdk | compileSdk 超出 AGP 支持范围 |
| 4 | gradle-wrapper.properties 中 Gradle 版本 | 与 build.gradle 中 AGP 不匹配 |
| 5 | 依赖库版本是否兼容 | Kotlin stdlib 重复类冲突 |
| 6 | Android Studio 版本是否支持 AGP | IDE 太旧不支持新 AGP |

#### 解决 Kotlin stdlib 重复类冲突

在项目根 `build.gradle` 中添加：

```gradle
allprojects {
    configurations.all {
        resolutionStrategy {
            force 'org.jetbrains.kotlin:kotlin-stdlib:1.8.10'
            force 'org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.8.10'
            force 'org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.8.10'
        }
    }
}
```

---

## 总结

本教程详细介绍了如何使用 Java 开发一个 Android 扫码对比应用，涵盖了：

1. **项目搭建**：从创建项目到配置依赖
2. **UI设计**：黑白灰色系、卡片式布局、动画效果
3. **核心功能**：相机扫码、条码对比、结果展示
4. **屏幕自适应**：使用 dp/sp、ConstraintLayout、ScrollView
5. **APK打包**：调试版与发布版的区别、打包流程
6. **签名密钥**：密钥创建、管理、配置方法
7. **安装部署**：多种安装方式、未知来源确认、应用更新
8. **应用图标**：自适应图标、多尺寸适配、图标生成
9. **启动页**：SplashActivity 实现、主题配置、防白屏
10. **常见问题**：签名缺失、Kotlin插件、clean重复、权限、依赖、内存管理等

通过学习本教程，Java 开发者可以快速掌握 Android 应用从开发到发布的完整流程。
