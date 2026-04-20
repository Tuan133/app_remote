package hs.duongminhthuymien.remotehub.tv;

import android.content.Context;
import android.util.Log;

import com.connectsdk.core.AppInfo;
import com.connectsdk.core.ExternalInputInfo;
import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.device.ConnectableDeviceListener;
import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.service.DeviceService;
import com.connectsdk.service.capability.ExternalInputControl;
import com.connectsdk.service.capability.KeyControl;
import com.connectsdk.service.capability.Launcher;
import com.connectsdk.service.capability.MediaControl;
import com.connectsdk.service.capability.TextInputControl;
import com.connectsdk.service.capability.VolumeControl;
import com.connectsdk.service.command.ServiceCommandError;

import java.util.List;
import java.util.Map;

import hs.duongminhthuymien.remotehub.RemoteCommand;
import hs.duongminhthuymien.remotehub.model.TvDevice;

public class LgTvController implements TvController {

    private static final String TAG = "LgTvController";

    private static Context appContext;
    private static ConnectableDevice liveDevice;

    private TvDevice connectedDevice;
    private boolean mediaPlayingGuess = false;
    private boolean mutedGuess = false;

    public static void init(Context context) {
        appContext = context.getApplicationContext();

        try {
            DiscoveryManager.init(appContext);
        } catch (Exception ignored) {
        }

        DiscoveryManager.getInstance().registerDefaultDeviceTypes();
        DiscoveryManager.getInstance().start();
    }

    private ConnectableDevice findByIp(String ip) {
        if (appContext == null || ip == null || ip.trim().isEmpty()) {
            return null;
        }

        Map<String, ConnectableDevice> devices = DiscoveryManager.getInstance().getAllDevices();
        for (ConnectableDevice d : devices.values()) {
            if (ip.equals(d.getIpAddress())) {
                return d;
            }
        }
        return null;
    }

    @Override
    public boolean connect(TvDevice device) {
        if (device == null || appContext == null) {
            return false;
        }

        ConnectableDevice found = findByIp(device.getIpAddress());
        if (found == null) {
            Log.e(TAG, "LG TV not found in discovery list: " + device.getIpAddress());
            return false;
        }

        found.addListener(new ConnectableDeviceListener() {
            @Override
            public void onDeviceReady(ConnectableDevice device) {
                liveDevice = device;
                Log.d(TAG, "LG TV connected: " + device.getFriendlyName());
            }

            @Override
            public void onDeviceDisconnected(ConnectableDevice device) {
                if (liveDevice == device) {
                    liveDevice = null;
                }

                if (connectedDevice != null
                        && device.getIpAddress() != null
                        && device.getIpAddress().equals(connectedDevice.getIpAddress())) {
                    connectedDevice = null;
                }

                mediaPlayingGuess = false;
                mutedGuess = false;
                Log.d(TAG, "LG TV disconnected");
            }

            @Override
            public void onPairingRequired(ConnectableDevice device,
                                          DeviceService service,
                                          DeviceService.PairingType pairingType) {
                Log.d(TAG, "Pairing required on LG TV");
            }

            @Override
            public void onCapabilityUpdated(ConnectableDevice device,
                                            List<String> added,
                                            List<String> removed) {
            }

            @Override
            public void onConnectionFailed(ConnectableDevice device, ServiceCommandError error) {
                Log.e(TAG, "LG connect failed: " + (error != null ? error.getMessage() : "unknown"));
            }
        });

        found.connect();
        connectedDevice = device;
        liveDevice = found;
        return true;
    }

    @Override
    public boolean isConnected() {
        return liveDevice != null && liveDevice.isConnected();
    }

    @Override
    public void disconnect() {
        if (liveDevice != null) {
            try {
                liveDevice.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "disconnect error", e);
            }
        }

