# MyTrace - 天地图定位服务应用

## 项目简介

MyTrace是一个基于天地图服务的Android应用，提供地址搜索和地图显示功能。用户可以通过输入地址来获取对应的经纬度坐标，并在天地图上显示位置。

## 功能特性

- 地址输入和搜索功能
- 使用天地图API进行地理编码
- 地图显示和位置标记
- 支持位置权限管理

## 技术栈

- **开发语言**: Java
- **最低Android版本**: API 24 (Android 7.0)
- **目标Android版本**: API 36
- **地图服务**: 天地图 (Tianditu)
- **UI框架**: Android原生View系统

## 项目结构

```
app/
├── src/main/
│   ├── java/com/dhyana/mytrace/
│   │   └── MainActivity.java          # 主活动类
│   ├── res/
│   │   ├── layout/
│   │   │   └── activity_main.xml      # 主界面布局
│   │   ├── drawable/
│   │   │   └── edit_text_background.xml # 输入框背景样式
│   │   └── values/
│   │       └── strings.xml            # 字符串资源
│   └── AndroidManifest.xml           # 应用清单文件
├── build.gradle.kts                   # 应用级构建配置
└── proguard-rules.pro                # 代码混淆规则

gradle/
└── libs.versions.toml                # 依赖版本管理

docs/
└── README.md                         # 项目文档
```

## 依赖库

- `androidx.core:core-ktx` - Android核心库
- `androidx.appcompat:appcompat` - 向后兼容支持
- `androidx.constraintlayout:constraintlayout` - 约束布局
- `com.google.android.material:material` - Material Design组件
- `com.tianditu:android-map` - 天地图SDK

## 权限要求

- `INTERNET` - 网络访问权限
- `ACCESS_NETWORK_STATE` - 网络状态访问权限
- `ACCESS_WIFI_STATE` - WiFi状态访问权限
- `ACCESS_FINE_LOCATION` - 精确位置权限
- `ACCESS_COARSE_LOCATION` - 粗略位置权限

## 配置说明

### 天地图API Key

应用使用天地图API Key: `2ce5166aa842ceb360c8569dc073ae73`

API Key配置在 `AndroidManifest.xml` 中：

```xml
<meta-data
    android:name="com.tianditu.android.map.API_KEY"
    android:value="2ce5166aa842ceb360c8569dc073ae73" />
```

### Java版本

项目使用Java 21，配置在 `build.gradle.kts` 中：

```kotlin
compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}
```

## 使用方法

1. 启动应用
2. 在输入框中输入要搜索的地址
3. 点击"搜索"按钮
4. 应用将调用天地图API获取地址的经纬度坐标
5. 地图将自动定位到搜索到的位置

## 开发环境要求

- Android Studio Arctic Fox或更高版本
- JDK 21
- Android SDK API 24-36
- Gradle 8.12.2

## 构建和运行

1. 克隆项目到本地
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮构建并安装应用

## 注意事项

- 确保设备有网络连接，因为需要调用天地图API
- 首次使用需要授予位置权限
- 天地图API有调用频率限制，请合理使用

## 许可证

本项目仅供学习和开发参考使用。
