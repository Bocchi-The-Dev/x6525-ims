package com.android.imsstack.util;

import android.content.Context;
import android.location.Geocoder;
import android.os.Handler;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public class GeocoderProxy {
    private List mAddresses;
    private final Context mContext;
    private final Handler mHandler;
    private double mLatitude;
    private double mLongitude;
    private final Object mLock = new Object();
    private final GeocodeExecutor mGeocodeExecutor = new GeocodeExecutor();

    public GeocoderProxy(Context context, Handler handler) {
        this.mContext = context;
        this.mHandler = handler;
    }

    public static List getAddressesFromLocation(Context context, double d, double d2, int i) {
        try {
            SynchronousGeocoder synchronousGeocoder = new SynchronousGeocoder();
            new Geocoder(context, Locale.US).getFromLocation(d, d2, i, synchronousGeocoder);
            return synchronousGeocoder.getResults();
        } catch (IOException | IllegalArgumentException e) {
            ImsLog.w("GeocoderProxy :: " + e.getMessage());
            return null;
        } catch (Exception e2) {
            ImsLog.e("GeocoderProxy :: " + e2.getMessage());
            return null;
        }
    }

    public List getAddressesFromLocation(double d, double d2, int i) {
        return getAddressesFromLocation(this.mContext, d, d2, i);
    }

    public void findAddressFromLocation(long j) {
        synchronized (this.mLock) {
            this.mHandler.post(this.mGeocodeExecutor);
            try {
                this.mLock.wait(j);
            } catch (InterruptedException unused) {
                ImsLog.w("Interrupted while trying to get address from Geocode");
            }
        }
    }

    public List getAddresses() {
        List list;
        synchronized (this.mLock) {
            list = this.mAddresses;
        }
        return list;
    }

    public void setLatAndLong(double d, double d2) {
        synchronized (this.mLock) {
            this.mLatitude = d;
            this.mLongitude = d2;
            this.mAddresses = null;
        }
    }

    final class GeocodeExecutor implements Runnable {
        private GeocodeExecutor() {
        }

        @Override // java.lang.Runnable
        public void run() {
            double d;
            double d2;
            synchronized (GeocoderProxy.this.mLock) {
                d = GeocoderProxy.this.mLatitude;
                d2 = GeocoderProxy.this.mLongitude;
            }
            List addressesFromLocation = GeocoderProxy.getAddressesFromLocation(GeocoderProxy.this.mContext, d, d2, 1);
            synchronized (GeocoderProxy.this.mLock) {
                GeocoderProxy.this.mAddresses = addressesFromLocation;
                GeocoderProxy.this.mLock.notifyAll();
            }
        }
    }

    class SynchronousGeocoder implements Geocoder.GeocodeListener {
        private final CountDownLatch mLatch = new CountDownLatch(1);
        private String mError = null;
        private List mResults = Collections.EMPTY_LIST;

        SynchronousGeocoder() {
        }

        @Override // android.location.Geocoder.GeocodeListener
        public void onGeocode(List list) {
            this.mResults = list;
            this.mLatch.countDown();
        }

        @Override // android.location.Geocoder.GeocodeListener
        public void onError(String str) {
            this.mError = str;
            this.mLatch.countDown();
        }

        public List getResults() throws IOException {
            try {
                if (!this.mLatch.await(30000L, TimeUnit.MILLISECONDS)) {
                    this.mError = "Service not available";
                }
            } catch (InterruptedException unused) {
                Thread.currentThread().interrupt();
            }
            String str = this.mError;
            if (str != null) {
                throw new IOException(str);
            }
            return this.mResults;
        }
    }
}
