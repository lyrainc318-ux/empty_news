package com.example.empty_news.pa;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.empty_news.R;

import java.util.List;

public class IconAdapter extends RecyclerView.Adapter<IconAdapter.ViewHolder> {
    private final List<IconItem> iconList;

    public IconAdapter(List<IconItem> iconList) {
        this.iconList = iconList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_icon, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IconItem item = iconList.get(position);
        holder.imageView.setImageResource(item.getIconRes());
        holder.textView.setText(item.getText());
        holder.imageView.setContentDescription(item.getContentDescription());

        // 调试日志
        Log.d("ADAPTER_DEBUG", "Position: " + position
                + " | IconRes: " + item.getIconRes()
                + " | Expected: " + R.drawable.ic_icon1);

        holder.itemView.setOnClickListener(v -> {
            try {
                Log.e("ACTIVITY_DEBUG", "开始启动流程");

                // 验证类存在性
                Class<?> scanClass = Class.forName("com.example.empty_news.pa.scan");
                Log.e("CLASS_VERIFY", "类加载成功: " + scanClass.getName());

                // 创建Intent并添加调试信息
                Intent intent = new Intent(v.getContext(), scanClass);
                intent.putExtra("DEBUG_SOURCE", "IconAdapter点击事件");

                // 添加启动标志组合
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

                // 启动前最终检查
                if (v.getContext() != null) {
                    Log.e("CONTEXT_VALID", "上下文有效，包名: " + v.getContext().getPackageName());

                    // 验证Activity是否存在
                    PackageManager pm = v.getContext().getPackageManager();
                    if (intent.resolveActivity(pm) != null) {
                        Log.e("ACTIVITY_FOUND", "找到目标Activity");
                        v.getContext().startActivity(intent);
                        Log.e("ACTIVITY_LAUNCHED", "启动指令已发送");
                    } else {
                        Log.e("ACTIVITY_MISSING", "未找到对应Activity");
                    }
                }
            } catch (ClassNotFoundException e) {
                Log.e("CLASS_ERROR", "类加载失败: " + e.getMessage());
            } catch (SecurityException e) {
                Log.e("SECURITY_ERROR", "安全异常: " + e.getMessage());
            } catch (Exception e) {
                Log.e("GENERAL_ERROR", "未知错误: " + e.getClass().getSimpleName());
            }
        });
    }

    @Override
    public int getItemCount() {
        return iconList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_view);
            textView = itemView.findViewById(R.id.text_view);
        }
    }
}