package hs.duongminhthuymien.remotehub.tv;

public final class TvSessionManager {

    private static TvController controller;

    private TvSessionManager() {
    }

    public static void setController(TvController tvController) {
        controller = tvController;
    }

    public static TvController getController() {
        return controller;
    }

    public static boolean isConnected() {
        return controller != null && controller.isConnected();
    }

    public static void clear() {
        if (controller != null) {
            controller.disconnect();
        }
        controller = null;
    }
}