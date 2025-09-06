package com.dhyana.mytrace.api;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Tianditu API wrapper class using OkHttp and Gson
 * Provides methods for POI search and map tile access
 */
public class TiandituAPI {
    
    private static final String TAG = "TiandituAPI";
    private static final String SEARCH_API_URL = "http://api.tianditu.gov.cn/v2/search";
    private static final String TILE_BASE_URL = "https://t0.tianditu.gov.cn";
    
    private final String apiKey;
    private final OkHttpClient httpClient;
    private final Gson gson;
    private final boolean isAndroidEnvironment;
    
    /**
     * Constructor
     * @param apiKey Tianditu API key
     */
    public TiandituAPI(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
        this.gson = new GsonBuilder()
                .setLenient()
                .create();
        
        // Check if we're running in Android environment
        this.isAndroidEnvironment = isAndroidEnvironment();
    }
    
    /**
     * Check if running in Android environment
     * @return true if Android environment, false otherwise
     */
    private boolean isAndroidEnvironment() {
        try {
            Class.forName("android.app.Activity");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    /**
     * Log debug message
     * @param message Message to log
     */
    private void logDebug(String message) {
        if (isAndroidEnvironment) {
            try {
                Class<?> logClass = Class.forName("android.util.Log");
                logClass.getMethod("d", String.class, String.class).invoke(null, TAG, message);
            } catch (Exception e) {
                System.out.println("DEBUG [" + TAG + "]: " + message);
            }
        } else {
            System.out.println("DEBUG [" + TAG + "]: " + message);
        }
    }
    
    /**
     * Log error message
     * @param message Message to log
     * @param throwable Throwable to log
     */
    private void logError(String message, Throwable throwable) {
        if (isAndroidEnvironment) {
            try {
                Class<?> logClass = Class.forName("android.util.Log");
                logClass.getMethod("e", String.class, String.class, Throwable.class).invoke(null, TAG, message, throwable);
            } catch (Exception e) {
                System.err.println("ERROR [" + TAG + "]: " + message);
                if (throwable != null) {
                    throwable.printStackTrace();
                }
            }
        } else {
            System.err.println("ERROR [" + TAG + "]: " + message);
            if (throwable != null) {
                throwable.printStackTrace();
            }
        }
    }
    
    /**
     * Search for POIs using Tianditu search API
     * @param keyword Search keyword
     * @param level Zoom level (1-18)
     * @param mapBound Map boundary in format "minLon,minLat,maxLon,maxLat"
     * @param queryType Query type (1=POI, 2=Address, 3=Both)
     * @param start Start index for pagination
     * @param count Number of results to return
     * @return SearchResult containing POI list and metadata
     */
    public SearchResult search(String keyword, int level, String mapBound, int queryType, int start, int count) {
        try {
            SearchRequest request = new SearchRequest(keyword, level, mapBound, queryType, start, count);
            String postStr = gson.toJson(request);
            String encodedPostStr = java.net.URLEncoder.encode(postStr, "UTF-8");
            String urlString = SEARCH_API_URL + "?postStr=" + encodedPostStr + 
                             "&type=query&tk=" + apiKey;
            
            logDebug("search: Calling URL: " + urlString);
            
            Request httpRequest = new Request.Builder()
                    .url(urlString)
                    .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36")
                    .build();
            
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    SearchResult result = parseSearchResponse(responseBody);
                    Log.d(TAG, "my search result json: " + gson.toJson(result));
                    return  result;
                } else {
                    return new SearchResult(false, "HTTP请求失败: " + response.code(), new ArrayList<>(), 0);
                }
            }
            
        } catch (Exception e) {
            logError("search: Error calling API", e);
            return new SearchResult(false, "API调用失败: " + e.getMessage(), new ArrayList<>(), 0);
        }
    }
    
    /**
     * Search for POIs with default parameters
     * @param keyword Search keyword
     * @return SearchResult containing POI list and metadata
     */
    public SearchResult search(String keyword) {
        // Default parameters: level 12, Beijing area, POI search, first 10 results
        // return search(keyword, 12, "116.02524,39.83833,116.65592,39.99185", 1, 0, 10);
        SearchResult result =  search(keyword, 12, "-180,90,180,90", 1, 0, 10);
        Gson gson = new GsonBuilder()
                .setLenient()
                .setPrettyPrinting()
                .create();
        Log.d(TAG, "search result json: " + gson.toJson(result));
        return result;
    }
    
