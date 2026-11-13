package com.android.imsstack.imsservice.mmtel;

import android.location.Location;
import android.location.LocationRequest;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.LocationApi;
import com.android.imsstack.core.agents.LocationInterface;
import com.android.imsstack.core.agents.TimerInterface;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.ImsUtils;
import java.util.Objects;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsLocationHelper {
    private ICallContext mCallContext;
    private LocationHandler mHandler;
    private Listener mListener;
    private LocationApi mLocationApi = LocationApi.getInstance();
    private long mWaitingTimer = -1;
    private boolean mPositionInfoRequired = false;
    private long mValidityPeriod = 0;
    private boolean mLocationUpdateStarted = false;
    private LocationListenerProxy[] mLocationListeners = {new LocationListenerProxy("gps"), new LocationListenerProxy("network")};
    private final TimerInterface.Listener mTimerListener = new TimerInterface.Listener() { // from class: com.android.imsstack.imsservice.mmtel.ImsLocationHelper.1
        @Override // com.android.imsstack.core.agents.TimerInterface.Listener
        public void onTimerExpired(long j) {
            Message.obtain(ImsLocationHelper.this.mHandler, 101).sendToTarget();
        }
    };

    public interface Listener {
        void onLocationUpdateTimeout();

        void onLocationUpdated();
    }

    public ImsLocationHelper(ICallContext iCallContext, Listener listener, Looper looper) {
        this.mCallContext = iCallContext;
        this.mListener = listener;
        this.mHandler = new LocationHandler(looper);
    }

    public void dispose() {
        stopLocationUpdates();
        this.mHandler.removeCallbacksAndMessages(null);
        this.mListener = null;
        this.mLocationUpdateStarted = false;
    }

    public void setValidityOption(boolean z, long j) {
        this.mPositionInfoRequired = z;
        this.mValidityPeriod = j;
    }

    public Location getCurrentLocation() {
        int i = 0;
        while (true) {
            LocationListenerProxy[] locationListenerProxyArr = this.mLocationListeners;
            if (i < locationListenerProxyArr.length) {
                Location locationCurrent = locationListenerProxyArr[i].current();
                if (locationCurrent != null && checkValidity(locationCurrent)) {
                    return locationCurrent;
                }
                i++;
            } else {
                log("No location received yet.");
                return null;
            }
        }
    }

    public Location getLastKnownLocationInfo() {
        int i = 0;
        while (true) {
            LocationListenerProxy[] locationListenerProxyArr = this.mLocationListeners;
            if (i < locationListenerProxyArr.length) {
                Location lastKnownLocationInfo = locationListenerProxyArr[i].getLastKnownLocationInfo();
                if (lastKnownLocationInfo != null && checkValidity(lastKnownLocationInfo)) {
                    return lastKnownLocationInfo;
                }
                i++;
            } else {
                log("No last known location information.");
                return null;
            }
        }
    }

    public Location getCachedLocation() {
        Location[] cachedLocations = getCachedLocations();
        if (cachedLocations != null) {
            for (Location location : cachedLocations) {
                if (location != null && checkValidity(location)) {
                    return location;
                }
            }
        }
        log("No proper cached location information.");
        return null;
    }

    public void startLocationUpdates(long j) {
        this.mLocationUpdateStarted = true;
        LocationRequest locationRequestBuild = new LocationRequest.Builder(500L).setMinUpdateIntervalMillis(500L).setQuality(100).build();
        LocationApi locationApi = this.mLocationApi;
        LocationListenerProxy locationListenerProxy = this.mLocationListeners[0];
        final LocationHandler locationHandler = this.mHandler;
        Objects.requireNonNull(locationHandler);
        if (!locationApi.requestLocationUpdates("gps", locationRequestBuild, locationListenerProxy, new Executor() { // from class: com.android.imsstack.imsservice.mmtel.ImsLocationHelper$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                locationHandler.post(runnable);
            }
        })) {
            log("Location(gps) update request is failed");
        }
        LocationRequest locationRequestBuild2 = new LocationRequest.Builder(500L).setMinUpdateIntervalMillis(500L).setQuality(100).build();
        LocationApi locationApi2 = this.mLocationApi;
        LocationListenerProxy locationListenerProxy2 = this.mLocationListeners[1];
        final LocationHandler locationHandler2 = this.mHandler;
        Objects.requireNonNull(locationHandler2);
        if (!locationApi2.requestLocationUpdates("network", locationRequestBuild2, locationListenerProxy2, new Executor() { // from class: com.android.imsstack.imsservice.mmtel.ImsLocationHelper$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Executor
            public final void execute(Runnable runnable) {
                locationHandler2.post(runnable);
            }
        })) {
            log("Location(network) update request is failed");
        }
        if (j > 0) {
            stopWaitingTimer();
            startWaitingTimer(j);
        }
        log("startLocationUpdates");
    }

    public void stopLocationUpdates() {
        if (this.mLocationUpdateStarted) {
            int i = 0;
            while (true) {
                LocationListenerProxy[] locationListenerProxyArr = this.mLocationListeners;
                if (i >= locationListenerProxyArr.length) {
                    break;
                }
                this.mLocationApi.removeUpdates(locationListenerProxyArr[i]);
                i++;
            }
            log("stopLocationUpdates");
        }
        this.mLocationUpdateStarted = false;
        stopWaitingTimer();
    }

    private boolean startWaitingTimer(long j) {
        TimerInterface timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerInterface == null) {
            return false;
        }
        long jStartTimer = timerInterface.startTimer(j, this.mTimerListener);
        this.mWaitingTimer = jStartTimer;
        if (jStartTimer == -1) {
            log("WaitingTimer :: start failed");
            return false;
        }
        log("WaitingTimer :: started");
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopWaitingTimer() {
        if (this.mWaitingTimer == -1) {
            return;
        }
        TimerInterface timerInterface = (TimerInterface) AgentFactory.getInstance().getAgent(TimerInterface.class);
        if (timerInterface != null) {
            log("WaitingTimer :: stopped");
            timerInterface.stopTimer(this.mWaitingTimer);
        }
        this.mWaitingTimer = -1L;
    }

    private boolean checkValidity(Location location) {
        if (this.mPositionInfoRequired && Double.compare(location.getLatitude(), 0.0d) == 0 && Double.compare(location.getLongitude(), 0.0d) == 0) {
            log(location.getProvider() + " :: Lat/Lon is invalid; lat=" + location.getLatitude() + ", lon=" + location.getLongitude());
            return false;
        }
        if (this.mValidityPeriod <= 0) {
            return true;
        }
        long elapsedRealtimeNanos = location.getElapsedRealtimeNanos();
        long jElapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos();
        long j = jElapsedRealtimeNanos - elapsedRealtimeNanos;
        if (ImsLog.isDebuggable()) {
            logi("Location information :: timeLag=" + j + "; " + elapsedRealtimeNanos + "(" + ImsUtils.getUtcTimeFormat(elapsedRealtimeNanos / 1000000) + ") >> " + jElapsedRealtimeNanos + "(" + ImsUtils.getUtcTimeFormat(jElapsedRealtimeNanos / 1000000) + ")");
        } else {
            logi("Location information :: timeLag=" + j + "; " + elapsedRealtimeNanos + " >> " + jElapsedRealtimeNanos);
        }
        if (j <= 0 || j <= this.mValidityPeriod) {
            return true;
        }
        log(location.getProvider() + " :: Location information is expired; validityPeriod=" + this.mValidityPeriod);
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAndNotifyLocationUpdatesCompleted() {
        boolean z = true;
        int i = 0;
        while (true) {
            LocationListenerProxy[] locationListenerProxyArr = this.mLocationListeners;
            if (i >= locationListenerProxyArr.length) {
                break;
            }
            if (!locationListenerProxyArr[i].isUpdateDone()) {
                z = false;
            }
            i++;
        }
        if (z) {
            stopWaitingTimer();
            LocationHandler locationHandler = this.mHandler;
            if (locationHandler != null) {
                Message.obtain(locationHandler, 102).sendToTarget();
            }
        }
    }

    private Location[] getCachedLocations() {
        LocationInterface locationInterface = this.mCallContext.getLocationInterface();
        if (locationInterface != null) {
            return locationInterface.getCachedLocations();
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }

    private static void logi(String str) {
        ImsLog.i("[ISIL] " + str);
    }

    class LocationHandler extends Handler {
        public LocationHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 101) {
                ImsLocationHelper.this.stopWaitingTimer();
                if (ImsLocationHelper.this.mListener != null) {
                    ImsLocationHelper.this.mListener.onLocationUpdateTimeout();
                    return;
                }
                return;
            }
            if (i == 102 && ImsLocationHelper.this.mListener != null) {
                ImsLocationHelper.this.mListener.onLocationUpdated();
            }
        }
    }

    class LocationListenerProxy implements LocationApi.Listener {
        Location mLastLocation;
        String mProvider;
        boolean mValid = false;
        boolean mUpdateDone = false;

        @Override // android.location.LocationListener
        public void onProviderEnabled(String str) {
        }

        public LocationListenerProxy(String str) {
            this.mProvider = str;
            this.mLastLocation = new Location(this.mProvider);
        }

        @Override // android.location.LocationListener
        public void onLocationChanged(Location location) {
            if (!this.mValid) {
                ImsLocationHelper.log(this.mProvider + " :: Got first location.");
                if (ImsLog.isDebuggable()) {
                    ImsLocationHelper.log("Location=" + location);
                }
            }
            this.mLastLocation.set(location);
            this.mValid = true;
            this.mUpdateDone = true;
            ImsLocationHelper.this.checkAndNotifyLocationUpdatesCompleted();
        }

        @Override // android.location.LocationListener
        public void onProviderDisabled(String str) {
            this.mValid = false;
            this.mUpdateDone = true;
            ImsLocationHelper.this.checkAndNotifyLocationUpdatesCompleted();
        }

        @Override // com.android.imsstack.core.agents.LocationApi.Listener
        public void onServiceDisconnected() {
            ImsLocationHelper.log("onServiceDisconnected");
            this.mValid = false;
            this.mUpdateDone = true;
            ImsLocationHelper.this.checkAndNotifyLocationUpdatesCompleted();
        }

        public Location current() {
            if (this.mValid) {
                return this.mLastLocation;
            }
            return null;
        }

        public Location getLastKnownLocationInfo() {
            return ImsLocationHelper.this.mLocationApi.getLastKnownLocation(this.mProvider);
        }

        public boolean isUpdateDone() {
            return this.mUpdateDone;
        }
    }
}
