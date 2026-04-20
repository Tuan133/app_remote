package hs.duongminhthuymien.remotehub.tv;

import java.util.ArrayList;
import java.util.List;

import hs.duongminhthuymien.remotehub.R;
import hs.duongminhthuymien.remotehub.model.TvApp;
import hs.duongminhthuymien.remotehub.model.TvDevice;

public final class TvQuickAppFactory {

    private TvQuickAppFactory() {
    }

    public static List<TvApp> getApps(TvDevice.Platform platform) {
        List<TvApp> apps = new ArrayList<>();

        if (platform == null) {
            platform = TvDevice.Platform.UNKNOWN;
        }

        switch (platform) {
            case ANDROID_TV:
                apps.add(new TvApp(
                        "com.netflix.ninja",
                        "Netflix",
                        "Mở Netflix trên Android TV",
                        R.drawable.ic_netflix
                ));
                apps.add(new TvApp(
                        "com.google.android.youtube.tv",
                        "YouTube",
                        "Mở YouTube trên Android TV",
                        R.drawable.ic_youtube
                ));
                apps.add(new TvApp(
                        "com.fptplay",
                        "FPT Play",
                        "Mở FPT Play nếu TV đã cài",
                        R.drawable.ic_fptplay
                ));
                apps.add(new TvApp(
                        "com.android.chrome",
                        "Browser",
                        "Mở trình duyệt nếu TV hỗ trợ",
                        R.drawable.ic_browser
                ));
                break;

            case LG:
                apps.add(new TvApp(
                        "netflix",
                        "Netflix",
                        "Mở Netflix trên LG TV",
                        R.drawable.ic_netflix
                ));
                apps.add(new TvApp(
                        "youtube.leanback.v4",
                        "YouTube",
                        "Mở YouTube trên LG TV",
                        R.drawable.ic_youtube
                ));
                apps.add(new TvApp(
                        "com.webos.app.browser",
                        "Browser",
                        "Mở trình duyệt LG",
                        R.drawable.ic_browser
                ));
                break;

            case SAMSUNG:
                apps.add(new TvApp(
                        "11101200001",
                        "Netflix",
                        "Mở Netflix trên Samsung TV",
                        R.drawable.ic_netflix
                ));
                apps.add(new TvApp(
                        "111299001912",
                        "YouTube",
                        "Mở YouTube trên Samsung TV",
                        R.drawable.ic_youtube
                ));
                apps.add(new TvApp(
                        "org.tizen.browser",
                        "Browser",
                        "Mở trình duyệt Samsung",
                        R.drawable.ic_browser
                ));
                break;

            case UNKNOWN:
            default:
                break;
        }

        return apps;
    }
}