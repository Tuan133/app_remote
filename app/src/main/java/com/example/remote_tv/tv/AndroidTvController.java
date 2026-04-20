package hs.duongminhthuymien.remotehub.tv;

import android.util.Log;

import hs.duongminhthuymien.remotehub.RemoteCommand;
import hs.duongminhthuymien.remotehub.model.TvDevice;

public class AndroidTvController implements TvController {

    private static final String TAG = "AndroidTvController";
    private TvDevice connectedDevice;

    @Override
    public boolean connect(TvDevice device) {
        if (device == null) return false;
        connectedDevice = device;
        Log.d(TAG, "Connected Android TV: " + device.getIpAddress());
        return true;
    }

    @Override
    public boolean isConnected() {
        return connectedDevice != null;
    }

    @Override
    public void disconnect() {
        Log.d(TAG, "Disconnected");
        connectedDevice = null;
    }

    @Override
    public boolean sendCommand(RemoteCommand command) {
        if (!isConnected() || command == null) return false;
        Log.d(TAG, "sendCommand: " + command);
        return true;
    }

    @Override
    public boolean sendText(String text) {
        if (!isConnected() || text == null || text.trim().isEmpty()) return false;
        Log.d(TAG, "sendText: " + text);
        return true;
    }

    @Override
    public boolean launchApp(String appId) {
        if (!isConnected() || appId == null || appId.trim().isEmpty()) return false;

        Log.d(TAG, "launchApp package: " + appId);

        // TODO: thay bằng giao thức mở app thật của Android TV
        // Ví dụ sau này dùng ADB hoặc Android TV remote service
        return true;
    }

    @Override
    public boolean switchInput(String inputId) {
        if (!isConnected() || inputId == null || inputId.trim().isEmpty()) return false;

        Log.d(TAG, "switchInput: " + inputId);

        // TODO: gửi lệnh chuyển HDMI/AV/Input thật
        return true;
    }

    @Override
    public String getConnectedDeviceName() {
        return connectedDevice != null ? connectedDevice.getName() : "No device";
    }
}