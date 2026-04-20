package hs.duongminhthuymien.remotehub.model;

public class TvApp {

    private final String appId;
    private final String name;
    private final String description;
    private final int iconResId;

    public TvApp(String appId, String name, String description, int iconResId) {
        this.appId = appId;
        this.name = name;
        this.description = description;
        this.iconResId = iconResId;
    }

    public String getAppId() {
        return appId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getIconResId() {
        return iconResId;
    }
}