package com.android.imsstack.core.agents;

import android.location.Location;

/* JADX INFO: loaded from: classes.dex */
public interface LocationInterface extends IAgent {

    public interface Listener {
        void onInstantRequestedLocationUpdated();

        void onLastKnownCountryUpdated();
    }

    void addListener(Listener listener);

    void cancelLocationUpdate(int i);

    Location[] getCachedLocations();

    String[] getLastKnownLocation(int i);

    void removeListener(Listener listener);

    int requestLocationUpdate(int i);

    void startListeningForLocation(int i);

    void stopListeningForLocation();
}
