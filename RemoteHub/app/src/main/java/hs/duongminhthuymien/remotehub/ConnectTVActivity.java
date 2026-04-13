package hs.duongminhthuymien.remotehub;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.device.ConnectableDeviceListener;
import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.discovery.DiscoveryManagerListener;
import com.connectsdk.service.command.ServiceCommandError;

import java.util.ArrayList;
import java.util.List;

public class ConnectTVActivity extends AppCompatActivity implements DiscoveryManagerListener {

    private ListView listViewTv;
    private Button btnScanTv;

    private final List<ConnectableDevice> deviceList = new ArrayList<>();
    private final List<String> deviceNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    public static ConnectableDevice connectedDevice; // tạm thời để demo

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connect_tv);

        listViewTv = findViewById(R.id.listViewTv);
        btnScanTv = findViewById(R.id.btnScanTv);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                deviceNames
        );
        listViewTv.setAdapter(adapter);

        setupDiscovery();

        btnScanTv.setOnClickListener(v -> {
            deviceList.clear();
            deviceNames.clear();
            adapter.notifyDataSetChanged();

            DiscoveryManager.getInstance().start();
            Toast.makeText(this, "Scanning LG TVs...", Toast.LENGTH_SHORT).show();
        });

        listViewTv.setOnItemClickListener((parent, view, position, id) -> {
            ConnectableDevice device = deviceList.get(position);
            connectToDevice(device);
        });
    }

    private void setupDiscovery() {
        DiscoveryManager.init(getApplicationContext());

        DiscoveryManager discoveryManager = DiscoveryManager.getInstance();
        discoveryManager.setPairingLevel(DiscoveryManager.PairingLevel.ON);

        discoveryManager.addListener(this);
    }

    private void connectToDevice(ConnectableDevice device) {
        Toast.makeText(this, "Connecting to " + device.getFriendlyName(), Toast.LENGTH_SHORT).show();

        device.addListener(new ConnectableDeviceListener() {
            @Override
            public void onDeviceReady(@NonNull ConnectableDevice readyDevice) {
                runOnUiThread(() -> {
                    connectedDevice = readyDevice;

                    // LƯU TRỮ IP CỦA TV LẠI VÀO BỘ NHỚ LẦN ĐẦU KẾT NỐI THÀNH CÔNG
                    SharedPreferences prefs = getSharedPreferences("RemoteHubPrefs", Context.MODE_PRIVATE);
                    prefs.edit().putString("last_tv_ip", readyDevice.getIpAddress()).apply();

                    Intent intent = new Intent(ConnectTVActivity.this, MainActivity.class);
                    intent.putExtra("tv_name", readyDevice.getFriendlyName());
                    startActivity(intent);
                });
            }

            @Override
            public void onDeviceDisconnected(@NonNull ConnectableDevice device) {
                runOnUiThread(() ->
                        Toast.makeText(ConnectTVActivity.this, "Disconnected", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onPairingRequired(@NonNull ConnectableDevice device,
                                          @NonNull com.connectsdk.service.DeviceService service,
                                          @NonNull com.connectsdk.service.DeviceService.PairingType pairingType) {
                runOnUiThread(() ->
                        Toast.makeText(ConnectTVActivity.this,
                                "Please confirm pairing on TV",
                                Toast.LENGTH_LONG).show()
                );
            }

            @Override
            public void onCapabilityUpdated(@NonNull ConnectableDevice device,
                                            @NonNull List<String> added,
                                            @NonNull List<String> removed) {
            }

            @Override
            public void onConnectionFailed(@NonNull ConnectableDevice device, ServiceCommandError error) {
                runOnUiThread(() ->
                        Toast.makeText(ConnectTVActivity.this,
                                "Connect failed: " + error.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
            }
        });

        device.connect();
    }

    @Override
    protected void onResume() {
        super.onResume();
        DiscoveryManager.getInstance().start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        DiscoveryManager.getInstance().stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        DiscoveryManager.getInstance().removeListener(this);
    }

    @Override
    public void onDeviceAdded(DiscoveryManager manager, ConnectableDevice device) {
        // KIỂM TRA BỘ NHỚ XEM CÓ IP NÀY KHÔNG, CÓ THÌ TỰ CONNECT
        SharedPreferences prefs = getSharedPreferences("RemoteHubPrefs", Context.MODE_PRIVATE);
        String lastIp = prefs.getString("last_tv_ip", null);

        if (lastIp != null && lastIp.equals(device.getIpAddress())) {
            runOnUiThread(() -> connectToDevice(device));
            return;
        }

        runOnUiThread(() -> {
            if (!deviceList.contains(device)) {
                deviceList.add(device);
                deviceNames.add(device.getFriendlyName() != null
                        ? device.getFriendlyName()
                        : "LG TV");
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDeviceUpdated(DiscoveryManager manager, ConnectableDevice device) {
    }

    @Override
    public void onDeviceRemoved(DiscoveryManager manager, ConnectableDevice device) {
        runOnUiThread(() -> {
            int index = deviceList.indexOf(device);
            if (index >= 0) {
                deviceList.remove(index);
                deviceNames.remove(index);
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDiscoveryFailed(DiscoveryManager manager, ServiceCommandError error) {
        runOnUiThread(() ->
                Toast.makeText(this, "Discovery failed: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );
    }
}