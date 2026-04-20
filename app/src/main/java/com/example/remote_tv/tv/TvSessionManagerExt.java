package hs.duongminhthuymien.remotehub.tv;

import hs.duongminhthuymien.remotehub.model.TvDevice;

public final class TvSessionManagerExt {

    private static TvDevice connectedDevice;

    private TvSessionManagerExt() {
    }

    public static void setConnectedDevice(TvDevice device) {
        connectedDevice = device;
    }

    public static TvDevice getConnectedDevice() {
        return connectedDevice;
    }

    public static void clearDevice() {
        connectedDevice = null;
    }
}