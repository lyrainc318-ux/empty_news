package com.example.empty_news.add;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;

public class jisuan extends Activity {

    private EditText inputEditText;
    private TextView latexOutputTextView;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 主布局 - 线性布局，垂直方向
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.WHITE);
        mainLayout.setGravity(Gravity.CENTER); // 整个内容居中
        mainLayout.setPadding(50, 100, 50, 50);

        // 输入框容器 - 使用相对居中的布局参数
        LinearLayout inputContainer = new LinearLayout(this);
        LinearLayout.LayoutParams inputContainerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputContainer.setLayoutParams(inputContainerParams);
        inputContainer.setGravity(Gravity.CENTER); // 容器内内容居中

        // 输入框
        inputEditText = new EditText(this);
        inputEditText.setHint("输入数学公式...");
        inputEditText.setGravity(Gravity.CENTER);
        inputEditText.setBackgroundColor(Color.WHITE);
        inputEditText.setPadding(20, 40, 20, 40);
        inputEditText.setTextSize(18);
        // 设置输入框宽度为匹配父容器，但限制最大宽度以保持居中效果
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputParams.width = 800; // 限制宽度，使输入框不会太宽
        inputParams.setMargins(0, 0, 0, 50); // 只设置底部边距
        inputEditText.setLayoutParams(inputParams);

        // 将输入框添加到居中容器
        inputContainer.addView(inputEditText);

        // 输出区域容器
        LinearLayout outputContainer = new LinearLayout(this);
        LinearLayout.LayoutParams outputContainerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, // 高度使用权重
                1.0f // 权重1，占据剩余空间
        );
        outputContainer.setLayoutParams(outputContainerParams);
        outputContainer.setGravity(Gravity.CENTER); // 水平居中

        // 输出区域容器 - ScrollView (用于长内容)
        scrollView = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        scrollParams.width = 800; // 限制宽度，与输入框对齐
        scrollParams.setMargins(0, 0, 0, 50); // 只设置底部边距
        scrollView.setLayoutParams(scrollParams);

        // 输出文本视图
        latexOutputTextView = new TextView(this);
        latexOutputTextView.setGravity(Gravity.CENTER);
        latexOutputTextView.setTextSize(20);
        latexOutputTextView.setTextColor(Color.BLACK);
        // 设置可复制
        latexOutputTextView.setTextIsSelectable(true);
        // 设置文本自动换行
        latexOutputTextView.setSingleLine(false);
        latexOutputTextView.setLineSpacing(10f, 1.2f);
        latexOutputTextView.setPadding(30, 30, 30, 30);

        // 将TextView放入ScrollView
        scrollView.addView(latexOutputTextView);

        // 将ScrollView添加到输出容器
        outputContainer.addView(scrollView);

        // 添加到主布局
        mainLayout.addView(inputContainer);
        mainLayout.addView(outputContainer);

        // 设置主布局为内容视图
        setContentView(mainLayout);

        // 监听输入变化
        inputEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLatexOutput(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // 初始化显示
        updateLatexOutput("");
    }

    private void updateLatexOutput(String input) {
        String latex = convertToLatex(input);
        latexOutputTextView.setText(latex);
    }

    private String convertToLatex(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        String result = input;

        // 1. 处理积分、求和、极限等大型操作符的上下限 (在处理分数前)
        result = result.replaceAll("(?<!\\\\)\\bsum\\s*_\\s*\\{([^}]+)\\}\\s*\\^\\s*\\{([^}]+)\\}", "\\\\sum_{\\{$1\\}}^{\\{$2\\}}");
        result = result.replaceAll("(?<!\\\\)\\bint\\s*_\\s*\\{([^}]+)\\}\\s*\\^\\s*\\{([^}]+)\\}", "\\\\int_{\\{$1\\}}^{\\{$2\\}}");
        result = result.replaceAll("(?<!\\\\)\\blim\\s*_\\s*\\{([^}]+)\\}", "\\\\lim_{\\{$1\\}}");

        // 2. 处理上下标 (必须在处理其他符号前进行，避免冲突)
        result = result.replaceAll("(?<!\\\\)([a-zA-Z0-9])\\^\\{([^}]+)\\}", "$1^{\\{$2\\}}");
        result = result.replaceAll("(?<!\\\\)([a-zA-Z0-9])\\^(\\S)", "$1^\\{$2\\}");
        result = result.replaceAll("(?<!\\\\)([a-zA-Z0-9])_\\{([^}]+)\\}", "$1_{\\{$2\\}}");
        result = result.replaceAll("(?<!\\\\)([a-zA-Z0-9])_(\\S)", "$1_\\{$2\\}");

        // 3. 处理分数
        result = result.replaceAll("(?<!\\\\)\\b([0-9]+(?:\\.[0-9]+)?)\\s*/\\s*([0-9]+(?:\\.[0-9]+)?)\\b", "\\\\frac\\{$1\\}\\{$2\\}");
        // 复杂分数 a/b 形式 (非嵌套)
        result = result.replaceAll("(?<!\\\\)\\b([a-zA-Z0-9]+)\\s*/\\s*([a-zA-Z0-9]+)\\b", "\\\\frac\\{$1\\}\\{$2\\}");

        // 4. 处理希腊字母
        result = result.replaceAll("(?<!\\\\)\\balpha\\b", "\\\\alpha");
        result = result.replaceAll("(?<!\\\\)\\bbeta\\b", "\\\\beta");
        result = result.replaceAll("(?<!\\\\)\\bgamma\\b", "\\\\gamma");
        result = result.replaceAll("(?<!\\\\)\\bGamma\\b", "\\\\Gamma");
        result = result.replaceAll("(?<!\\\\)\\bdelta\\b", "\\\\delta");
        result = result.replaceAll("(?<!\\\\)\\bDelta\\b", "\\\\Delta");
        result = result.replaceAll("(?<!\\\\)\\bvarepsilon\\b", "\\\\varepsilon");
        result = result.replaceAll("(?<!\\\\)\\bzeta\\b", "\\\\zeta");
        result = result.replaceAll("(?<!\\\\)\\btheta\\b", "\\\\theta");
        result = result.replaceAll("(?<!\\\\)\\bTheta\\b", "\\\\Theta");
        result = result.replaceAll("(?<!\\\\)\\biota\\b", "\\\\iota");
        result = result.replaceAll("(?<!\\\\)\\bkappa\\b", "\\\\kappa");
        result = result.replaceAll("(?<!\\\\)\\blambda\\b", "\\\\lambda");
        result = result.replaceAll("(?<!\\\\)\\bLambda\\b", "\\\\Lambda");
        result = result.replaceAll("(?<!\\\\)\\bmu\\b", "\\\\mu");
        result = result.replaceAll("(?<!\\\\)\\bnu\\b", "\\\\nu");
        result = result.replaceAll("(?<!\\\\)\\bxi\\b", "\\\\xi");
        result = result.replaceAll("(?<!\\\\)\\bXi\\b", "\\\\Xi");
        result = result.replaceAll("(?<!\\\\)\\bpi\\b", "\\\\pi");
        result = result.replaceAll("(?<!\\\\)\\bPi\\b", "\\\\Pi");
        result = result.replaceAll("(?<!\\\\)\\brho\\b", "\\\\rho");
        result = result.replaceAll("(?<!\\\\)\\bsigma\\b", "\\\\sigma");
        result = result.replaceAll("(?<!\\\\)\\bSigma\\b", "\\\\Sigma");
        result = result.replaceAll("(?<!\\\\)\\btau\\b", "\\\\tau");
        result = result.replaceAll("(?<!\\\\)\\bupsilon\\b", "\\\\upsilon");
        result = result.replaceAll("(?<!\\\\)\\bphi\\b", "\\\\phi");
        result = result.replaceAll("(?<!\\\\)\\bPhi\\b", "\\\\Phi");
        result = result.replaceAll("(?<!\\\\)\\bchi\\b", "\\\\chi");
        result = result.replaceAll("(?<!\\\\)\\bpsi\\b", "\\\\psi");
        result = result.replaceAll("(?<!\\\\)\\bPsi\\b", "\\\\Psi");
        result = result.replaceAll("(?<!\\\\)\\bomega\\b", "\\\\omega");
        result = result.replaceAll("(?<!\\\\)\\bOmega\\b", "\\\\Omega");

        // 5. 处理数学函数
        result = result.replaceAll("(?<!\\\\)\\bsin\\b", "\\\\sin");
        result = result.replaceAll("(?<!\\\\)\\bcos\\b", "\\\\cos");
        result = result.replaceAll("(?<!\\\\)\\btan\\b", "\\\\tan");
        result = result.replaceAll("(?<!\\\\)\\bln\\b", "\\\\ln");
        result = result.replaceAll("(?<!\\\\)\\blog\\b", "\\\\log");
        result = result.replaceAll("(?<!\\\\)\\bsqrt\\b", "\\\\sqrt");
        result = result.replaceAll("(?<!\\\\)\\blim\\b", "\\\\lim");
        result = result.replaceAll("(?<!\\\\)\\bint\\b", "\\\\int");
        result = result.replaceAll("(?<!\\\\)\\bsum\\b", "\\\\sum");
        result = result.replaceAll("(?<!\\\\)\\bprod\\b", "\\\\prod");
        result = result.replaceAll("(?<!\\\\)\\binfty\\b", "\\\\infty");
        result = result.replaceAll("(?<!\\\\)\\bpmod\\b", "\\\\pmod");
        result = result.replaceAll("(?<!\\\\)\\bmod\\b", "\\\\bmod");
        result = result.replaceAll("(?<!\\\\)\\bmax\\b", "\\\\max");
        result = result.replaceAll("(?<!\\\\)\\bmin\\b", "\\\\min");
        result = result.replaceAll("(?<!\\\\)\\bexp\\b", "\\\\exp");
        result = result.replaceAll("(?<!\\\\)\\barcsin\\b", "\\\\arcsin");
        result = result.replaceAll("(?<!\\\\)\\barccos\\b", "\\\\arccos");
        result = result.replaceAll("(?<!\\\\)\\barctan\\b", "\\\\arctan");

        // 6. 处理特殊符号
        result = result.replaceAll("(?<!\\\\)oo\\b", "\\\\infty");
        result = result.replaceAll("(?<!\\\\)infty\\b", "\\\\infty");
        result = result.replaceAll("(?<!\\\\)partial\\b", "\\\\partial");
        result = result.replaceAll("(?<!\\\\)nabla\\b", "\\\\nabla");
        result = result.replaceAll("(?<!\\\\)forall\\b", "\\\\forall");
        result = result.replaceAll("(?<!\\\\)exists\\b", "\\\\exists");
        result = result.replaceAll("(?<!\\\\)emptyset\\b", "\\\\emptyset");
        result = result.replaceAll("(?<!\\\\)varnothing\\b", "\\\\varnothing");
        result = result.replaceAll("(?<!\\\\)in\\b", "\\\\in");
        result = result.replaceAll("(?<!\\\\)notin\\b", "\\\\notin");
        result = result.replaceAll("(?<!\\\\)subset\\b", "\\\\subset");
        result = result.replaceAll("(?<!\\\\)subseteq\\b", "\\\\subseteq");
        result = result.replaceAll("(?<!\\\\)supset\\b", "\\\\supset");
        result = result.replaceAll("(?<!\\\\)supseteq\\b", "\\\\supseteq");
        result = result.replaceAll("(?<!\\\\)cup\\b", "\\\\cup");
        result = result.replaceAll("(?<!\\\\)cap\\b", "\\\\cap");
        result = result.replaceAll("(?<!\\\\)vee\\b", "\\\\vee");
        result = result.replaceAll("(?<!\\\\)wedge\\b", "\\\\wedge");
        result = result.replaceAll("(?<!\\\\)neg\\b", "\\\\neg");
        result = result.replaceAll("(?<!\\\\)implies\\b", "\\\\implies");
        result = result.replaceAll("(?<!\\\\)iff\\b", "\\\\iff");
        result = result.replaceAll("(?<!\\\\)cdot\\b", "\\\\cdot");
        result = result.replaceAll("(?<!\\\\)times\\b", "\\\\times");
        result = result.replaceAll("(?<!\\\\)pm\\b", "\\\\pm");
        result = result.replaceAll("(?<!\\\\)mp\\b", "\\\\mp");
        result = result.replaceAll("(?<!\\\\)approx\\b", "\\\\approx");
        result = result.replaceAll("(?<!\\\\)sim\\b", "\\\\sim");
        result = result.replaceAll("(?<!\\\\)cong\\b", "\\\\cong");
        result = result.replaceAll("(?<!\\\\)equiv\\b", "\\\\equiv");
        result = result.replaceAll("(?<!\\\\)propto\\b", "\\\\propto");
        result = result.replaceAll("(?<!\\\\)<=\\b", "\\\\leq");
        result = result.replaceAll("(?<!\\\\)>=\\b", "\\\\geq");
        result = result.replaceAll("(?<!\\\\)!=\\b", "\\\\neq");
        result = result.replaceAll("(?<!\\\\)~=\\b", "\\\\approx");

        // 7. 修正一些常见的空格或格式问题
        result = result.replaceAll("  +", " "); // 多个空格变一个
        result = result.replaceAll("\\s+", " "); // 多个空白字符变一个空格

        return result.trim();
    }
}