        liveDevice = null;
        connectedDevice = null;
        mediaPlayingGuess = false;
        mutedGuess = false;
    }

    @Override
    public boolean sendCommand(RemoteCommand command) {
        if (!isConnected() || command == null) {
            return false;
        }

        KeyControl keyControl = liveDevice.getCapability(KeyControl.class);
        VolumeControl volumeControl = liveDevice.getCapability(VolumeControl.class);
        MediaControl mediaControl = liveDevice.getCapability(MediaControl.class);

        switch (command) {
            case HOME:
                if (keyControl == null) return false;
                keyControl.home(null);
                return true;

            case BACK:
                if (keyControl == null) return false;
                keyControl.back(null);
                return true;

            case OK:
                if (keyControl == null) return false;
                keyControl.ok(null);
                return true;

            case DPAD_UP:
                if (keyControl == null) return false;
                keyControl.up(null);
                return true;

            case DPAD_DOWN:
                if (keyControl == null) return false;
                keyControl.down(null);
                return true;

            case DPAD_LEFT:
                if (keyControl == null) return false;
                keyControl.left(null);
                return true;

            case DPAD_RIGHT:
                if (keyControl == null) return false;
                keyControl.right(null);
                return true;

            case VOLUME_UP:
                if (volumeControl == null) {
                    Log.d(TAG, "VolumeControl not supported");
                    return false;
                }
                volumeControl.volumeUp(null);
                return true;

            case VOLUME_DOWN:
                if (volumeControl == null) {
                    Log.d(TAG, "VolumeControl not supported");
                    return false;
                }
                volumeControl.volumeDown(null);
                return true;

            case MUTE:
                if (volumeControl == null) {
                    Log.d(TAG, "VolumeControl not supported");
                    return false;
                }
                mutedGuess = !mutedGuess;
                volumeControl.setMute(mutedGuess, null);
                return true;

            case CHANNEL_UP:
                Log.d(TAG, "CHANNEL_UP not supported by current LG SDK");
                return false;

            case CHANNEL_DOWN:
                Log.d(TAG, "CHANNEL_DOWN not supported by current LG SDK");
                return false;

            case MEDIA_PREVIOUS:
                if (mediaControl == null) {
                    Log.d(TAG, "MediaControl not supported");
                    return false;
                }
                mediaControl.previous(null); // deprecated nhưng vẫn dùng được
                return true;

            case MEDIA_REWIND:
                if (mediaControl == null) {
                    Log.d(TAG, "MediaControl not supported");
                    return false;
                }
                mediaControl.rewind(null);
                return true;

            case MEDIA_PLAY_PAUSE:
                if (mediaControl == null) {
                    Log.d(TAG, "MediaControl not supported");
                    return false;
                }

                if (mediaPlayingGuess) {
                    mediaControl.pause(null);
                } else {
                    mediaControl.play(null);
                }
                mediaPlayingGuess = !mediaPlayingGuess;
                return true;

            case MEDIA_FAST_FORWARD:
                if (mediaControl == null) {
                    Log.d(TAG, "MediaControl not supported");
                    return false;
                }
                mediaControl.fastForward(null);
                return true;

            case MEDIA_NEXT:
                if (mediaControl == null) {
                    Log.d(TAG, "MediaControl not supported");
                    return false;
                }
                mediaControl.next(null); // deprecated nhưng vẫn dùng được
                return true;

            case INFO:
                Log.d(TAG, "INFO command is not mapped for current LG SDK");
                return false;

            default:
                Log.d(TAG, "Command not mapped yet for LG: " + command);
                return false;
        }
    }

    @Override
    public boolean sendText(String text) {
        if (!isConnected() || text == null || text.trim().isEmpty()) {
            return false;
        }

        TextInputControl inputControl = liveDevice.getCapability(TextInputControl.class);
        if (inputControl == null) {
            Log.d(TAG, "TextInputControl not supported");
            return false;
        }

        inputControl.sendText(text);
        return true;
    }

    @Override
    public boolean launchApp(String appId) {
        if (!isConnected() || appId == null || appId.trim().isEmpty()) {
            return false;
        }

        Launcher launcher = liveDevice.getCapability(Launcher.class);
        if (launcher == null) {
            Log.d(TAG, "Launcher not supported");
            return false;
        }

        String key = appId.trim().toLowerCase();

        switch (key) {
            case "youtube":
                launcher.launchYouTube("", null);
                return true;

            case "netflix":
                launcher.launchNetflix("", null);
                return true;

            case "browser":
                launcher.launchBrowser("https://www.google.com", null);
                return true;

            case "fptplay":
                return launchByAppNameContains("fpt", launcher);

            default:
                return launchByAppNameContains(key, launcher);
        }
    }

    private boolean launchByAppNameContains(final String keyword, final Launcher launcher) {
        if (keyword == null || keyword.trim().isEmpty() || launcher == null) {
            return false;
        }

        try {
            launcher.getAppList(new Launcher.AppListListener() {
                @Override
                public void onSuccess(List<AppInfo> appList) {
                    if (appList == null || appList.isEmpty()) {
                        Log.d(TAG, "App list is empty");
                        return;
                    }

                    for (AppInfo app : appList) {
                        String name = app.getName() != null ? app.getName().toLowerCase() : "";
                        String id = app.getId() != null ? app.getId().toLowerCase() : "";

                        if (name.contains(keyword) || id.contains(keyword)) {
                            launcher.launchApp(app.getId(), null);
                            Log.d(TAG, "Launched app: " + app.getName() + " / " + app.getId());
                            return;
                        }
                    }

                    Log.d(TAG, "No app matched keyword: " + keyword);
                }

                @Override
                public void onError(ServiceCommandError error) {
                    Log.e(TAG, "getAppList error: "
                            + (error != null ? error.getMessage() : "unknown"));
                }
            });

            return true;
        } catch (Exception e) {
            Log.e(TAG, "launchByAppNameContains error", e);
            return false;
        }
    }

    @Override
    public boolean switchInput(String inputId) {
        if (!isConnected() || inputId == null || inputId.trim().isEmpty()) {
            return false;
        }

        ExternalInputControl inputControl = liveDevice.getCapability(ExternalInputControl.class);
        if (inputControl == null) {
            Log.d(TAG, "ExternalInputControl not supported");
            return false;
        }

        final String target = inputId.trim().toLowerCase();

        inputControl.getExternalInputList(new ExternalInputControl.ExternalInputListListener() {
            @Override
            public void onSuccess(List<ExternalInputInfo> inputList) {
                if (inputList == null || inputList.isEmpty()) {
                    Log.d(TAG, "External input list is empty");
                    return;
                }

                for (ExternalInputInfo info : inputList) {
                    String name = info.getName() != null ? info.getName().toLowerCase() : "";
                    String id = info.getId() != null ? info.getId().toLowerCase() : "";

                    if (name.contains(target) || id.contains(target)) {
                        inputControl.setExternalInput(info, null);
                        Log.d(TAG, "Switched input to: " + info.getName());
                        return;
                    }
                }

                Log.d(TAG, "No input matched: " + target);
            }

            @Override
            public void onError(ServiceCommandError error) {
                Log.e(TAG, "getExternalInputList error: "
                        + (error != null ? error.getMessage() : "unknown"));
            }
        });

        return true;
    }

    @Override
    public String getConnectedDeviceName() {
        if (liveDevice != null && liveDevice.getFriendlyName() != null) {
            return liveDevice.getFriendlyName();
        }
        return connectedDevice != null ? connectedDevice.getName() : null;
    }
}