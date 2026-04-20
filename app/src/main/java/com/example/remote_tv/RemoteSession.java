package hs.duongminhthuymien.remotehub;

import android.content.Context;

import hs.duongminhthuymien.remotehub.model.ConnectionState;
import hs.duongminhthuymien.remotehub.model.TvDevice;
import hs.duongminhthuymien.remotehub.storage.PrefsManager;
import hs.duongminhthuymien.remotehub.tv.LgTvController;
import hs.duongminhthuymien.remotehub.tv.TvController;
import hs.duongminhthuymien.remotehub.tv.TvControllerFactory;

public class RemoteSession {

    private static RemoteSession instance;

    private final PrefsManager prefsManager;
    private TvDevice connectedDevice;
    private ConnectionState connectionState = ConnectionState.DISCONNECTED;
    private TvController controller;

    private RemoteSession(Context context) {
        Context appContext = context.getApplicationContext();
        prefsManager = new PrefsManager(appContext);

        LgTvController.init(appContext);
    }

    public static synchronized RemoteSession getInstance(Context context) {
        if (instance == null) {
            instance = new RemoteSession(context);
        }
        return instance;
    }

    public boolean connect(TvDevice device) {
        if (device == null) return false;

        connectionState = ConnectionState.CONNECTING;

        controller = TvControllerFactory.create(device);
        if (controller == null) {
            connectionState = ConnectionState.DISCONNECTED;
            return false;
        }

        boolean success = controller.connect(device);
        if (!success) {
            connectionState = ConnectionState.DISCONNECTED;
            return false;
        }

        connectedDevice = device;
        connectionState = ConnectionState.CONNECTED;

        // SỬA Ở ĐÂY
        prefsManager.saveLastTv(device);

        return true;
    }

    public boolean reconnectLastDevice() {
        TvDevice lastDevice = prefsManager.getLastTvDevice();
        if (lastDevice == null) return false;

        return connect(lastDevice);
    }

    public void disconnect() {
        if (controller != null) {
            controller.disconnect();
        }
        connectedDevice = null;
        connectionState = ConnectionState.DISCONNECTED;
    }

    public boolean isConnected() {
        return controller != null && controller.isConnected();
    }

    public TvDevice getConnectedDevice() {
        return connectedDevice;
    }

    public String getConnectedDeviceName() {
        if (controller != null && controller.getConnectedDeviceName() != null) {
            return controller.getConnectedDeviceName();
        }
        return connectedDevice != null ? connectedDevice.getName() : null;
    }

    public String getLastConnectedMacAddress() {
        return prefsManager.getLastTvMac();
    }

    public ConnectionState getConnectionState() {
        return connectionState;
    }

    public boolean sendCommand(RemoteCommand command) {
        return controller != null && controller.sendCommand(command);
    }

    public boolean sendText(String text) {
        return controller != null && controller.sendText(text);
    }

    public boolean launchApp(String appId) {
        return controller != null && controller.launchApp(appId);
    }

    public boolean switchInput(String inputId) {
        return controller != null && controller.switchInput(inputId);
    }

    public void clearSavedSession() {
        prefsManager.clearLastTv();
    }
}