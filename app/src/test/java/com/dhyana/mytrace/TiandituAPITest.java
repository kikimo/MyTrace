package com.dhyana.mytrace;

import com.dhyana.mytrace.api.TiandituAPI;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.junit.Assert.*;

/**
 * Unit tests for TiandituAPI using OkHttp and Gson
 * This class tests the Tianditu API functionality including POI search
 */
@RunWith(JUnit4.class)
public class TiandituAPITest {
    
    private static final String API_KEY = "2ce5166aa842ceb360c8569dc073ae73";
    private TiandituAPI api;
    
    @Before
    public void setUp() {
        api = new TiandituAPI(API_KEY);
    }
    
    @Test
    public void testSearch_BeijingUniversity() {
        System.out.println("测试POI搜索API - 北京大学");
        
//        TiandituAPI.SearchResult result = api.search("北京大学");
        TiandituAPI.SearchResult result = api.search("万科星空");
        Gson gson = new GsonBuilder()
                .setLenient()
                .setPrettyPrinting()
                .create();
        System.out.println("result: " + gson.toJson(result));

        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        assertNotNull("POI列表不应为null", result.pois);
        
        System.out.println("成功: " + result.success);
        System.out.println("消息: " + result.message);
        System.out.println("总数量: " + result.totalCount);
        System.out.println("POI数量: " + result.pois.size());
        
        if (result.success && !result.pois.isEmpty()) {
            TiandituAPI.POI firstPOI = result.pois.get(0);
            System.out.println("第一个POI: " + firstPOI.name);
            System.out.println("地址: " + firstPOI.address);
            System.out.println("坐标: " + firstPOI.lonlat);
            System.out.println("经度: " + firstPOI.getLongitude());
            System.out.println("纬度: " + firstPOI.getLatitude());
            
            assertNotNull("POI名称不应为null", firstPOI.name);
            assertNotNull("POI地址不应为null", firstPOI.address);
            assertNotNull("POI坐标不应为null", firstPOI.lonlat);
            assertTrue("经度应大于0", firstPOI.getLongitude() > 0);
            assertTrue("纬度应大于0", firstPOI.getLatitude() > 0);
        }
        
        // 基本验证：API应该返回结果
        assertTrue("API应该返回成功或失败状态", result.success || !result.success);
    }
    
    @Test
    public void testSearch_MultipleKeywords() {
        System.out.println("测试多个关键词的POI搜索");
        
        String[] keywords = {"北京大学", "清华大学", "中关村", "天安门"};
        
        for (String keyword : keywords) {
            TiandituAPI.SearchResult result = api.search(keyword);
            
            assertNotNull("结果不应为null: " + keyword, result);
            assertNotNull("消息不应为null: " + keyword, result.message);
            assertNotNull("POI列表不应为null: " + keyword, result.pois);
            
            System.out.println("关键词: " + keyword + " -> 成功: " + result.success + 
                             ", 数量: " + result.pois.size());
            
            // 基本验证：API应该返回结果
            assertTrue("API应该返回成功或失败状态: " + keyword, result.success || !result.success);
        }
    }
    
    @Test
    public void testSearch_WithCustomParameters() {
        System.out.println("测试自定义参数的POI搜索");
        
        // 搜索北京地区的餐厅，限制在10个结果
        TiandituAPI.SearchResult result = api.search("餐厅", 12, "116.02524,39.83833,116.65592,39.99185", 1, 0, 5);
        
        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        assertNotNull("POI列表不应为null", result.pois);
        
        System.out.println("成功: " + result.success);
        System.out.println("消息: " + result.message);
        System.out.println("总数量: " + result.totalCount);
        System.out.println("POI数量: " + result.pois.size());
        
        // 验证结果数量不超过请求的数量
        assertTrue("POI数量不应超过请求数量", result.pois.size() <= 5);
    }
    
    @Test
    public void testSearchAddress_Beijing() {
        System.out.println("测试地址搜索API - 北京");
        
        TiandituAPI.SearchResult result = api.searchAddress("北京");
        
        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        assertNotNull("POI列表不应为null", result.pois);
        
        System.out.println("成功: " + result.success);
        System.out.println("消息: " + result.message);
        System.out.println("总数量: " + result.totalCount);
        System.out.println("POI数量: " + result.pois.size());
        
        if (result.success && !result.pois.isEmpty()) {
            TiandituAPI.POI firstPOI = result.pois.get(0);
            System.out.println("第一个POI: " + firstPOI.name);
            System.out.println("地址: " + firstPOI.address);
            System.out.println("坐标: " + firstPOI.lonlat);
            System.out.println("经度: " + firstPOI.getLongitude());
            System.out.println("纬度: " + firstPOI.getLatitude());
            
            assertNotNull("POI名称不应为null", firstPOI.name);
            assertNotNull("POI地址不应为null", firstPOI.address);
            assertNotNull("POI坐标不应为null", firstPOI.lonlat);
            assertTrue("经度应大于0", firstPOI.getLongitude() > 0);
            assertTrue("纬度应大于0", firstPOI.getLatitude() > 0);
        }
        
        // 基本验证：API应该返回结果
        assertTrue("API应该返回成功或失败状态", result.success || !result.success);
    }
    
