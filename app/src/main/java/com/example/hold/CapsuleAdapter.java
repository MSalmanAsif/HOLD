package com.example.hold;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CapsuleAdapter extends RecyclerView.Adapter<CapsuleAdapter.VH> {

    private final List<CapsuleItem> items;
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public CapsuleAdapter(List<CapsuleItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_capsule, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CapsuleItem item = items.get(position);
        h.tvAppName.setText(item.appName);
        h.tvTitle.setText(item.title);
        h.tvBody.setText(item.body.isEmpty() ? "(No preview text)" : item.body);
        h.tvTime.setText(timeFmt.format(new Date(item.timestamp)));

        h.itemView.setOnClickListener(v -> {
            Context ctx = v.getContext();
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(item.packageName);
            if (launch != null) {
                ctx.startActivity(launch);
            } else {
                Toast.makeText(ctx, "App not found on device", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvAppName, tvTitle, tvBody, tvTime;

        VH(@NonNull View v) {
            super(v);
            tvAppName = v.findViewById(R.id.tvAppName);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvBody = v.findViewById(R.id.tvBody);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }
}