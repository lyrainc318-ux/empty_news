package com.example.empty_news.chinese;

import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import com.example.empty_news.R;

public class ChineseInputMethodService extends InputMethodService
        implements KeyboardView.OnKeyboardActionListener {

    private static final String TAG = "ChineseIME";

    private KeyboardView keyboardView;
    private Keyboard lowercaseKeyboard;
    private Keyboard uppercaseKeyboard;
    private Keyboard chineseKeyboard;
    private Keyboard symbolKeyboard;
    private Keyboard currentKeyboard;

    private boolean isCaps = false;
    private boolean isChineseMode = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "InputMethodService onCreate");
        // 在服务创建时初始化键盘资源，避免在视图创建时重复初始化
        initializeKeyboards();
    }

    // 将键盘初始化逻辑分离出来
    private void initializeKeyboards() {
        // 初始化键盘 (这些 XML 定义键盘按键布局，与 UI 布局 XML 不同)
        lowercaseKeyboard = new Keyboard(this, R.xml.qwerty);
        uppercaseKeyboard = new Keyboard(this, R.xml.qwerty_uppercase);
        chineseKeyboard = new Keyboard(this, R.xml.chinese);
        symbolKeyboard = new Keyboard(this, R.xml.symbols);
        currentKeyboard = lowercaseKeyboard; // 默认键盘
        Log.d(TAG, "Keyboards initialized");
    }

    @Override
    public View onCreateInputView() {
        Log.d(TAG, "onCreateInputView called");

        // 使用 Java 代码创建 KeyboardView，而不是从 XML 加载
        // 这符合您不依赖 XML 布局文件的偏好
        keyboardView = new KeyboardView(this, null); // 第二个参数 AttributeSet 通常传 null

        // 确保键盘已经初始化（虽然 onCreate 已经调用）
        if (lowercaseKeyboard == null) {
            Log.e(TAG, "Keyboards not initialized before onCreateInputView!");
            initializeKeyboards(); // 如果意外为空，则初始化
        }

        // 设置当前键盘和监听器
        keyboardView.setKeyboard(currentKeyboard);
        keyboardView.setOnKeyboardActionListener(this);
        keyboardView.setPreviewEnabled(false);

        Log.d(TAG, "Keyboard view created successfully with pure Java");
        return keyboardView; // 返回新创建的 KeyboardView 实例
    }

    @Override
    public View onCreateCandidatesView() {
        // 如果需要候选词视图（如拼音候选、词组候选），可以在这里创建
        // 对于简单的键盘，通常返回 null
        return null;
    }

    @Override
    public void onStartInput(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        Log.d(TAG, "onStartInput called, inputType: " + attribute.inputType);

        // 根据输入类型选择合适的键盘
        if (attribute != null) { // 确保 attribute 不为 null
            switch (attribute.inputType & InputType.TYPE_MASK_CLASS) {
                case InputType.TYPE_CLASS_NUMBER:
                case InputType.TYPE_CLASS_DATETIME:
                case InputType.TYPE_CLASS_PHONE:
                    if (currentKeyboard != symbolKeyboard) {
                        currentKeyboard = symbolKeyboard;
                        keyboardView.setKeyboard(currentKeyboard);
                    }
                    break;
                default:
                    // 对于文本输入，可能需要根据是否是中文模式决定键盘
                    if (isChineseMode) {
                        if (currentKeyboard != chineseKeyboard) {
                            currentKeyboard = chineseKeyboard;
                            keyboardView.setKeyboard(currentKeyboard);
                        }
                    } else {
                        if (currentKeyboard != lowercaseKeyboard) {
                            currentKeyboard = lowercaseKeyboard;
                            keyboardView.setKeyboard(currentKeyboard);
                        }
                    }
                    break;
            }
        }
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        Log.d(TAG, "onStartInputView called");

        // 确保键盘视图可见，并设置正确的键盘
        if (keyboardView != null) {
            keyboardView.setVisibility(View.VISIBLE);
            // 'closing' 通常在隐藏键盘前调用，这里调用可能不合适，移除它
            // keyboardView.closing();
            keyboardView.setKeyboard(currentKeyboard); // 确保显示正确的键盘
        }
    }

    @Override
    public void onFinishInput() {
        super.onFinishInput();
        Log.d(TAG, "onFinishInput called");
        if (keyboardView != null) {
            // 'closing' 通知 KeyboardView 即将关闭，通常在隐藏或切换时调用
            keyboardView.closing();
        }
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        Log.d(TAG, "onKey called: " + primaryCode);

        InputConnection inputConnection = getCurrentInputConnection();
        if (inputConnection == null) {
            Log.w(TAG, "InputConnection is null");
            return;
        }

        switch (primaryCode) {
            case Keyboard.KEYCODE_DELETE:
                handleDelete(inputConnection);
                break;

            case Keyboard.KEYCODE_SHIFT:
                handleShift();
                break;

            case Keyboard.KEYCODE_DONE:
                handleDone(inputConnection);
                break;

            case -10: // 假设这是您定义的中文切换键
                handleChineseToggle();
                break;

            case -11: // 假设这是您定义的符号键盘切换键
                handleSymbolToggle();
                break;

            case -12: // 假设这是您定义的返回字母键盘键
                handleBackToLetters();
                break;

            default:
                handleCharacter(primaryCode, inputConnection);
                break;
        }
    }

    private void handleDelete(InputConnection inputConnection) {
        if (inputConnection == null) return;

        CharSequence selectedText = inputConnection.getSelectedText(0);
        if (TextUtils.isEmpty(selectedText)) {
            // 删除光标前一个字符
            inputConnection.deleteSurroundingText(1, 0);
        } else {
            // 删除选中的文本
            inputConnection.commitText("", 1);
        }
    }

    private void handleShift() {
        isCaps = !isCaps;
        // 切换大小写键盘
        currentKeyboard = isCaps ? uppercaseKeyboard : lowercaseKeyboard;
        keyboardView.setKeyboard(currentKeyboard);
        keyboardView.invalidateAllKeys(); // 刷新按键显示状态
    }

    private void handleDone(InputConnection inputConnection) {
        if (inputConnection != null) {
            inputConnection.performEditorAction(EditorInfo.IME_ACTION_DONE);
        }
    }

    private void handleChineseToggle() {
        isChineseMode = !isChineseMode;
        // 切换到中文或英文键盘
        currentKeyboard = isChineseMode ? chineseKeyboard : lowercaseKeyboard;
        // 如果切换后是英文键盘且当前为大写，则使用大写键盘
        if (!isChineseMode && isCaps) {
            currentKeyboard = uppercaseKeyboard;
        }
        keyboardView.setKeyboard(currentKeyboard);
    }

    private void handleSymbolToggle() {
        currentKeyboard = symbolKeyboard;
        keyboardView.setKeyboard(currentKeyboard);
    }

    private void handleBackToLetters() {
        // 根据当前模式返回字母键盘
        if (isChineseMode) {
            currentKeyboard = chineseKeyboard; // 如果是中文模式，返回中文键盘
        } else {
            currentKeyboard = isCaps ? uppercaseKeyboard : lowercaseKeyboard; // 如果是英文模式，根据大小写返回
        }
        keyboardView.setKeyboard(currentKeyboard);
    }

    private void handleCharacter(int primaryCode, InputConnection inputConnection) {
        if (inputConnection == null) return;

        char code = (char) primaryCode;
        // 如果是字母且当前为大写状态，则转为大写
        if (Character.isLetter(code) && isCaps) {
            code = Character.toUpperCase(code);
        }
        inputConnection.commitText(String.valueOf(code), 1);

        // 如果输入了字母，可能需要重置大写锁定状态（取决于具体键盘行为）
        // 例如，如果按了字母键，可能需要取消大写锁定
        // if (isCaps && Character.isLetter(code)) {
        //     isCaps = false;
        //     // 更新键盘视图
        //     handleShift(); // 或者直接更新 currentKeyboard
        //     // currentKeyboard = lowercaseKeyboard;
        //     // keyboardView.setKeyboard(currentKeyboard);
        //     // keyboardView.invalidateAllKeys();
        // }
    }

    @Override
    public void onPress(int primaryCode) {
        // 按键按下时的处理，可以在这里播放音效或震动
        Log.d(TAG, "onPress: " + primaryCode);
    }

    @Override
    public void onRelease(int primaryCode) {
        // 按键释放时的处理
        Log.d(TAG, "onRelease: " + primaryCode);
    }

    @Override
    public void onText(CharSequence text) {
        InputConnection inputConnection = getCurrentInputConnection();
        if (inputConnection != null) {
            inputConnection.commitText(text, 1);
        }
    }

    @Override
    public void swipeDown() {
        // 向下滑动 - 可以用来关闭键盘
        requestHideSelf(0);
    }

    @Override
    public void swipeLeft() {
        // 向左滑动 - 可以定义切换到下一个输入法或键盘布局
        Log.d(TAG, "Swipe Left");
    }

    @Override
    public void swipeRight() {
        // 向右滑动 - 可以定义切换到上一个输入法或键盘布局
        Log.d(TAG, "Swipe Right");
    }

    @Override
    public void swipeUp() {
        // 向上滑动 - 可以定义其他功能
        Log.d(TAG, "Swipe Up");
    }
}