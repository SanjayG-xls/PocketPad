package io.pocketpad.app;

import android.bluetooth.*;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

/** Foreground Bluetooth HID peripheral. The other Android phone is the HID host. */
public final class AndroidGamepad {
    public interface Listener{void changed(String state,String name,String message);}
    private final Context context;
    private final Listener listener;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final BluetoothAdapter adapter;
    private volatile BluetoothHidDevice hid;
    private volatile BluetoothDevice host;
    private BluetoothDevice pending;
    private volatile boolean registered=false,requested=false,profilePending=false,closed=false,registering=false;
    private volatile long lastInput=0;
    private volatile byte[] lastReport=GamepadReport.neutral();
    private String state="idle",message="Choose this phone as Controller to begin.";
    private boolean foreground=false;
    private int restoreAttempts=0;
    private final Runnable watchdog=new Runnable(){public void run(){if(closed)return;if(connected()&&lastInput>0&&SystemClock.elapsedRealtime()-lastInput>600)neutral();main.postDelayed(this,100);}};

    public AndroidGamepad(Context context,Listener listener){this.context=context;this.listener=listener;BluetoothManager manager=(BluetoothManager)context.getSystemService(Context.BLUETOOTH_SERVICE);adapter=manager==null?null:manager.getAdapter();main.post(watchdog);}
    public boolean supported(){return Build.VERSION.SDK_INT>=28&&adapter!=null;}
    public boolean connected(){return registered&&host!=null;}
    public String deviceName(){try{return adapter==null?"this phone":adapter.getName();}catch(SecurityException e){return "this phone";}}
    private String hostName(){try{return host==null?"":host.getName();}catch(SecurityException e){return "Android device";}}
    public String status(){try{return new JSONObject().put("state",state).put("connected",connected()).put("registered",registered).put("name",hostName()).put("message",message).toString();}catch(Exception e){return "{}";}}
    private void publish(String next,String text){state=next;message=text;listener.changed(next,hostName(),text);}

