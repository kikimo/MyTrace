package com.dhyana.mytrace;

import android.Manifest;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.dhyana.mytrace.api.TiandituAPI;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity for MyTrace application
 * Provides address search functionality using Tianditu search service
 */
public class MainActivity extends AppCompatActivity {
    
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final String TIANDITU_API_KEY = "2ce5166aa842ceb360c8569dc073ae73";
    private static final String TAG = "MainActivity";
    
    private EditText etAddress;
    private Button btnSearch;
    private FrameLayout mapContainer;
    private TextView tvStatus;
    private WebView webView;
    private TiandituAPI tiandituAPI;
    private boolean isDebugMode = false; // Debug mode toggle variable
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        Log.d(TAG, "onCreate: Starting MainActivity");
        
        // Initialize Tianditu API
        tiandituAPI = new TiandituAPI(TIANDITU_API_KEY);
        
        // Initialize views
        initViews();
        
        // Setup click listeners
        setupClickListeners();
        
        // Check and request permissions
        checkLocationPermission();
        
        // Initialize map
        initMap();
    }
    
    /**
     * Initialize all views from layout
     */
    private void initViews() {
        etAddress = findViewById(R.id.etAddress);
        btnSearch = findViewById(R.id.btnSearch);
        mapContainer = findViewById(R.id.mapContainer);
        tvStatus = findViewById(R.id.tvStatus);
        
        Log.d(TAG, "initViews: etAddress=" + (etAddress != null));
        Log.d(TAG, "initViews: btnSearch=" + (btnSearch != null));
        Log.d(TAG, "initViews: mapContainer=" + (mapContainer != null));
        Log.d(TAG, "initViews: tvStatus=" + (tvStatus != null));
    }
    
    /**
     * Setup click listeners for buttons
     */
    private void setupClickListeners() {
        if (btnSearch != null) {
            btnSearch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String address = etAddress.getText().toString().trim();
                    Log.d(TAG, "Search button clicked, address: " + address);
                    if (address.isEmpty()) {
                        Toast.makeText(MainActivity.this, "请输入地址", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    searchAddress(address);
                }
            });
            
            // Add long press listener to toggle debug mode
            btnSearch.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    toggleDebugMode();
                    return true;
                }
            });
        }
    }
    
    /**
     * Toggle debug mode and update map display
     */
    private void toggleDebugMode() {
        isDebugMode = !isDebugMode;
        Log.d(TAG, "Debug mode toggled: " + isDebugMode);
        
        // Show toast to indicate debug mode change
        String message = isDebugMode ? "Debug模式已开启" : "Debug模式已关闭";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        
        // Update debug visibility in WebView
        if (webView != null) {
            String jsCode = "toggleDebugVisibility(" + isDebugMode + ");";
            webView.evaluateJavascript(jsCode, null);
        }
    }
    
    /**
     * Check location permission and request if needed
     */
    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }
    
    /**
     * Initialize map using WebView with Tianditu JavaScript API
     */
    private void initMap() {
        Log.d(TAG, "initMap: Starting map initialization");
        
        if (mapContainer == null) {
            Log.e(TAG, "initMap: mapContainer is null!");
            return;
        }
        
        webView = new WebView(this);
        
        // Enhanced WebView settings
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setSupportZoom(true);
        webView.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_DEFAULT);
        
        // Set user agent
        String userAgent = webView.getSettings().getUserAgentString();
        webView.getSettings().setUserAgentString(userAgent + " MyTraceApp/1.0");
        
        // Set WebChromeClient for console messages and alerts
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                Log.d(TAG, "WebView Console: " + consoleMessage.message() + " -- From line " + consoleMessage.lineNumber() + " of " + consoleMessage.sourceId());
                return true;
            }
            
            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                Log.d(TAG, "WebView Alert: " + message);
                result.confirm();
                return true;
            }
        });
        
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                Log.d(TAG, "WebView page started loading: " + url);
                tvStatus.setText("正在加载地图...");
            }
            
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d(TAG, "WebView page finished loading: " + url);
                tvStatus.setText("地图加载完成");
            }
            
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                Log.e(TAG, "WebView error: " + errorCode + " - " + description + " - " + failingUrl);
                tvStatus.setText("地图加载失败: " + description);
            }
            
            @Override
            public void onReceivedSslError(WebView view, android.webkit.SslErrorHandler handler, android.net.http.SslError error) {
                Log.w(TAG, "WebView SSL error: " + error.toString());
                handler.proceed(); // 继续加载，忽略SSL错误
            }
        });
        
        // Add WebView to container
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        );
        mapContainer.addView(webView, params);
        
        Log.d(TAG, "initMap: WebView added to container");
        
        // Load initial map
        loadMapWithDefaultLocation();
    }
    
    /**
     * Load map with default location (Beijing)
     */
    private void loadMapWithDefaultLocation() {
        Log.d(TAG, "loadMapWithDefaultLocation: Loading default map");
        String html = generateTiandituMapHTML(116.40769, 39.89945, "北京市");
        webView.loadDataWithBaseURL("https://api.tianditu.gov.cn", html, "text/html", "UTF-8", null);
        tvStatus.setText("正在加载地图...");
    }
    
    /**
     * Search for address using Tianditu search service
     * @param address The address to search for
     */
    private void searchAddress(String address) {
        tvStatus.setText("正在搜索地址...");
        Log.d(TAG, "searchAddress: Searching for: " + address);
        
        // Run search in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Call Tianditu search API
                    TiandituAPI.SearchResult result = tiandituAPI.search(address);
                    Log.d(TAG, "searchAddress: API result: " + result.success + " - " + result.message);
                    
                    // Update UI on main thread
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            handleSearchResult(result, address);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "searchAddress: Error calling API", e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setText("搜索失败: " + e.getMessage());
                            Toast.makeText(MainActivity.this, "搜索失败", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }
    
    /**
     * Handle search API result
     * @param result Result from Tianditu API
     * @param address Original address searched
     */
    private void handleSearchResult(TiandituAPI.SearchResult result, String address) {
        Log.d(TAG, "handleSearchResult: Processing result for: " + address);
        
        if (result.success && result.pois != null && !result.pois.isEmpty()) {
            if (result.pois.size() == 1) {
                // 只有一个结果，直接显示
                TiandituAPI.POI poi = result.pois.get(0);
                selectPOI(poi);
            } else {
                // 多个结果，显示选择对话框
                showPOISelectionDialog(result.pois, address);
            }
        } else {
            // 搜索失败，显示错误信息
            tvStatus.setText("未找到该地址");
            Toast.makeText(this, "未找到该地址", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show POI selection dialog when multiple results are found
     * @param pois List of POIs to choose from
     * @param originalAddress Original search address
     */
    private void showPOISelectionDialog(List<TiandituAPI.POI> pois, String originalAddress) {
        Log.d(TAG, "showPOISelectionDialog: Showing " + pois.size() + " POIs for: " + originalAddress);
        
        // Create list of display strings for each POI
        List<String> poiDisplayList = new ArrayList<>();
        for (TiandituAPI.POI poi : pois) {
            String displayText = poi.name;
            if (poi.address != null && !poi.address.isEmpty() && !poi.address.equals(poi.name)) {
                displayText += " - " + poi.address;
            }
            poiDisplayList.add(displayText);
        }
        
        // Create array adapter for the dialog
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.select_dialog_singlechoice, poiDisplayList);
        
        // Create and show dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("选择地址 (" + pois.size() + " 个结果)")
                .setAdapter(adapter, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        TiandituAPI.POI selectedPOI = pois.get(which);
                        Log.d(TAG, "showPOISelectionDialog: User selected POI: " + selectedPOI.name);
                        selectPOI(selectedPOI);
                    }
                })
                .setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        tvStatus.setText("已取消选择");
                        Log.d(TAG, "showPOISelectionDialog: User cancelled selection");
                    }
                })
                .setCancelable(true);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    
    /**
     * Select a POI and update the map
     * @param poi The selected POI
     */
    private void selectPOI(TiandituAPI.POI poi) {
        double longitude = poi.getLongitude();
        double latitude = poi.getLatitude();
        
        if (longitude != 0 && latitude != 0) {
            updateMapWithLocation(longitude, latitude, poi.name);
            tvStatus.setText("找到位置: " + poi.name + " (" + longitude + ", " + latitude + ")");
            Log.d(TAG, "selectPOI: Selected POI coordinates: " + longitude + ", " + latitude);
        } else {
            tvStatus.setText("未找到该地址");
            Toast.makeText(this, "未找到该地址", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Update map to show the found location
     * @param longitude Longitude coordinate
     * @param latitude Latitude coordinate
     * @param address Address description
     */
    private void updateMapWithLocation(double longitude, double latitude, String address) {
        Log.d(TAG, "updateMapWithLocation: Updating map to " + latitude + ", " + longitude);
        String html = generateTiandituMapHTML(longitude, latitude, address);
        webView.loadDataWithBaseURL("https://api.tianditu.gov.cn", html, "text/html", "UTF-8", null);
    }
    
    /**
     * Generate HTML for map display using Tianditu JavaScript API
     * @param longitude Longitude coordinate
     * @param latitude Latitude coordinate
     * @param address Address description
     * @return HTML string for WebView
     */
    private String generateTiandituMapHTML(double longitude, double latitude, String address) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'/>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no'/>" +
                "<title>天地图</title>" +
                "<script type='text/javascript' src='https://api.tianditu.gov.cn/api?v=4.0&tk=" + TIANDITU_API_KEY + "'></script>" +
                "<style>" +
                "body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; font-family: Arial, sans-serif; }" +
                "#mapDiv { position: absolute; width: 100%; height: 100%; background: #f0f0f0; }" +
                ".debug { position: absolute; top: 10px; left: 10px; background: rgba(255,255,255,0.9); padding: 10px; border-radius: 5px; font-size: 12px; z-index: 1000; max-width: 200px; }" +
                ".error { color: red; }" +
                ".success { color: green; }" +
                "</style>" +
                "</head>" +
                "<body onLoad='onLoad()'>" +
                "<div class='debug' id='debugInfo' style='display:none;'>正在加载天地图...</div>" +
                "<div id='mapDiv'></div>" +
                "<script>" +
                "var map;" +
                "var zoom = 15;" +
                "var centerLon = " + longitude + ";" +
                "var centerLat = " + latitude + ";" +
                "var address = '" + address.replace("'", "\\'") + "';" +
                "" +
                "function updateDebugInfo(message, isError) {" +
                "  var debugDiv = document.getElementById('debugInfo');" +
                "  if (debugDiv) {" +
                "    var className = isError ? 'error' : 'success';" +
                "    debugDiv.innerHTML += '<br/><span class=\"' + className + '\">' + new Date().toLocaleTimeString() + ': ' + message + '</span>';" +
                "  }" +
                "  console.log(message);" +
                "}" +
                "" +
                "function toggleDebugVisibility(show) {" +
                "  var debugDiv = document.getElementById('debugInfo');" +
                "  if (debugDiv) {" +
                "    debugDiv.style.display = show ? 'block' : 'none';" +
                "  }" +
                "}" +
                "" +
                "function onLoad() {" +
                "  updateDebugInfo('onLoad 开始执行');" +
                "  " +
                "  try {" +
                "    updateDebugInfo('检查 T 对象: ' + (typeof T !== 'undefined' ? '存在' : '不存在'));" +
                "    " +
                "    if (typeof T === 'undefined') {" +
                "      updateDebugInfo('错误: 天地图API未加载', true);" +
                "      return;" +
                "    }" +
                "    " +
                "    updateDebugInfo('开始创建地图对象');" +
                "    map = new T.Map('mapDiv');" +
                "    updateDebugInfo('地图对象创建成功');" +
                "    " +
                "    updateDebugInfo('设置地图中心点: ' + centerLon + ', ' + centerLat);" +
                "    map.centerAndZoom(new T.LngLat(centerLon, centerLat), zoom);" +
                "    updateDebugInfo('地图中心点设置成功');" +
                "    " +
                "    updateDebugInfo('添加标记点');" +
                "    var marker = new T.Marker(new T.LngLat(centerLon, centerLat));" +
                "    map.addOverLay(marker);" +
                "    updateDebugInfo('标记点添加成功');" +
                "    " +
                "    updateDebugInfo('添加信息窗口');" +
                "    var infoWin = new T.InfoWindow();" +
                "    infoWin.setContent(address + '<br/>坐标: ' + centerLon + ', ' + centerLat);" +
                "    infoWin.openInfoWindow(map, new T.LngLat(centerLon, centerLat));" +
                "    updateDebugInfo('信息窗口添加成功');" +
                "    " +
                "    updateDebugInfo('天地图加载完成');" +
                "    " +
                "  } catch (e) {" +
                "    updateDebugInfo('错误: ' + e.message, true);" +
                "    console.error('Error loading Tianditu map:', e);" +
                "  }" +
                "}" +
                "" +
                "// 添加错误监听" +
                "window.onerror = function(msg, url, line, col, error) {" +
                "  updateDebugInfo('JavaScript错误: ' + msg + ' at ' + line + ':' + col, true);" +
                "  return false;" +
                "};" +
                "" +
                "// 检查API加载状态" +
                "setTimeout(function() {" +
                "  if (typeof T === 'undefined') {" +
                "    updateDebugInfo('超时: 天地图API未加载', true);" +
                "  }" +
                "}, 5000);" +
                "</script>" +
                "</body>" +
                "</html>";
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "位置权限已授予", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "位置权限被拒绝，部分功能可能无法使用", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) {
            webView.onPause();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView != null) {
            webView.destroy();
        }
    }
}
