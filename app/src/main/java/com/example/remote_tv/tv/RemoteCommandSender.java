package hs.duongminhthuymien.remotehub.tv;


import hs.duongminhthuymien.remotehub.RemoteCommand;

public interface RemoteCommandSender {
    boolean send(RemoteCommand command);
    boolean launchApp(String appId);
    boolean sendText(String text);
    boolean switchInput(String inputId);
    boolean isConnected();
}