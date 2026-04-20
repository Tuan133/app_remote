package hs.duongminhthuymien.remotehub.tv;

import hs.duongminhthuymien.remotehub.RemoteCommand;
import hs.duongminhthuymien.remotehub.model.TvDevice;

public interface TvController {
    boolean connect(TvDevice device);
    boolean isConnected();
    void disconnect();

    boolean sendCommand(RemoteCommand command);
    boolean sendText(String text);

    boolean launchApp(String appId);
    boolean switchInput(String inputId);

    String getConnectedDeviceName();
}