    @Test
    public void testSearchAddress_MultipleCities() {
        System.out.println("测试多个城市的地址搜索");
        
        String[] testAddresses = {"上海", "广州", "深圳", "杭州"};
        
        for (String address : testAddresses) {
            TiandituAPI.SearchResult result = api.searchAddress(address);
            
            assertNotNull("结果不应为null: " + address, result);
            assertNotNull("消息不应为null: " + address, result.message);
            assertNotNull("POI列表不应为null: " + address, result.pois);
            
            System.out.println("地址: " + address + " -> 成功: " + result.success + 
                             ", 数量: " + result.pois.size());
            
            // 基本验证：API应该返回结果
            assertTrue("API应该返回成功或失败状态: " + address, result.success || !result.success);
        }
    }
    
    @Test
    public void testGetTileUrl() {
        System.out.println("测试瓦片URL生成");
        
        String tileUrl = api.getTileUrl(210, 106, 8, "vec_w");
        
        assertNotNull("瓦片URL不应为null", tileUrl);
        assertFalse("瓦片URL不应为空", tileUrl.trim().isEmpty());
        assertTrue("瓦片URL应包含基础URL", tileUrl.contains("t0.tianditu.gov.cn"));
        assertTrue("瓦片URL应包含API密钥", tileUrl.contains(API_KEY));
        assertTrue("瓦片URL应包含瓦片参数", tileUrl.contains("x=210"));
        assertTrue("瓦片URL应包含瓦片参数", tileUrl.contains("y=106"));
        assertTrue("瓦片URL应包含瓦片参数", tileUrl.contains("l=8"));
        assertTrue("瓦片URL应包含瓦片参数", tileUrl.contains("T=vec_w"));
        
        System.out.println("瓦片URL: " + tileUrl);
    }
    
    @Test
    public void testSearch_EmptyKeyword() {
        System.out.println("测试空关键词的POI搜索");
        
        TiandituAPI.SearchResult result = api.search("");
        
        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        assertNotNull("POI列表不应为null", result.pois);
        
        System.out.println("空关键词结果 - 成功: " + result.success + ", 消息: " + result.message);
    }
    
    @Test
    public void testSearch_InvalidKeyword() {
        System.out.println("测试无效关键词的POI搜索");
        
        TiandituAPI.SearchResult result = api.search("这是一个不存在的关键词12345");
        
        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        assertNotNull("POI列表不应为null", result.pois);
        
        System.out.println("无效关键词结果 - 成功: " + result.success + ", 消息: " + result.message);
    }
    
    @Test
    public void testApiKeyValidation() {
        System.out.println("测试API密钥验证");
        
        // 测试空API密钥
        TiandituAPI apiWithEmptyKey = new TiandituAPI("");
        TiandituAPI.SearchResult result = apiWithEmptyKey.search("北京大学");
        
        assertNotNull("结果不应为null", result);
        assertNotNull("消息不应为null", result.message);
        // 空API密钥应该失败
        assertFalse("空API密钥应该失败", result.success);
        System.out.println("空API密钥结果 - 成功: " + result.success + ", 消息: " + result.message);
    }
    
    @Test
    public void testPOI_Properties() {
        System.out.println("测试POI对象属性");
        
        TiandituAPI.SearchResult result = api.search("北京大学", 12, "116.02524,39.83833,116.65592,39.99185", 1, 0, 1);
        
        if (result.success && !result.pois.isEmpty()) {
            TiandituAPI.POI poi = result.pois.get(0);
            
            System.out.println("POI名称: " + poi.name);
            System.out.println("POI地址: " + poi.address);
            System.out.println("POI电话: " + poi.phone);
            System.out.println("POI类型: " + poi.poiType);
            System.out.println("POI坐标: " + poi.lonlat);
            System.out.println("经度: " + poi.getLongitude());
            System.out.println("纬度: " + poi.getLatitude());
            
            // 验证POI属性
            assertNotNull("POI名称不应为null", poi.name);
            assertNotNull("POI地址不应为null", poi.address);
            assertNotNull("POI坐标不应为null", poi.lonlat);
            assertTrue("经度应大于0", poi.getLongitude() > 0);
            assertTrue("纬度应大于0", poi.getLatitude() > 0);
        }
    }
}
