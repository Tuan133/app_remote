package hs.duongminhthuymien.remotehub;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import hs.duongminhthuymien.remotehub.R;
import hs.duongminhthuymien.remotehub.RemoteCommand;
import hs.duongminhthuymien.remotehub.RemoteSession;
import hs.duongminhthuymien.remotehub.ui.apps.AppsFragment;
import hs.duongminhthuymien.remotehub.ui.media.MediaFragment;

public class RemoteFragment extends Fragment {

    private RemoteSession remoteSession;
    private float downX, downY;
    private static final float SWIPE_THRESHOLD = 80f;
    ImageButton btnAddApp;


    public RemoteFragment() {
        super(R.layout.fragment_remote);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_remote, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        remoteSession = RemoteSession.getInstance(requireContext().getApplicationContext());

        view.findViewById(R.id.btnNetflix).setOnClickListener(v -> remoteSession.launchApp("netflix"));
        view.findViewById(R.id.btnYoutube).setOnClickListener(v -> remoteSession.launchApp("youtube"));
        view.findViewById(R.id.btnFptPlay).setOnClickListener(v -> remoteSession.launchApp("fptplay"));
        view.findViewById(R.id.btnBrowser).setOnClickListener(v -> remoteSession.launchApp("browser"));
        view.findViewById(R.id.btnAddApp).setOnClickListener(v -> openFragment(new AppsFragment()));

        view.findViewById(R.id.btnVolUp).setOnClickListener(v -> send(RemoteCommand.VOLUME_UP));
        view.findViewById(R.id.btnVolDown).setOnClickListener(v -> send(RemoteCommand.VOLUME_DOWN));
        view.findViewById(R.id.btnDpadUp).setOnClickListener(v -> send(RemoteCommand.DPAD_UP));
        view.findViewById(R.id.btnDpadDown).setOnClickListener(v -> send(RemoteCommand.DPAD_DOWN));
        view.findViewById(R.id.btnDpadLeft).setOnClickListener(v -> send(RemoteCommand.DPAD_LEFT));
        view.findViewById(R.id.btnDpadRight).setOnClickListener(v -> send(RemoteCommand.DPAD_RIGHT));
        view.findViewById(R.id.btnOk).setOnClickListener(v -> send(RemoteCommand.OK));
        view.findViewById(R.id.btnHome).setOnClickListener(v -> send(RemoteCommand.HOME));
        view.findViewById(R.id.btnBack).setOnClickListener(v -> send(RemoteCommand.BACK));
        view.findViewById(R.id.btnInfo).setOnClickListener(v -> send(RemoteCommand.INFO));
        view.findViewById(R.id.btnChUp).setOnClickListener(v -> send(RemoteCommand.CHANNEL_UP));
        view.findViewById(R.id.btnChDown).setOnClickListener(v -> send(RemoteCommand.CHANNEL_DOWN));

        view.findViewById(R.id.btnMediaPrev).setOnClickListener(v -> send(RemoteCommand.MEDIA_PREVIOUS));
        view.findViewById(R.id.btnMediaRewind).setOnClickListener(v -> send(RemoteCommand.MEDIA_REWIND));
        view.findViewById(R.id.btnMediaPlay).setOnClickListener(v -> send(RemoteCommand.MEDIA_PLAY_PAUSE));
        view.findViewById(R.id.btnMediaFastForward).setOnClickListener(v -> send(RemoteCommand.MEDIA_FAST_FORWARD));
        view.findViewById(R.id.btnMediaNext).setOnClickListener(v -> send(RemoteCommand.MEDIA_NEXT));


        view.findViewById(R.id.btnMute).setOnClickListener(v -> send(RemoteCommand.MUTE));
        view.findViewById(R.id.btnInputSource).setOnClickListener(v -> showInputDialog("Input Source", "hdmi1 / hdmi2 / av / tv"));
        view.findViewById(R.id.btnKeyboard).setOnClickListener(v -> showTextInputDialog());
        view.findViewById(R.id.btnAddApp).setOnClickListener(v ->
                android.widget.Toast.makeText(
                        getContext(),
                        "Chức năng đang dần hoàn thiện, quay lại sau nhé",
                        android.widget.Toast.LENGTH_SHORT
                ).show()
        );
        View touchArea = view.findViewById(R.id.touchArea);
        touchArea.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();

                    v.getParent().requestDisallowInterceptTouchEvent(true);

                    return true;

                case MotionEvent.ACTION_UP:
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;

                    if (Math.abs(dx) < 20 && Math.abs(dy) < 20) {
                        send(RemoteCommand.OK);
                        return true;
                    }

                    if (Math.abs(dx) > Math.abs(dy)) {
                        if (Math.abs(dx) > 50) {
                            send(dx > 0 ? RemoteCommand.DPAD_RIGHT : RemoteCommand.DPAD_LEFT);
                        }
                    } else {
                        if (Math.abs(dy) > 50) {
                            send(dy > 0 ? RemoteCommand.DPAD_DOWN : RemoteCommand.DPAD_UP);
                        }
                    }
                    return true;
            }
            return false;
        });
    }

    private void send(RemoteCommand command) {
        remoteSession.sendCommand(command);
    }

    private void showTextInputDialog() {
        EditText editText = new EditText(requireContext());
        editText.setHint("Nhập text gửi lên TV");
        editText.setInputType(InputType.TYPE_CLASS_TEXT);

        new AlertDialog.Builder(requireContext())
                .setTitle("Keyboard")
                .setView(editText)
                .setPositiveButton("Send", (dialog, which) ->
                        remoteSession.sendText(editText.getText().toString().trim()))
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void openFragment(Fragment fragment) {
        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void showInputDialog(String title, String hint) {
        EditText editText = new EditText(requireContext());
        editText.setHint(hint);

        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(editText)
                .setPositiveButton("OK", (dialog, which) ->
                        remoteSession.switchInput(editText.getText().toString().trim()))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
