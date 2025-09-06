# WebView空白页问题分析和修复

## 问题现象
- 网页上可以正常展示天地图
- 手机上显示空白页

## 可能原因分析

### 1. WebView配置问题
**问题**: WebView的JavaScript执行环境配置不完整
**解决方案**: 
- 添加更完整的WebView设置
- 设置正确的User-Agent
- 配置SSL错误处理

### 2. 网络权限问题
**问题**: 天地图API需要网络访问权限
**解决方案**:
- 确保AndroidManifest.xml中有INTERNET权限
- 设置WebView允许混合内容

### 3. JavaScript执行环境问题
**问题**: 天地图API在WebView中可能无法正常加载
**解决方案**:
- 添加调试信息监控API加载状态
- 设置正确的baseURL
- 添加错误处理机制

### 4. 坐标系统问题
**问题**: 天地图API可能需要特定的坐标系统
**解决方案**:
- 确保使用正确的经纬度格式
- 检查坐标范围是否有效

## 修复措施

### 1. 增强WebView配置
```java
// 基础设置
webView.getSettings().setJavaScriptEnabled(true);
webView.getSettings().setDomStorageEnabled(true);
webView.getSettings().setAllowFileAccess(true);
webView.getSettings().setAllowContentAccess(true);
webView.getSettings().setAllowFileAccessFromFileURLs(true);
webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

// 显示设置
webView.getSettings().setLoadWithOverviewMode(true);
webView.getSettings().setUseWideViewPort(true);
webView.getSettings().setBuiltInZoomControls(false);
webView.getSettings().setDisplayZoomControls(false);
webView.getSettings().setSupportZoom(true);

// 缓存设置
webView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
```

### 2. 添加调试功能
```java
// 控制台消息监听
webView.setWebChromeClient(new WebChromeClient() {
    @Override
    public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
        Log.d(TAG, "WebView Console: " + consoleMessage.message());
        return true;
    }
});
```

### 3. 设置正确的baseURL
```java
// 使用天地图API的域名作为baseURL
webView.loadDataWithBaseURL("https://api.tianditu.gov.cn", html, "text/html", "UTF-8", null);
```

### 4. 添加JavaScript调试
```javascript
// 检查API加载状态
function updateDebugInfo(message, isError) {
    var debugDiv = document.getElementById('debugInfo');
    if (debugDiv) {
        var className = isError ? 'error' : 'success';
        debugDiv.innerHTML += '<br/><span class="' + className + '">' + 
            new Date().toLocaleTimeString() + ': ' + message + '</span>';
    }
    console.log(message);
}

// 检查T对象是否存在
if (typeof T === 'undefined') {
    updateDebugInfo('错误: 天地图API未加载', true);
    return;
}
```

### 5. 错误处理机制
```java
// SSL错误处理
@Override
public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
    Log.w(TAG, "WebView SSL error: " + error.toString());
    handler.proceed(); // 继续加载，忽略SSL错误
}

// 网络错误处理
@Override
public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
    Log.e(TAG, "WebView error: " + errorCode + " - " + description);
    tvStatus.setText("地图加载失败: " + description);
}
```

## 调试步骤

1. **检查控制台输出**: 查看Logcat中的WebView Console消息
2. **检查网络连接**: 确保设备可以访问天地图API
3. **检查JavaScript错误**: 查看是否有JavaScript执行错误
4. **检查API加载**: 确认天地图API是否正确加载
5. **检查坐标**: 确认使用的坐标是否有效

## 预期结果

修复后应该能够看到：
- 调试信息显示天地图API加载状态
- 地图正常显示
- 标记点和信息窗口正常显示
- 控制台输出正常的加载日志

## 状态
- ✅ WebView配置增强
- ✅ 调试功能添加
- ✅ 错误处理完善
- ✅ baseURL设置正确
- 🔄 等待测试结果
