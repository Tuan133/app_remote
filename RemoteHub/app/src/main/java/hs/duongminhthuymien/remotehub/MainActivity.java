package hs.duongminhthuymien.remotehub;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.service.capability.KeyControl;
import com.connectsdk.service.capability.Launcher;
import com.connectsdk.service.capability.PowerControl;
import com.connectsdk.service.capability.TVControl;
import com.connectsdk.service.capability.VolumeControl;
import com.connectsdk.service.capability.listeners.ResponseListener;
import com.connectsdk.service.command.ServiceCommandError;
import com.connectsdk.service.sessions.LaunchSession;

public class MainActivity extends AppCompatActivity {

    private String tvName = "Choose a TV";
    private ConnectableDevice device;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Lấy thiết bị đã kết nối từ ConnectTVActivity
        device = ConnectTVActivity.connectedDevice;

        // FIX LỖI: Kiểm tra ngay từ đầu, nếu chưa có kết nối thì đá về màn hình quét
        if (device == null) {
            Toast.makeText(this, "Chưa có kết nối TV. Vui lòng quét lại!", Toast.LENGTH_SHORT).show();
            finish(); // Đóng màn hình Remote, tự động quay lại màn hình quét
            return; // Dừng thực thi các dòng code bên dưới để tránh crash
        }

        TextView txtChooseTv = findViewById(R.id.txtChooseTv);

        String receivedTvName = getIntent().getStringExtra("tv_name");
        if (receivedTvName != null) {
            tvName = receivedTvName;
            txtChooseTv.setText(tvName);
        }

        findViewById(R.id.btnVolUp).setOnClickListener(v -> volumeUp());
        findViewById(R.id.btnVolDown).setOnClickListener(v -> volumeDown());
        findViewById(R.id.btnMute).setOnClickListener(v -> toggleMute());

        findViewById(R.id.btnPower).setOnClickListener(v -> powerOff());
        findViewById(R.id.btnSettings).setOnClickListener(v -> showNotReady("SETTINGS"));
        findViewById(R.id.btnYoutube).setOnClickListener(v -> launchYouTube());
        findViewById(R.id.btnNetflix).setOnClickListener(v -> launchNetflix());
        findViewById(R.id.btnBrowser).setOnClickListener(v -> launchBrowser());
        findViewById(R.id.btnFptPlay).setOnClickListener(v -> showNotReady("OPEN FPT PLAY"));
        findViewById(R.id.btnKeyboard).setOnClickListener(v -> showNotReady("KEYBOARD"));
        findViewById(R.id.btnHome).setOnClickListener(v -> sendKeyHome());
        findViewById(R.id.btnNumber).setOnClickListener(v -> showNotReady("NUMBER PAD"));
        findViewById(R.id.btnVoice).setOnClickListener(v -> showNotReady("VOICE"));
        findViewById(R.id.btnBack).setOnClickListener(v -> sendKeyBack());
        findViewById(R.id.btnChUp).setOnClickListener(v -> channelUp());
        findViewById(R.id.btnChDown).setOnClickListener(v -> channelDown());
    }

    private boolean checkDevice() {
        if (device == null) {
            Toast.makeText(this, "TV is not connected", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void volumeUp() {
        if (!checkDevice()) return;

        VolumeControl volumeControl = device.getCapability(VolumeControl.class);
        if (volumeControl == null) {
            Toast.makeText(this, "Volume control not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        volumeControl.volumeUp(new ResponseListener<Object>() {
            @Override
            public void onSuccess(Object response) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Volume Up", Toast.LENGTH_SHORT).show());
            }
            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void volumeDown() {
        if (!checkDevice()) return;

        VolumeControl volumeControl = device.getCapability(VolumeControl.class);
        if (volumeControl == null) {
            Toast.makeText(this, "Volume control not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        volumeControl.volumeDown(new ResponseListener<Object>() {
            @Override
            public void onSuccess(Object response) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Volume Down", Toast.LENGTH_SHORT).show());
            }
            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void toggleMute() {
        if (!checkDevice()) return;

        VolumeControl volumeControl = device.getCapability(VolumeControl.class);
        if (volumeControl == null) {
            Toast.makeText(this, "Mute not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        volumeControl.setMute(true, new ResponseListener<Object>() {
            @Override
            public void onSuccess(Object response) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Muted", Toast.LENGTH_SHORT).show());
            }
            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void powerOff() {
        if (!checkDevice()) return;
        PowerControl powerControl = device.getCapability(PowerControl.class);
        if (powerControl != null) {
            powerControl.powerOff(new ResponseListener<Object>() {
                @Override public void onSuccess(Object response) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Power Off", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Power control not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchYouTube() {
        if (!checkDevice()) return;
        Launcher launcher = device.getCapability(Launcher.class);
        if (launcher != null) {
            launcher.launchYouTube("", new Launcher.AppLaunchListener() {
                @Override public void onSuccess(LaunchSession object) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Opened YouTube", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Launcher not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchNetflix() {
        if (!checkDevice()) return;
        Launcher launcher = device.getCapability(Launcher.class);
        if (launcher != null) {
            launcher.launchNetflix("", new Launcher.AppLaunchListener() {
                @Override public void onSuccess(LaunchSession object) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Opened Netflix", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Launcher not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchBrowser() {
        if (!checkDevice()) return;
        Launcher launcher = device.getCapability(Launcher.class);
        if (launcher != null) {
            launcher.launchBrowser("https://google.com/", new Launcher.AppLaunchListener() {
                @Override public void onSuccess(LaunchSession object) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Opened Browser", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Launcher not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendKeyHome() {
        if (!checkDevice()) return;
        KeyControl keyControl = device.getCapability(KeyControl.class);
        if (keyControl != null) {
            keyControl.home(new ResponseListener<Object>() {
                @Override public void onSuccess(Object response) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Home", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Key control not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendKeyBack() {
        if (!checkDevice()) return;
        KeyControl keyControl = device.getCapability(KeyControl.class);
        if (keyControl != null) {
            keyControl.back(new ResponseListener<Object>() {
                @Override public void onSuccess(Object response) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Back", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "Key control not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void channelUp() {
        if (!checkDevice()) return;
        TVControl tvControl = device.getCapability(TVControl.class);
        if (tvControl != null) {
            tvControl.channelUp(new ResponseListener<Object>() {
                @Override public void onSuccess(Object response) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Channel Up", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "TV control not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void channelDown() {
        if (!checkDevice()) return;
        TVControl tvControl = device.getCapability(TVControl.class);
        if (tvControl != null) {
            tvControl.channelDown(new ResponseListener<Object>() {
                @Override public void onSuccess(Object response) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Channel Down", Toast.LENGTH_SHORT).show()); }
                @Override public void onError(ServiceCommandError error) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()); }
            });
        } else {
            Toast.makeText(this, "TV control not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNotReady(String command) {
        Toast.makeText(this, command + " chưa làm thật", Toast.LENGTH_SHORT).show();
    }
}