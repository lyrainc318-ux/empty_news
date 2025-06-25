// DailyNotificationScheduler.java
// 包路径声明：表示这个类所在的文件夹位置（IDE会自动根据包名管理文件位置）
package com.example.empty_news.notice;

// 导入需要的Android系统类（就像做饭需要准备食材一样）
import android.app.AlarmManager;       // 系统闹钟服务
import android.app.PendingIntent;     // 延迟执行的"操作票"
import android.content.Context;        // 应用环境的全局信息（像应用的身份证）
import android.content.Intent;         // 用于启动组件（Activity/Service/Broadcast）的"快递包裹"
import android.os.Build;              // 获取手机系统版本信息
import android.provider.Settings;     // 系统设置页面
import android.util.Log;               // 日志工具（像日记本）
import androidx.annotation.RequiresApi; // 版本限制注解
import java.util.Calendar;             // 日期时间工具（像电子日历）

/**
 * 每日定时通知管理器
 * 作用：就像一个智能闹钟，每天固定时间提醒用户
 * 工作原理：
 * 1. 设置一个每天重复的"闹钟"
 * 2. 到时间后系统会触发我们的NotificationReceiver
 * 3. Receiver收到后显示通知
 */
public class DailyNotificationScheduler {
    // 日志标签：相当于给日志加个书签，方便查找（TAG习惯用全大写）
    private static final String TAG = "AlarmScheduler";

    // 请求码：就像取餐号，用来区分不同的PendingIntent（随便写个不重复的数字就行）
    public static final int ALARM_REQUEST_CODE = 1002;

    /**
     * 设置每日通知（这是主方法，需要从Activity调用）
     * 类比：设置一个每天早上7点响铃的闹钟
     * @param context 上下文：相当于应用的当前环境，必备参数
     */
    public static void scheduleDailyNotification(Context context) {
        // 第一步：获取系统闹钟服务（向系统申请使用闹钟功能）
        // 就像去物业那里借一个闹钟
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // 第二步：创建要执行的意图（设置闹钟响时要做什么）
        // 这里指定当闹钟触发时，系统要通知NotificationReceiver
        Intent intent = new Intent(context, NotificationReceiver.class);

        /**
         * 第三步：创建延迟执行的"操作票"（PendingIntent）
         * 参数解释：
         * context → 上下文
         * 1002 → 请求码（类似取件码，用于区分不同操作票）
         * intent → 要执行的操作（这里是要发送广播）
         * FLAG_UPDATE_CURRENT → 如果已有同款操作票，就更新内容
         * FLAG_IMMUTABLE → 操作票内容不可被修改（Android12+要求）
         *
         * 这就像填写快递单：
         * - 收件人：NotificationReceiver
         * - 包裹内容：发送广播
         * - 注意事项：如果已有相同快递就更新，且不能修改内容
         */
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 第四步：计算闹钟首次响铃时间（比如明天中午12:35）
        Calendar calendar = getNextTriggerTime();

        // 第五步：设置闹钟（不同Android版本有不同的设置方法）
        try {
            // 判断手机系统版本（类似判断手机型号）
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
                handleAndroid12PlusScheduling(alarmManager, calendar, pendingIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6.0+
                // 精确模式：即使手机省电休眠也会准时响铃
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,  // 使用实时时钟，休眠时唤醒设备
                        calendar.getTimeInMillis(), // 转换成毫秒数（计算机理解的时间格式）
                        pendingIntent
                );
            } else { // Android 6.0以下
                // 重复闹钟：每天同一时间响铃
                alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,  // 间隔时间：1天（24小时）
                        pendingIntent
                );
            }
        } catch (SecurityException e) { // 捕捉权限异常（比如没有允许精确闹钟）
            // 记录错误日志（类似写日记记录问题）
            Log.e(TAG, "设置精确闹钟权限被拒绝", e);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // 跳转到权限设置页面（引导用户开启权限）
                openAlarmSettings(context);
            }
        }
    }

    /**
     * 处理Android 12+的闹钟设置（特殊照顾新系统）
     * @param alarmManager 闹钟管理器
     * @param calendar     触发时间
     * @param pendingIntent 操作票
     */
    @RequiresApi(api = Build.VERSION_CODES.S) // 表示这个方法只在Android 12+生效
    private static void handleAndroid12PlusScheduling(AlarmManager alarmManager,
                                                      Calendar calendar,
                                                      PendingIntent pendingIntent) {
        // 检查是否有精确闹钟权限（Android12新增的权限）
        if (alarmManager.canScheduleExactAlarms()) {
            // 和Android 6.0+相同的设置方式
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        } else {
            // 抛出异常，让外层catch处理（相当于向上级报告权限问题）
            throw new SecurityException("精确闹钟权限未授予");
        }
    }

    /**
     * 计算下次触发时间（就像设置闹钟时间）
     * @return 设置好的时间对象
     * 执行步骤：
     * 1. 获取当前时间
     * 2. 设置为12:35
     * 3. 如果已经过了今天12:35，就设置为明天
     */
    private static Calendar getNextTriggerTime() {
        // 获取当前时间实例（相当于看现在几点）
        Calendar calendar = Calendar.getInstance();

        // 设置小时和分钟（注意HOUR_OF_DAY是24小时制）
        calendar.set(Calendar.HOUR_OF_DAY, 12); // 12点
        calendar.set(Calendar.MINUTE, 35);      // 35分
        calendar.set(Calendar.SECOND, 0);       // 0秒
        calendar.set(Calendar.MILLISECOND, 0);  // 0毫秒（精确到秒即可）

        // 检查时间是否已经过去（比如当前是下午1点，设置的12:35已经过了）
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            // 加1天（把闹钟设为明天的12:35）
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        return calendar;
    }

    /**
     * 打开精确闹钟设置页面（引导用户开启权限）
     * @param context 上下文
     */
    public static void openAlarmSettings(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // 仅Android12+需要
            // 创建打开系统设置的意图（就像告诉系统要打开哪个设置页面）
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            // 设置在新任务栈打开（避免和当前应用页面冲突）
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            // 跳转设置页面（相当于自动帮用户打开设置）
            context.startActivity(intent);
        }
    }
}