    /**
     * Get map tile URL
     * @param x Tile X coordinate
     * @param y Tile Y coordinate
     * @param level Zoom level
     * @param layerType Layer type (vec_w, img_w, etc.)
     * @return Complete tile URL
     */
    public String getTileUrl(int x, int y, int level, String layerType) {
        return String.format("%s/DataServer?T=%s&x=%d&y=%d&l=%d&tk=%s", 
                           TILE_BASE_URL, layerType, x, y, level, apiKey);
    }
    
    /**
     * Parse search response using Gson
     * @param response JSON response from API
     * @return SearchResult object
     */
    private SearchResult parseSearchResponse(String response) {
        try {
            SearchApiResponse apiResponse = gson.fromJson(response, SearchApiResponse.class);
            
            if (apiResponse.status != null && apiResponse.status.infocode == 1000) {
                List<POI> pois = apiResponse.pois != null ? apiResponse.pois : new ArrayList<>();
                int totalCount = 0;
                try {
                    totalCount = Integer.parseInt(apiResponse.count);
                } catch (NumberFormatException e) {
                    totalCount = pois.size();
                }
                return new SearchResult(true, "成功", pois, totalCount);
            } else {
                String errorMsg = apiResponse.status != null ? 
                    apiResponse.status.cndesc : "未知错误";
                return new SearchResult(false, errorMsg, new ArrayList<>(), 0);
            }
            
        } catch (Exception e) {
            logError("parseSearchResponse: Error parsing JSON", e);
            return new SearchResult(false, "解析响应失败: " + e.getMessage(), new ArrayList<>(), 0);
        }
    }
    
    /**
     * Search result class
     */
    public static class SearchResult {
        public final boolean success;
        public final String message;
        public final List<POI> pois;
        public final int totalCount;
        
        public SearchResult(boolean success, String message, List<POI> pois, int totalCount) {
            this.success = success;
            this.message = message;
            this.pois = pois;
            this.totalCount = totalCount;
        }
    }
    
    /**
     * POI (Point of Interest) class
     */
    public static class POI {
        @SerializedName("address")
        public String address;
        
        @SerializedName("phone")
        public String phone;
        
        @SerializedName("poiType")
        public String poiType;
        
        @SerializedName("name")
        public String name;
        
        @SerializedName("source")
        public String source;
        
        @SerializedName("hotPointID")
        public String hotPointID;
        
        @SerializedName("lonlat")
        public String lonlat;
        
        public POI() {}
        
        public POI(String address, String phone, String poiType, String name, 
                   String source, String hotPointID, String lonlat) {
            this.address = address;
            this.phone = phone;
            this.poiType = poiType;
            this.name = name;
            this.source = source;
            this.hotPointID = hotPointID;
            this.lonlat = lonlat;
        }
        
        /**
         * Get longitude from lonlat string
         * @return longitude value
         */
        public double getLongitude() {
            if (lonlat != null && lonlat.contains(",")) {
                try {
                    return Double.parseDouble(lonlat.split(",")[0]);
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            }
            return 0.0;
        }
        
        /**
         * Get latitude from lonlat string
         * @return latitude value
         */
        public double getLatitude() {
            if (lonlat != null && lonlat.contains(",")) {
                try {
                    return Double.parseDouble(lonlat.split(",")[1]);
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            }
            return 0.0;
        }
    }
    
    // Gson model classes for API requests and responses
    
    private static class SearchRequest {
        @SerializedName("keyWord")
        public String keyWord;
        @SerializedName("level")
        public int level;
        @SerializedName("mapBound")
        public String mapBound;
        @SerializedName("queryType")
        public int queryType;
        @SerializedName("start")
        public int start;
        @SerializedName("count")
        public int count;
        
        public SearchRequest(String keyWord, int level, String mapBound, int queryType, int start, int count) {
            this.keyWord = keyWord;
            this.level = level;
            this.mapBound = mapBound;
            this.queryType = queryType;
            this.start = start;
            this.count = count;
        }
    }
    
    private static class SearchApiResponse {
        @SerializedName("count")
        public String count;
        @SerializedName("resultType")
        public int resultType;
        @SerializedName("pois")
        public List<POI> pois;
        @SerializedName("prompt")
        public List<Object> prompt;
        @SerializedName("status")
        public Status status;
        @SerializedName("keyWord")
        public String keyWord;
    }
    
    private static class Status {
        @SerializedName("cndesc")
        public String cndesc;
        @SerializedName("infocode")
        public int infocode;
    }
}
