package io.pocketpad.app;

import android.app.Activity;
import android.hardware.input.InputManager;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

/** The game/display phone can verify real OS gamepad events before opening a game. */
public final class GamepadTestActivity extends Activity implements InputManager.InputDeviceListener {
    private TextView devices,readout,buttons;
    private InputManager input;
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(32,24,32,24);page.setBackgroundColor(0xff111216);TextView title=label("Test your Android controller",24);page.addView(title);page.addView(label("Pair the other phone over Bluetooth, then move its sticks and press buttons. These are real Android gamepad events.",14));devices=label("",14);page.addView(devices);readout=label("Waiting for stick input...",17);page.addView(readout);buttons=label("Waiting for a button...",17);page.addView(buttons);Button back=new Button(this);back.setText("Back to Android setup");back.setOnClickListener(v->finish());page.addView(back);setContentView(page);input=(InputManager)getSystemService(INPUT_SERVICE);refresh();}
    @Override public void setContentView(View page){
        int pad=Math.round(20*getResources().getDisplayMetrics().density);ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff111216);scroll.setFillViewport(true);scroll.addView(page);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());page.setPadding(pad+bars.left,pad+bars.top,pad+bars.right,pad+bars.bottom);}else page.setPadding(pad+insets.getSystemWindowInsetLeft(),pad+insets.getSystemWindowInsetTop(),pad+insets.getSystemWindowInsetRight(),pad+insets.getSystemWindowInsetBottom());return insets;});
        super.setContentView(scroll);scroll.requestApplyInsets();
    }
    private TextView label(String text,int size){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(0xffc9cdec);t.setPadding(0,16,0,16);return t;}
    private void refresh(){StringBuilder found=new StringBuilder();for(int id:InputDevice.getDeviceIds()){InputDevice d=InputDevice.getDevice(id);if(d!=null&&(d.supportsSource(InputDevice.SOURCE_GAMEPAD)||d.supportsSource(InputDevice.SOURCE_JOYSTICK)))found.append(d.getName()).append('\n');}devices.setText(found.length()==0?"No gamepad detected yet. Open Bluetooth settings to pair the controller phone.":"Detected: "+found);}
    @Override public boolean onGenericMotionEvent(android.view.MotionEvent e){if(e.isFromSource(InputDevice.SOURCE_JOYSTICK)){readout.setText(String.format(java.util.Locale.US,"Left  %+.2f  %+.2f\nRight %+.2f  %+.2f\nTriggers %.2f  %.2f\nD-pad %+.0f  %+.0f",e.getAxisValue(0),e.getAxisValue(1),e.getAxisValue(11),e.getAxisValue(14),Math.max(e.getAxisValue(17),e.getAxisValue(23)),Math.max(e.getAxisValue(18),e.getAxisValue(22)),e.getAxisValue(15),e.getAxisValue(16)));return true;}return super.onGenericMotionEvent(e);}
    @Override public boolean dispatchKeyEvent(KeyEvent e){if(e.isFromSource(InputDevice.SOURCE_GAMEPAD)){buttons.setText(KeyEvent.keyCodeToString(e.getKeyCode())+(e.getAction()==0?"  pressed":"  released"));return true;}return super.dispatchKeyEvent(e);}
    @Override protected void onResume(){super.onResume();input.registerInputDeviceListener(this,null);refresh();}
    @Override protected void onPause(){input.unregisterInputDeviceListener(this);super.onPause();}
    public void onInputDeviceAdded(int id){refresh();}public void onInputDeviceRemoved(int id){refresh();}public void onInputDeviceChanged(int id){refresh();}
}
