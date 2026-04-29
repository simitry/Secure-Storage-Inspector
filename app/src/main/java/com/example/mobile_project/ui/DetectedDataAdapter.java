package com.example.mobile_project.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mobile_project.R;
import com.example.mobile_project.model.DetectedData;
import java.util.List;

/**
 * Adapter to display DetectedData items in a RecyclerView.
 */
public class DetectedDataAdapter extends RecyclerView.Adapter<DetectedDataAdapter.ViewHolder> {

    private List<DetectedData> dataList;

    public DetectedDataAdapter(List<DetectedData> dataList) {
        this.dataList = dataList;
    }

    public void updateData(List<DetectedData> newList) {
        this.dataList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_detected_data, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetectedData data = dataList.get(position);

        holder.tvKey.setText(data.getKey());
        holder.tvType.setText("Type: " + data.getType());
        
        // Truncate value if too long
        String value = data.getValue();
        if (value.length() > 30) {
            value = value.substring(0, 27) + "...";
        }
        holder.tvValue.setText("Value: " + value);
        
        holder.tvRecommendation.setText("Rec: " + data.getRecommendation());
        holder.tvLocation.setText(data.getLocation());
        holder.tvRisk.setText(data.getRiskLevel());

        // Color coding for risk level
        switch (data.getRiskLevel()) {
            case "HIGH":
                holder.tvRisk.setBackgroundColor(Color.parseColor("#FFDDE1"));
                holder.tvRisk.setTextColor(Color.RED);
                break;
            case "MEDIUM":
                holder.tvRisk.setBackgroundColor(Color.parseColor("#FFF3E0"));
                holder.tvRisk.setTextColor(Color.parseColor("#EF6C00"));
                break;
            case "LOW":
            default:
                holder.tvRisk.setBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.tvRisk.setTextColor(Color.parseColor("#2E7D32"));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return dataList != null ? dataList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKey, tvValue, tvType, tvRisk, tvRecommendation, tvLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKey = itemView.findViewById(R.id.tv_key);
            tvValue = itemView.findViewById(R.id.tv_value);
            tvType = itemView.findViewById(R.id.tv_type);
            tvRisk = itemView.findViewById(R.id.tv_risk_level);
            tvRecommendation = itemView.findViewById(R.id.tv_recommendation);
            tvLocation = itemView.findViewById(R.id.tv_location);
        }
    }
}
