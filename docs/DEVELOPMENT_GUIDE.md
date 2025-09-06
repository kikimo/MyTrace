# 开发指南

## 开发环境搭建

### 1. 系统要求

- **操作系统**: Windows 10/11, macOS 10.14+, 或 Linux Ubuntu 18.04+
- **内存**: 至少8GB RAM
- **存储**: 至少10GB可用空间

### 2. 必需软件

#### Java Development Kit (JDK)
- **版本**: JDK 21
- **路径**: `/Users/vince.wu/bin/jdk-21.0.8.jdk/Contents/Home`
- **验证**: 运行 `java -version` 确认版本

#### Android Studio
- **版本**: Arctic Fox (2020.3.1) 或更高
- **下载**: [Android Studio官网](https://developer.android.com/studio)

#### Android SDK
- **API Level**: 24-36
- **工具**: Android SDK Build-Tools, Android SDK Platform-Tools

### 3. 环境配置

#### JAVA_HOME设置
```bash
export JAVA_HOME=/Users/vince.wu/bin/jdk-21.0.8.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

#### Android SDK配置
在Android Studio中配置SDK路径：
- File → Project Structure → SDK Location
- 设置Android SDK location

## 项目配置

### 1. 依赖管理

项目使用Gradle进行依赖管理，主要依赖在 `gradle/libs.versions.toml` 中定义：

```toml
[versions]
agp = "8.12.2"
coreKtx = "1.17.0"
appcompat = "1.7.0"
constraintlayout = "2.1.4"
material = "1.12.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
# ... 其他依赖
```

### 2. 构建配置

应用级构建配置在 `app/build.gradle.kts` 中：

```kotlin
android {
    namespace = "com.dhyana.mytrace"
    compileSdk = 36
    
    defaultConfig {
        applicationId = "com.dhyana.mytrace"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
```

## 代码结构

### 1. 包结构

```
com.dhyana.mytrace
└── MainActivity.java    # 主活动类
```

### 2. 主要类说明

#### MainActivity
- **功能**: 应用主界面，处理用户交互和地图显示
- **职责**: 
  - 地址输入处理
  - 天地图API调用
  - 地图初始化和更新
  - 权限管理

### 3. 关键方法

#### 地址搜索流程
1. `searchAddress(String address)` - 启动地址搜索
2. `callGeocodingAPI(String address)` - 调用天地图API
3. `handleGeocodingResult(String result, String address)` - 处理API响应
4. `updateMapWithLocation(double longitude, double latitude, String address)` - 更新地图显示

## 开发规范

### 1. 代码风格

- **命名**: 使用camelCase命名法
- **注释**: 所有注释使用英文
- **缩进**: 使用4个空格缩进
- **行长度**: 每行不超过120个字符

### 2. 注释规范

```java
/**
 * 方法功能描述
 * @param paramName 参数说明
 * @return 返回值说明
 * @throws ExceptionType 异常说明
 */
public ReturnType methodName(ParamType paramName) throws ExceptionType {
    // 方法实现
}
```

### 3. 异常处理

- 网络请求必须在try-catch块中处理
- 用户操作相关的异常需要显示Toast提示
- 关键操作失败需要记录日志

## 调试和测试

### 1. 调试配置

在Android Studio中配置调试：
1. 连接Android设备或启动模拟器
2. 设置断点
3. 点击Debug按钮启动调试

### 2. 日志输出

使用Android Log类输出调试信息：

```java
import android.util.Log;

// 在方法中添加日志
Log.d("MainActivity", "Searching for address: " + address);
Log.e("MainActivity", "API call failed: " + e.getMessage());
```

### 3. 常见问题

#### 网络权限问题
确保在AndroidManifest.xml中添加了网络权限：
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

#### 位置权限问题
应用需要请求位置权限：
```java
ActivityCompat.requestPermissions(this,
    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
    LOCATION_PERMISSION_REQUEST_CODE);
```

#### 天地图API调用失败
- 检查API Key是否正确
- 确认网络连接正常
- 查看API调用频率是否超限

## 构建和发布

### 1. 调试构建

```bash
./gradlew assembleDebug
```

### 2. 发布构建

```bash
./gradlew assembleRelease
```

### 3. 安装到设备

```bash
./gradlew installDebug
```

## 版本控制

### 1. Git配置

```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

### 2. 提交规范

- 提交信息使用英文
- 格式: `type: description`
- 类型: feat, fix, docs, style, refactor, test, chore

示例：
```
feat: add address search functionality
fix: resolve map loading issue
docs: update API documentation
```
