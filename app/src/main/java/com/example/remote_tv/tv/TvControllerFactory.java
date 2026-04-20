package hs.duongminhthuymien.remotehub.tv;

import hs.duongminhthuymien.remotehub.model.TvDevice;

public final class TvControllerFactory {

    private TvControllerFactory() {
    }

    public static TvController create(TvDevice device) {
        if (device == null) return null;

        switch (device.getPlatform()) {
            case LG:
                return new LgTvController();

            case SAMSUNG:
                return new SamsungTvController();

            case ANDROID_TV:
                return new AndroidTvController();

            case UNKNOWN:
            default:
                return null;
        }
    }
}