    private final BluetoothHidDevice.Callback callback=new BluetoothHidDevice.Callback(){
        @Override public void onAppStatusChanged(BluetoothDevice device,boolean active){
            registering=false;
            registered=active;
            if(!requested){if(active)hid.unregisterApp();return;}
            if(active){publish("ready","Ready to pair. Open Bluetooth settings on the game phone and pair with "+deviceName()+".");if(pending!=null)connect(pending);}
            else{host=null;publish("unavailable","The Bluetooth gamepad was unregistered. Keep PocketPad visible and tap Enable controller again.");if(requested&&foreground&&restoreAttempts++<2)main.postDelayed(()->{if(requested&&foreground)register();},200);}
        }
        @Override public void onConnectionStateChanged(BluetoothDevice device,int next){
            if(next==BluetoothProfile.STATE_CONNECTED){if(!requested){hid.disconnect(device);return;}host=device;pending=null;neutral();publish("connected","Connected. Open a controller-compatible game on the other phone.");}
            else if(next==BluetoothProfile.STATE_CONNECTING)publish("connecting","Connecting to the game phone...");
            else if(next==BluetoothProfile.STATE_DISCONNECTED){if(device.equals(host))host=null;lastReport=GamepadReport.neutral();publish("ready","Disconnected. Select the paired game phone to reconnect.");}
        }
        @Override public void onGetReport(BluetoothDevice device,byte type,byte id,int bufferSize){if(hid!=null){if(type==BluetoothHidDevice.REPORT_TYPE_INPUT&&id==GamepadReport.REPORT_ID)hid.replyReport(device,type,id,lastReport);else hid.reportError(device,BluetoothHidDevice.ERROR_RSP_INVALID_RPT_ID);}}
        @Override public void onSetReport(BluetoothDevice device,byte type,byte id,byte[] data){if(hid!=null)hid.reportError(device,BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ);}
        @Override public void onVirtualCableUnplug(BluetoothDevice device){host=null;publish("ready","The game phone removed the controller. Pair again in Bluetooth settings.");}
    };
    private void register(){
        if(hid==null||!requested||registered||registering)return;
        try{
            registering=true;
            BluetoothHidDeviceAppSdpSettings settings=new BluetoothHidDeviceAppSdpSettings("PocketPad","Android game controller by Sanjay","Sanjay",BluetoothHidDevice.SUBCLASS2_GAMEPAD,GamepadReport.DESCRIPTOR);
            if(!hid.registerApp(settings,null,null,r->main.post(r),callback)){registering=false;publish("unavailable","This phone could not register a Bluetooth HID gamepad. Another HID app may be using the profile.");}
        }catch(SecurityException e){registering=false;publish("permission","Allow Nearby devices to use Bluetooth controller mode.");}
    }
    public void start(){
        if(!supported()){publish("unavailable","Controller mode requires Android 9 or newer and Bluetooth HID Device support from the phone manufacturer.");return;}
        closed=false;requested=true;restoreAttempts=0;
        try{
            if(!adapter.isEnabled()){publish("disabled","Turn on Bluetooth, then tap Enable controller.");return;}
            if(hid!=null){if(registered)publish(connected()?"connected":"ready",connected()?"Connected to the game phone.":"Ready to pair.");else register();return;}
            if(profilePending)return;profilePending=true;
            publish("starting","Starting Bluetooth gamepad...");
            if(!adapter.getProfileProxy(context,new BluetoothProfile.ServiceListener(){
                public void onServiceConnected(int profile,BluetoothProfile proxy){profilePending=false;if(closed){adapter.closeProfileProxy(profile,proxy);return;}hid=(BluetoothHidDevice)proxy;register();}
                public void onServiceDisconnected(int profile){profilePending=false;hid=null;host=null;registered=false;publish("unavailable","The phone stopped its Bluetooth HID service. Try enabling it again.");}
            },BluetoothProfile.HID_DEVICE)){profilePending=false;publish("unavailable","Bluetooth HID Device is unavailable on this phone. PC controller mode is still available.");}
            main.postDelayed(()->{if(profilePending){profilePending=false;publish("unavailable","No Bluetooth HID service answered. This phone may not support acting as a controller.");}},6000);
        }catch(SecurityException e){profilePending=false;publish("permission","Allow Nearby devices to connect the two phones.");}
    }
    public List<BluetoothDevice> paired(){try{return adapter==null?new ArrayList<>():new ArrayList<>(adapter.getBondedDevices());}catch(SecurityException e){return new ArrayList<>();}}
    public void connect(BluetoothDevice device){pending=device;if(!registered){start();return;}try{publish("connecting","Connecting to "+device.getName()+"...");if(!hid.connect(device))publish("ready","Connection was not accepted. Pair the two phones from the game phone's Bluetooth settings first.");}catch(SecurityException e){publish("permission","Bluetooth permission is required.");}}
    public synchronized void submit(String json){if(!foreground||!connected())return;try{JSONObject s=new JSONObject(json);JSONArray list=s.optJSONArray("buttons");String[] buttons=new String[list==null?0:Math.min(list.length(),32)];for(int i=0;i<buttons.length;i++)buttons[i]=list.optString(i);send(GamepadReport.encode(buttons,s.optDouble("lx"),s.optDouble("ly"),s.optDouble("rx"),s.optDouble("ry"),s.optDouble("lt"),s.optDouble("rt")));lastInput=SystemClock.elapsedRealtime();}catch(Exception e){neutral();}}
    private void send(byte[] data){lastReport=data;BluetoothHidDevice service=hid;BluetoothDevice device=host;if(service!=null&&device!=null)try{if(!service.sendReport(device,GamepadReport.REPORT_ID,data)){host=null;service.disconnect(device);main.post(()->publish("error","Bluetooth did not accept the input report. Reconnect the game phone."));}}catch(SecurityException e){host=null;main.post(()->publish("permission","Bluetooth permission was removed."));}}
    public synchronized void neutral(){lastInput=0;send(GamepadReport.neutral());}
    public synchronized void setForeground(boolean visible){foreground=visible;if(!visible)neutral();}
    public void stop(){requested=false;pending=null;neutral();if(hid!=null)try{if(host!=null)hid.disconnect(host);hid.unregisterApp();}catch(SecurityException ignored){}host=null;registered=false;}
    public void close(){closed=true;stop();main.removeCallbacks(watchdog);if(hid!=null){try{adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,hid);}catch(Exception ignored){}hid=null;}}
}
