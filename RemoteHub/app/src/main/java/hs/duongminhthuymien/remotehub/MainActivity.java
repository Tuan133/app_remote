package hs.duongminhthuymien.remotehub;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.connectsdk.device.ConnectableDevice;
import com.connectsdk.service.capability.VolumeControl;
import com.connectsdk.service.capability.listeners.ResponseListener;
import com.connectsdk.service.command.ServiceCommandError;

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

        findViewById(R.id.btnPower).setOnClickListener(v -> showNotReady("POWER"));
        findViewById(R.id.btnSettings).setOnClickListener(v -> showNotReady("SETTINGS"));
        findViewById(R.id.btnYoutube).setOnClickListener(v -> showNotReady("OPEN YOUTUBE"));
        findViewById(R.id.btnNetflix).setOnClickListener(v -> showNotReady("OPEN NETFLIX"));
        findViewById(R.id.btnBrowser).setOnClickListener(v -> showNotReady("OPEN BROWSER"));
        findViewById(R.id.btnFptPlay).setOnClickListener(v -> showNotReady("OPEN FPT PLAY"));
        findViewById(R.id.btnKeyboard).setOnClickListener(v -> showNotReady("KEYBOARD"));
        findViewById(R.id.btnHome).setOnClickListener(v -> showNotReady("HOME"));
        findViewById(R.id.btnNumber).setOnClickListener(v -> showNotReady("NUMBER PAD"));
        findViewById(R.id.btnVoice).setOnClickListener(v -> showNotReady("VOICE"));
        findViewById(R.id.btnBack).setOnClickListener(v -> showNotReady("BACK"));
        findViewById(R.id.btnChUp).setOnClickListener(v -> showNotReady("CHANNEL UP"));
        findViewById(R.id.btnChDown).setOnClickListener(v -> showNotReady("CHANNEL DOWN"));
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
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Volume Up", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
                );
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
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Volume Down", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
                );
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
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Muted", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onError(ServiceCommandError error) {
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void showNotReady(String command) {
        Toast.makeText(this, command + " chưa làm thật", Toast.LENGTH_SHORT).show();
    }
}