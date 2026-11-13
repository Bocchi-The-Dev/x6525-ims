package com.spreadtrum.ims.n3am.vowifi;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import com.spreadtrum.ims.n3am.util.Utils;
import java.io.IOException;
import java.util.List;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public class CountryCodeHelper {
    private static final int MSG_GET_COUNTRY_FINISH = 1;
    private static final int MSG_GET_COUNTRY_TIMEOUT = 2;
    private static final String TAG = Utils.getTag(CountryCodeHelper.class.getSimpleName());
    private static CountryCodeHelper sInstance = null;
    private Context mContext;
    private MyHandler mHandler;
    private LocationManager mLocationMgr;
    private Looper mMyLooper;

    public interface CountryCodeListener {
        void onLoadComplete(String str);

        void onLoadFailed();
    }

    private class MyHandler extends Handler {
        public MyHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            LocationResult res = (LocationResult) msg.obj;
            if (res == null) {
            }
            Log.d(CountryCodeHelper.TAG, "Handle the message: " + msg.what);
            switch (msg.what) {
                case 1:
                case 2:
                    if (res._locationListener != null) {
                        CountryCodeHelper.this.mLocationMgr.removeUpdates(res._locationListener);
                    }
                    if (res._listener != null) {
                        if (res._success) {
                            res._listener.onLoadComplete(res._country);
                        } else {
                            res._listener.onLoadFailed();
                        }
                    }
                    break;
            }
        }
    }

    public static CountryCodeHelper getInstance(Context pkgContext) {
        if (sInstance == null) {
            sInstance = new CountryCodeHelper(pkgContext);
        }
        return sInstance;
    }

    private CountryCodeHelper(Context context) {
        this.mContext = context;
        this.mLocationMgr = (LocationManager) context.getSystemService("location");
        HandlerThread thread = new HandlerThread("LocationHelper");
        thread.start();
        this.mMyLooper = thread.getLooper();
        this.mHandler = new MyHandler(this.mMyLooper);
    }

    public boolean getCountry(final CountryCodeListener listener, int timeoutMillis) {
        Log.i(TAG, "Try to get the country from the location.");
        if (listener == null || this.mLocationMgr == null) {
            Log.w(TAG, "As listener is null or location manager is null, do nothing.");
            return false;
        }
        if (!Geocoder.isPresent()) {
            Log.w(TAG, "Geocoder isn't present, can not get the country info.");
            return false;
        }
        String bestProvider = getBestProvider();
        if (TextUtils.isEmpty(bestProvider)) {
            Log.w(TAG, "Failed to get the enabled best provider, can not get the country.");
            return false;
        }
        LocationListener llistener = new LocationListener() { // from class: com.spreadtrum.ims.n3am.vowifi.CountryCodeHelper.1
            @Override // android.location.LocationListener
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }

            @Override // android.location.LocationListener
            public void onProviderEnabled(String provider) {
            }

            @Override // android.location.LocationListener
            public void onProviderDisabled(String provider) {
            }

            @Override // android.location.LocationListener
            public void onLocationChanged(Location location) {
                if (location == null) {
                    Log.e(CountryCodeHelper.TAG, "Get country, and the location changed, but location is null.");
                    return;
                }
                CountryCodeHelper.this.mHandler.removeMessages(2);
                try {
                    Geocoder geoCoder = new Geocoder(CountryCodeHelper.this.mContext);
                    List<Address> addressList = geoCoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (addressList != null && !addressList.isEmpty()) {
                        String country = addressList.get(0).getCountryCode();
                        if (!TextUtils.isEmpty(country)) {
                            Log.d(CountryCodeHelper.TAG, "Success to get the country: " + country);
                            Message successMsg = CountryCodeHelper.this.mHandler.obtainMessage(1, new LocationResult(true, country, this, listener));
                            CountryCodeHelper.this.mHandler.sendMessage(successMsg);
                            return;
                        }
                        Log.w(CountryCodeHelper.TAG, "Failed to get the country as it is empty.");
                    } else {
                        Log.w(CountryCodeHelper.TAG, "Can not get the address from the location.");
                    }
                } catch (IOException ex) {
                    Log.e(CountryCodeHelper.TAG, "Failed to get country from the location as catch the ex: " + ex.toString());
                }
                Message failedMsg = CountryCodeHelper.this.mHandler.obtainMessage(1, new LocationResult(this, listener));
                CountryCodeHelper.this.mHandler.sendMessage(failedMsg);
            }
        };
        this.mLocationMgr.requestLocationUpdates(bestProvider, 1L, 1.0f, llistener, this.mMyLooper);
        Log.d(TAG, "As get the country, request the location update for provider: " + bestProvider);
        Message timeoutMsg = this.mHandler.obtainMessage(2, new LocationResult(llistener, listener));
        this.mHandler.sendMessageDelayed(timeoutMsg, timeoutMillis);
        return true;
    }

    private String getBestProvider() {
        if (this.mLocationMgr == null) {
            return null;
        }
        List<String> providers = this.mLocationMgr.getAllProviders();
        if (providers == null || providers.size() < 1) {
            Log.w(TAG, "Can not find any enabled location provider, return null.");
            return null;
        }
        if (providers.contains("network") && this.mLocationMgr.isProviderEnabled("network")) {
            return "network";
        }
        if (providers.contains("gps") && this.mLocationMgr.isProviderEnabled("gps")) {
            return "gps";
        }
        if (providers.contains("passive") && this.mLocationMgr.isProviderEnabled("passive")) {
            return "passive";
        }
        return null;
    }

    private static class LocationResult {
        public String _country;
        public CountryCodeListener _listener;
        public LocationListener _locationListener;
        public boolean _success;

        public LocationResult(LocationListener locationListener, CountryCodeListener listener) {
            this._success = false;
            this._country = null;
            this._locationListener = null;
            this._listener = null;
            this._locationListener = locationListener;
            this._listener = listener;
        }

        public LocationResult(boolean success, String country, LocationListener locationListener, CountryCodeListener listener) {
            this._success = false;
            this._country = null;
            this._locationListener = null;
            this._listener = null;
            this._success = success;
            this._country = country;
            this._locationListener = locationListener;
            this._listener = listener;
        }
    }
}
