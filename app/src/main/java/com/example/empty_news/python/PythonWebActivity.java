package com.example.empty_news.python;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.example.empty_news.R;

public class PythonWebActivity extends AppCompatActivity {

    private WebView mWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_python_web);

        // 初始化 WebView
        mWebView = findViewById(R.id.webview);
        setupWebView();

        // 加载 HTML 页面
        mWebView.loadUrl("file:///android_asset/python_runner.html");
    }

    private void setupWebView() {
        WebSettings webSettings = mWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);  // 启用 JavaScript
        webSettings.setDomStorageEnabled(true);  // 允许 DOM 存储
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);  // 默认缓存模式

        // 设置 WebView 客户端
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // 页面加载完成后执行 Python 代码
                executePythonCode();
            }
        });
    }

    private void executePythonCode() {
        // 使用 JavaScript 调用 Pyodide 执行 Python 代码
        String pythonCode =
                "import sys\n" +
                        "print('Python version:', sys.version)\n" +
                        "print('Hello from Python!')\n" +
                        "\n" +
                        "# 示例计算\n" +
                        "result = sum(range(1, 101))\n" +
                        "print('Sum of 1-100 is:', result)\n" +
                        "\n" +
                        "# 从 Python 返回结果到 JavaScript\n" +
                        "result";

        String jsCode = String.format(
                "async function runPython() {\n" +
                        "  await pyodide.loadPackage('micropip');\n" +  // 加载 micropip（用于安装包）
                        "  const outputDiv = document.getElementById('output');\n" +
                        "  outputDiv.innerHTML += '<p>Loading Pyodide...</p>';\n" +
                        "  \n" +
                        "  try {\n" +
                        "    pyodide.runPython('%s');\n" +
                        "    outputDiv.innerHTML += '<p>Python code executed successfully!</p>';\n" +
                        "  } catch (error) {\n" +
                        "    outputDiv.innerHTML += '<p style=\"color:red\">Error: ' + error + '</p>';\n" +
                        "  }\n" +
                        "}\n" +
                        "runPython();",
                escapeJsString(pythonCode)
        );

        // 执行 JavaScript 代码
        mWebView.evaluateJavascript(jsCode, null);
    }

    // 转义字符串中的特殊字符以便在 JavaScript 中使用
    private String escapeJsString(String input) {
        return input
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    @Override
    public void onBackPressed() {
        if (mWebView.canGoBack()) {
            mWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}