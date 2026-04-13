package hs.duongminhthuymien.remotehub.model;

public class TvDevice {

    public enum Platform {
        LG,
        SAMSUNG,
        ANDROID_TV,
        UNKNOWN
    }

    private final String name;
    private final String ipAddress;
    private final String macAddress;
    private final Platform platform;

    public TvDevice(String name, String ipAddress, String macAddress, Platform platform) {
        this.name = name;
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
        this.platform = platform != null ? platform : Platform.UNKNOWN;
    }

    public String getName() {
        return name;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public Platform getPlatform() {
        return platform;
    }

    @Override
    public String toString() {
        return "TvDevice{" +
                "name='" + name + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", macAddress='" + macAddress + '\'' +
                ", platform=" + platform +
                '}';
    }
}