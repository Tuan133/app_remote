package hs.duongminhthuymien.remotehub.tv;

import hs.duongminhthuymien.remotehub.RemoteSession;

public class AppLauncherHelper {

    public boolean launchApp(RemoteSession session, String appId) {
        return session != null && session.isConnected() && appId != null;
    }
}