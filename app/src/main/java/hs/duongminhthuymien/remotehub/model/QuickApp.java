package hs.duongminhthuymien.remotehub.model;

public class QuickApp {
    private String name;
    private String appId;

    public QuickApp(String name, String appId) {
        this.name = name;
        this.appId = appId;
    }

    public String getName() {
        return name;
    }

    public String getAppId() {
        return appId;
    }
}