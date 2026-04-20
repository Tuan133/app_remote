package hs.duongminhthuymien.remotehub.tv;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import hs.duongminhthuymien.remotehub.R;
import hs.duongminhthuymien.remotehub.model.TvApp;
import hs.duongminhthuymien.remotehub.model.TvDevice;

public class QuickAppsActivity extends AppCompatActivity {

    private RecyclerView recyclerApps;
    private TextView txtEmpty;
    private QuickAppAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quick_apps);

        recyclerApps = findViewById(R.id.recyclerApps);
        txtEmpty = findViewById(R.id.txtEmpty);

        recyclerApps.setLayoutManager(new LinearLayoutManager(this));

        adapter = new QuickAppAdapter(app -> {
            TvController controller = TvSessionManager.getController();
            if (controller == null || !controller.isConnected()) {
                Toast.makeText(this, "Chưa kết nối TV", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = controller.launchApp(app.getAppId());
            Toast.makeText(
                    this,
                    ok ? "Đã gửi lệnh mở " + app.getName() : "Không mở được " + app.getName(),
                    Toast.LENGTH_SHORT
            ).show();
        });

        recyclerApps.setAdapter(adapter);
        loadApps();
    }

    private void loadApps() {
        TvController controller = TvSessionManager.getController();

        if (controller == null || !controller.isConnected()) {
            recyclerApps.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("Chưa có TV được kết nối");
            return;
        }

        TvDevice device = TvSessionManagerExt.getConnectedDevice();
        if (device == null) {
            recyclerApps.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("Không tìm thấy thông tin TV");
            return;
        }

        List<TvApp> apps = TvQuickAppFactory.getApps(device.getPlatform());

        if (apps == null || apps.isEmpty()) {
            recyclerApps.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("TV này chưa hỗ trợ Quick Apps");
            return;
        }

        txtEmpty.setVisibility(View.GONE);
        recyclerApps.setVisibility(View.VISIBLE);
        adapter.setData(apps);
    }
}