package com.spreadtrum.ims.n3am.vowifi;

import android.app.Service;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import com.spreadtrum.ims.n3am.util.NativeHelper;
import com.spreadtrum.ims.n3am.util.Utils;
import com.spreadtrum.ims.srmi.SrmiServiceProxy;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class RequestResolver extends Service {
    private static final long MAX_AGE_NANOS = 3600000000000L;
    private static final int MSG_GET_COUNTRY = 0;
    private static final int MSG_GET_WIFI_RSSI = 1;
    private static final int MSG_OBSERVE_WIFI_START = 2;
    private static final int MSG_OBSERVE_WIFI_STOP = 3;
    private static final String TAG = Utils.getTag(RequestResolver.class.getSimpleName());
    private MyHandler mHandler = null;
    private SrmiServiceProxy.SrmiChannel mCmMsgChannel = null;
    private CmMsgReceiver mCmMsgReceiver = null;
    private SrmiServiceProxy.SrmiChannel mImsMsgChannel = null;
    private ImsMsgReceiver mImsMsgReceiver = null;

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Log.i(RequestResolver.TAG, "Handle the message: " + msg.what);
            switch (msg.what) {
                case 0:
                    if (msg.obj != null && (msg.obj instanceof Response)) {
                        RequestResolver.this.getCountryCode((Response) msg.obj, false);
                        break;
                    }
                    break;
                case 1:
                    if (msg.obj != null && (msg.obj instanceof Response)) {
                        RequestResolver.this.getWifiRssi((Response) msg.obj);
                        break;
                    }
                    break;
                case 2:
                    NativeHelper.get().native_observe_wifi_start();
                    break;
                case 3:
                    NativeHelper.get().native_observe_wifi_stop();
                    break;
            }
        }
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        HandlerThread thread = new HandlerThread("RequestResolver");
        thread.start();
        Looper looper = thread.getLooper();
        this.mHandler = new MyHandler(looper);
        this.mCmMsgChannel = SrmiServiceProxy.getSrmiChannel(this, Constants.SRMI_NAME_CM, 0);
        this.mCmMsgReceiver = new CmMsgReceiver();
        this.mCmMsgChannel.registerRequestMsgReceiver(this.mCmMsgReceiver);
        this.mImsMsgChannel = SrmiServiceProxy.getSrmiChannel(this, Constants.SRMI_NAME_IMS, 0);
        this.mImsMsgReceiver = new ImsMsgReceiver();
        this.mImsMsgChannel.registerRequestMsgReceiver(this.mImsMsgReceiver);
        Log.d(TAG, "Start request resolver.");
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (this.mCmMsgChannel != null && this.mCmMsgReceiver != null) {
            this.mCmMsgChannel.unregisterRequestMsgReceiver(this.mCmMsgReceiver);
        }
        if (this.mImsMsgChannel != null && this.mImsMsgReceiver != null) {
            this.mImsMsgChannel.unregisterRequestMsgReceiver(this.mImsMsgReceiver);
        }
        super.onDestroy();
    }

    void getCountryCode(final Response response, boolean forceFromGPS) {
        String countryIso = getlocalCountryCode();
        if (TextUtils.isEmpty(countryIso) || forceFromGPS) {
            CountryCodeHelper helper = CountryCodeHelper.getInstance(getApplicationContext());
            boolean result = helper.getCountry(new CountryCodeHelper.CountryCodeListener() { // from class: com.spreadtrum.ims.n3am.vowifi.RequestResolver.1
                @Override // com.spreadtrum.ims.n3am.vowifi.CountryCodeHelper.CountryCodeListener
                public void onLoadFailed() {
                    Log.d(RequestResolver.TAG, "getCountryCode, onLoadFailed.");
                    RequestResolver.this.notifyCountryCode(response, "");
                }

                @Override // com.spreadtrum.ims.n3am.vowifi.CountryCodeHelper.CountryCodeListener
                public void onLoadComplete(String isoCountryCode) {
                    if (TextUtils.isEmpty(isoCountryCode)) {
                        RequestResolver.this.notifyCountryCode(response, "");
                    } else {
                        RequestResolver.this.notifyCountryCode(response, isoCountryCode);
                    }
                }
            }, 5000);
            Log.d(TAG, "helper.getCountry result: " + result);
            if (!result) {
                Log.d(TAG, "getCountry Result Failed.");
                notifyCountryCode(response, "");
                return;
            }
            return;
        }
        notifyCountryCode(response, countryIso);
    }

    private String getlocalCountryCode() {
        TelephonyManager tm = (TelephonyManager) getSystemService("phone");
        String countryIso = tm != null ? tm.getNetworkCountryIso() : "";
        Log.d(TAG, "Got country code(" + countryIso + ") from cellular network.");
        if (!TextUtils.isEmpty(countryIso)) {
            return countryIso;
        }
        WifiManager wifiMgr = (WifiManager) getSystemService("wifi");
        String countryIso2 = wifiMgr != null ? wifiMgr.getCountryCode() : "";
        Log.d(TAG, "Got country code(" + countryIso2 + ") from wifi manager.");
        if (countryIso2 != null) {
            countryIso2 = countryIso2.equals("00") ? "" : countryIso2;
        }
        if (!TextUtils.isEmpty(countryIso2)) {
            return countryIso2;
        }
        LocationManager locationManager = (LocationManager) getSystemService("location");
        Location location = null;
        List<String> providers = locationManager != null ? locationManager.getAllProviders() : Collections.emptyList();
        for (int i = 0; i < providers.size(); i++) {
            String provider = providers.get(i);
            if (provider != null) {
                location = locationManager != null ? locationManager.getLastKnownLocation(provider) : null;
                if (location != null) {
                    break;
                }
            }
        }
        if (location != null) {
            Log.i(TAG, "getCountryCode got last known location.");
            countryIso2 = getCountryCodeFromLocation(location);
        }
        if (TextUtils.isEmpty(countryIso2)) {
            String countryIso3 = tm != null ? tm.getSimCountryIso() : "";
            Log.d(TAG, "Got country code(" + countryIso3 + ") from icc.");
            return countryIso3;
        }
        return countryIso2;
    }

    private String getCountryCodeFromLocation(Location location) {
        if (location == null) {
            return "";
        }
        String countryIso = "";
        long now = SystemClock.elapsedRealtimeNanos();
        if (now - location.getElapsedRealtimeNanos() > MAX_AGE_NANOS) {
            return "";
        }
        Log.i(TAG, "getCountryCode The last known location is not out of date.");
        try {
            Geocoder geoCoder = new Geocoder(getApplicationContext());
            List<Address> addressList = geoCoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addressList == null || addressList.isEmpty()) {
                return "";
            }
            countryIso = addressList.get(0).getCountryCode();
            Log.d(TAG, "Got country code from last location.");
            return countryIso;
        } catch (IOException ex) {
            Log.e(TAG, "Failed to get country from the location as catch the ex: " + ex.toString());
            return countryIso;
        }
    }

    void getWifiRssi(Response response) {
        if (response == null) {
            Log.e(TAG, "Needn't get the wifi rssi as response is null.");
            return;
        }
        WifiManager wifiMgr = (WifiManager) getSystemService("wifi");
        int wifiState = wifiMgr.getWifiState();
        int iAbs = Utilities.CmAttrWifiRssi.INVALID;
        if (wifiState != 3) {
            response.addRspAttr(new Utilities.CmAttrWifiRssi(Integer.valueOf(Utilities.CmAttrWifiRssi.INVALID)));
            response.send();
            return;
        }
        WifiInfo info = wifiMgr.getConnectionInfo();
        if (info != null) {
            iAbs = Math.abs(info.getRssi());
        }
        int rssi = iAbs;
        response.addRspAttr(new Utilities.CmAttrWifiRssi(Integer.valueOf(rssi)));
        response.send();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyCountryCode(Response response, String countryCodeIso) {
        Log.i(TAG, "Response the country code: " + countryCodeIso);
        if (response == null) {
            Log.w(TAG, "Failed to notify the country code as the response is null.");
            return;
        }
        SrmiServiceProxy.SrmiMsgAttr<String> attr = null;
        switch (response.mRequestMsgId) {
            case 4:
                attr = new Utilities.ImsAttrCountryCode(countryCodeIso);
                break;
            case Constants.CmMsgId.NOTIFY_COUNTRY_REQ /* 129 */:
                attr = new Utilities.CmAttrCountryCode(TextUtils.isEmpty(countryCodeIso) ? "**" : countryCodeIso);
                break;
        }
        response.addRspAttr(attr);
        response.send();
    }

    private class CmMsgReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        public CmMsgReceiver() {
            super(Constants.CmMsgId.NOTIFY_COUNTRY_REQ, Constants.CmMsgId.NOTIFY_OBSERVE_WIFI_REQ, 224);
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            Log.i(RequestResolver.TAG, "CmMsgReceiver recieve the message: " + msgId);
            switch (msgId) {
                case Constants.CmMsgId.NOTIFY_COUNTRY_REQ /* 129 */:
                    Response rsp = RequestResolver.this.new Response(msgId, new Utilities.CmMsgCountryRsp(), RequestResolver.this.mCmMsgChannel);
                    RequestResolver.this.mHandler.sendMessage(RequestResolver.this.mHandler.obtainMessage(0, rsp));
                    break;
                case Constants.CmMsgId.NOTIFY_OBSERVE_WIFI_REQ /* 130 */:
                    try {
                        int state = RequestResolver.this.mCmMsgChannel.getInt8Extra(msgId, 17);
                        if (state == 1) {
                            RequestResolver.this.mHandler.sendMessage(RequestResolver.this.mHandler.obtainMessage(2));
                            Log.d(RequestResolver.TAG, "Start observe wifi state.");
                        } else {
                            RequestResolver.this.mHandler.sendMessage(RequestResolver.this.mHandler.obtainMessage(3));
                            Log.d(RequestResolver.TAG, "Stop observe wifi state.");
                        }
                    } catch (RemoteException ex) {
                        Log.e(RequestResolver.TAG, "Failed to handle the notify 'observe wifi req' as ex: " + ex.toString());
                        return;
                    }
                    break;
                case 224:
                    Response rsp2 = RequestResolver.this.new Response(msgId, new Utilities.CmMsgWifiRssiRsp(), RequestResolver.this.mCmMsgChannel);
                    RequestResolver.this.mHandler.sendMessage(RequestResolver.this.mHandler.obtainMessage(1, rsp2));
                    break;
            }
        }
    }

    private class ImsMsgReceiver extends SrmiServiceProxy.SrmiChannel.RequestMsgReceiver {
        public ImsMsgReceiver() {
            super(4);
        }

        @Override // com.spreadtrum.ims.srmi.SrmiServiceProxy.SrmiChannel.RequestMsgReceiver
        public void onReceive(int msgId) {
            Log.i(RequestResolver.TAG, "ImsMsgReceiver receive the message: " + msgId);
            switch (msgId) {
                case 4:
                    Response rsp = RequestResolver.this.new Response(msgId, new Utilities.ImsMsgCountryRsp(), RequestResolver.this.mImsMsgChannel);
                    RequestResolver.this.mHandler.sendMessage(RequestResolver.this.mHandler.obtainMessage(0, rsp));
                    break;
            }
        }
    }

    private class Response {
        public SrmiServiceProxy.SrmiChannel mMsgChannel;
        public int mRequestMsgId;
        public SrmiServiceProxy.SrmiMsg mResponseMsg;

        public Response(int requestMsgId, SrmiServiceProxy.SrmiMsg responseMsg, SrmiServiceProxy.SrmiChannel channel) {
            this.mRequestMsgId = -1;
            this.mResponseMsg = null;
            this.mMsgChannel = null;
            this.mRequestMsgId = requestMsgId;
            this.mResponseMsg = responseMsg;
            this.mMsgChannel = channel;
        }

        public void addRspAttr(SrmiServiceProxy.SrmiMsgAttr attr) {
            if (attr != null) {
                this.mResponseMsg.addAttr(attr);
            }
        }

        public void send() {
            this.mMsgChannel.sendMsg(this.mResponseMsg);
        }
    }
}
