# 天地图API参考文档

## 地理编码API

### 接口地址
```
http://api.tianditu.gov.cn/geocoder
```

### 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| postStr | String | 是 | JSON格式的请求参数 |
| type | String | 是 | 请求类型，固定值"geocode" |
| tk | String | 是 | 开发者密钥 |

### postStr参数格式

```json
{
    "lon": 0,
    "lat": 0,
    "addr": "地址字符串"
}
```

### 响应格式

成功响应：
```json
{
    "status": "0",
    "result": {
        "location": {
            "lon": "116.397128",
            "lat": "39.916527"
        },
        "formatted_address": "北京市东城区天安门广场",
        "addressComponent": {
            "country": "中国",
            "province": "北京市",
            "city": "北京市",
            "district": "东城区",
            "street": "天安门广场"
        }
    }
}
```

失败响应：
```json
{
    "status": "1",
    "msg": "错误信息"
}
```

## 错误码说明

| 状态码 | 说明 |
|--------|------|
| 0 | 成功 |
| 1 | 请求参数错误 |
| 2 | 权限验证失败 |
| 3 | 访问已超出日配额 |
| 4 | 单位时间内访问过于频繁 |

## 使用示例

### Java代码示例

```java
private String callGeocodingAPI(String address) throws Exception {
    String apiKey = "2ce5166aa842ceb360c8569dc073ae73";
    String encodedAddress = URLEncoder.encode(address, "UTF-8");
    String urlString = "http://api.tianditu.gov.cn/geocoder?postStr={'lon':0,'lat':0,'addr':'" + 
                      encodedAddress + "'}&type=geocode&tk=" + apiKey;
    
    URL url = new URL(urlString);
    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    connection.setRequestMethod("GET");
    connection.setConnectTimeout(5000);
    connection.setReadTimeout(5000);
    
    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
    StringBuilder result = new StringBuilder();
    String line;
    while ((line = reader.readLine()) != null) {
        result.append(line);
    }
    reader.close();
    connection.disconnect();
    
    return result.toString();
}
```

## 注意事项

1. API调用需要有效的开发者密钥
2. 请遵守API调用频率限制
3. 建议在后台线程中进行网络请求
4. 注意处理网络异常和超时情况
5. 地址字符串需要进行URL编码
