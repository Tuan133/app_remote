package hs.duongminhthuymien.remotehub.tv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import hs.duongminhthuymien.remotehub.R;
import hs.duongminhthuymien.remotehub.model.TvApp;

public class QuickAppAdapter extends RecyclerView.Adapter<QuickAppAdapter.AppViewHolder> {

    public interface OnAppOpenClickListener {
        void onOpenClick(TvApp app);
    }

    private final List<TvApp> appList = new ArrayList<>();
    private final OnAppOpenClickListener listener;

    public QuickAppAdapter(OnAppOpenClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<TvApp> data) {
        appList.clear();
        if (data != null) {
            appList.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quick_app, parent, false);
        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        holder.bind(appList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return appList.size();
    }

    static class AppViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imgAppIcon;
        private final TextView txtAppName;
        private final TextView txtAppDesc;
        private final Button btnOpenApp;

        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAppIcon = itemView.findViewById(R.id.imgAppIcon);
            txtAppName = itemView.findViewById(R.id.txtAppName);
            txtAppDesc = itemView.findViewById(R.id.txtAppDesc);
            btnOpenApp = itemView.findViewById(R.id.btnOpenApp);
        }

        public void bind(final TvApp app, final OnAppOpenClickListener listener) {
            txtAppName.setText(app.getName());
            txtAppDesc.setText(app.getDescription());
            imgAppIcon.setImageResource(app.getIconResId());

            btnOpenApp.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOpenClick(app);
                }
            });
        }
    }
}