package hs.duongminhthuymien.remotehub.tv;

public class WakeOnLanHelper {

    public boolean wake(String macAddress) {
        return macAddress != null && !macAddress.trim().isEmpty();
    }
}