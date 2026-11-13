package com.android.imsstack.core.agents;

import android.location.LastLocationRequest;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationRequest;
import android.os.CancellationSignal;
import android.util.ArraySet;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.SystemServiceProxy;
import com.android.imsstack.util.ImsLog;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public final class LocationApi {
    private static LocationApi sLocationApi;
    private final Object mLock = new Object();
    private int mFlag = 0;
    private ListenerPool mListenerPool = null;

    public interface Listener extends LocationListener {
        void onServiceDisconnected();
    }

    LocationApi() {
    }

    public static LocationApi getInstance() {
        if (sLocationApi == null) {
            sLocationApi = new LocationApi();
        }
        return sLocationApi;
    }

    public void addFlag(int i) {
        synchronized (this.mLock) {
            this.mFlag = i | this.mFlag;
        }
    }

    public void clearFlag(int i) {
        synchronized (this.mLock) {
            this.mFlag = i & this.mFlag;
        }
    }

    public void start() {
        if (isLocationApiReady()) {
            return;
        }
        logi(this, "start - 0x" + Integer.toHexString(this.mFlag));
        addFlag(Integer.MIN_VALUE);
        if (isLocationSchemeSelectedByCurrentUser()) {
            this.mListenerPool = new ListenerPool();
        }
    }

    public void stop() {
        if (isLocationApiReady()) {
            clearFlag(Integer.MIN_VALUE);
            logi(this, "stop - 0x" + Integer.toHexString(this.mFlag));
            ListenerPool listenerPool = this.mListenerPool;
            if (listenerPool != null) {
                listenerPool.notifyServiceDisconnectedForLocationManagerApi();
            }
        }
    }

    public boolean isProviderEnabled(String str) {
        return LocationManagerApi.isProviderEnabled(str);
    }

    public String getPreferredProvider(boolean z) {
        if (isProviderEnabled("fused")) {
            return "fused";
        }
        if (isProviderEnabled("network")) {
            return "network";
        }
        if (isProviderEnabled("gps")) {
            return "gps";
        }
        if (z) {
            return "fused";
        }
        return null;
    }

    public void getCurrentLocation(String str, LocationRequest locationRequest, CancellationSignal cancellationSignal, Executor executor, final Consumer consumer) {
        SystemServiceProxy.LocationManagerProxy locationManagerProxy = getLocationManagerProxy();
        if (locationManagerProxy != null) {
            locationManagerProxy.getCurrentLocation(str, locationRequest, cancellationSignal, executor, consumer);
        } else {
            executor.execute(new Runnable() { // from class: com.android.imsstack.core.agents.LocationApi$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    consumer.accept(null);
                }
            });
        }
    }

    public Location getLastKnownLocation(String str) {
        return LocationManagerApi.getLastKnownLocation(str);
    }

    public boolean requestLocationUpdates(String str, LocationRequest locationRequest, Listener listener, Executor executor) {
        if (listener == null || !LocationManagerApi.requestLocationUpdates(str, locationRequest, listener, executor)) {
            return false;
        }
        ListenerPool listenerPool = this.mListenerPool;
        if (listenerPool == null) {
            return true;
        }
        listenerPool.add(listener);
        return true;
    }

    public void removeUpdates(Listener listener) {
        if (listener == null) {
            return;
        }
        ListenerPool listenerPool = this.mListenerPool;
        if (listenerPool != null) {
            listenerPool.remove(listener);
        }
        LocationManagerApi.removeUpdates(listener);
    }

    public static boolean isLocationFromGps(Location location) {
        return location != null && location.getProvider().equals("gps");
    }

    public static boolean isLocationFromNetwork(Location location) {
        return location != null && location.getProvider().equals("network");
    }

    public static boolean isLocationFromFlp(Location location) {
        return location != null && location.getProvider().equals("fused");
    }

    public static String getProvider(Location location) {
        return location != null ? location.getProvider() : "unknown";
    }

    private boolean isLocationApiReady() {
        boolean z;
        synchronized (this.mLock) {
            z = (this.mFlag & Integer.MIN_VALUE) != 0;
        }
        return z;
    }

    private boolean isLocationSchemeSelectedByCurrentUser() {
        boolean z;
        synchronized (this.mLock) {
            z = true;
            if ((this.mFlag & 1) == 0) {
                z = false;
            }
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SystemServiceProxy.LocationManagerProxy getLocationManagerProxy() {
        return (SystemServiceProxy.LocationManagerProxy) AppContext.getInstance().getSystemServiceProxy(SystemServiceProxy.LocationManagerProxy.class);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(Object obj, String str) {
        ImsLog.d(obj, "LocationApi: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loge(String str) {
        ImsLog.e((Object) null, "LocationApi: " + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logi(Object obj, String str) {
        ImsLog.i(obj, "LocationApi: " + str);
    }

    class ListenerPool {
        private final Set mListeners = new ArraySet();

        ListenerPool() {
        }

        public void add(Listener listener) {
            if (listener == null) {
                return;
            }
            synchronized (this.mListeners) {
                try {
                    if (!this.mListeners.contains(listener)) {
                        this.mListeners.add(listener);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }

        public void remove(Listener listener) {
            if (listener == null) {
                return;
            }
            synchronized (this.mListeners) {
                this.mListeners.remove(listener);
                LocationApi.log(this, "LP - listeners=" + this.mListeners.size());
            }
        }

        public void clear() {
            synchronized (this.mListeners) {
                this.mListeners.clear();
            }
        }

        public void notifyServiceDisconnectedForLocationManagerApi() {
            Listener[] array = toArray();
            if (array == null) {
                return;
            }
            clear();
            LocationApi.log(this, "LP - notifyServiceDisconnectedForLocationManagerApi");
            for (Listener listener : array) {
                LocationManagerApi.removeUpdates(listener);
            }
            for (Listener listener2 : array) {
                listener2.onServiceDisconnected();
            }
        }

        private Listener[] toArray() {
            synchronized (this.mListeners) {
                try {
                    if (this.mListeners.isEmpty()) {
                        return null;
                    }
                    Set set = this.mListeners;
                    return (Listener[]) set.toArray(new Listener[set.size()]);
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    abstract class LocationManagerApi {
        public static boolean isProviderEnabled(String str) {
            try {
                return LocationApi.getLocationManagerProxy().isProviderEnabled(str);
            } catch (Exception e) {
                LocationApi.loge(e.toString());
                return false;
            }
        }

        public static Location getLastKnownLocation(String str) {
            try {
                return LocationApi.getLocationManagerProxy().getLastKnownLocation(str, new LastLocationRequest.Builder().setLocationSettingsIgnored(true).build());
            } catch (Exception e) {
                LocationApi.loge(e.toString());
                return null;
            }
        }

        public static boolean requestLocationUpdates(String str, LocationRequest locationRequest, LocationListener locationListener, Executor executor) {
            if (locationListener == null) {
                return false;
            }
            SystemServiceProxy.LocationManagerProxy locationManagerProxy = LocationApi.getLocationManagerProxy();
            try {
                LocationApi.logi(null, "LM: requestLocationUpdates - " + locationRequest);
                locationManagerProxy.requestLocationUpdates(str, locationRequest, executor, locationListener);
                return true;
            } catch (IllegalArgumentException e) {
                LocationApi.loge("Provider does not exist; " + e.getMessage());
                return false;
            } catch (SecurityException e2) {
                LocationApi.loge("Location update request is failed; ignore - " + e2);
                return false;
            } catch (Exception e3) {
                LocationApi.loge(e3.toString());
                return false;
            }
        }

        public static void removeUpdates(LocationListener locationListener) {
            try {
                LocationApi.getLocationManagerProxy().removeUpdates(locationListener);
            } catch (Exception e) {
                LocationApi.loge(e.toString());
            }
        }
    }
}
