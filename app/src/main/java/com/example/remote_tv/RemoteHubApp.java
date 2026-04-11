package hs.duongminhthuymien.remotehub;

import android.app.Application;
import com.connectsdk.discovery.DiscoveryManager;

public class RemoteHubApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DiscoveryManager.init(getApplicationContext());
    }
}