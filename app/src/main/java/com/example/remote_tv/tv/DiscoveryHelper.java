package hs.duongminhthuymien.remotehub.tv;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.discovery.DiscoveryManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import hs.duongminhthuymien.remotehub.model.TvDevice;

public class DiscoveryHelper {

    public interface DiscoveryCallback {
        void onDevicesFound(List<TvDevice> devices);
    }

    private final Context context;

    public DiscoveryHelper(Context context) {
        this.context = context.getApplicationContext();
        LgTvController.init(this.context);
    }

    public void discover(DiscoveryCallback callback) {
        DiscoveryManager.getInstance().start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Map<String, ConnectableDevice> all = DiscoveryManager.getInstance().getAllDevices();
            List<TvDevice> result = new ArrayList<>();

            for (ConnectableDevice device : all.values()) {
                String name = device.getFriendlyName() != null ? device.getFriendlyName() : "LG TV";
                String ip = device.getIpAddress() != null ? device.getIpAddress() : "";
                result.add(new TvDevice(
                        name,
                        ip,
                        "",
                        TvDevice.Platform.LG
                ));
            }

            callback.onDevicesFound(result);
        }, 1800);
    }
}