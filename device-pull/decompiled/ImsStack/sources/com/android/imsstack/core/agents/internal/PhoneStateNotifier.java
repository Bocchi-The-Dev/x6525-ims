package com.android.imsstack.core.agents.internal;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.BarringInfo;
import android.telephony.PreciseCallState;
import android.telephony.PreciseDataConnectionState;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import com.android.imsstack.core.agents.IPhoneStateNotifier;
import com.android.imsstack.core.agents.ImsPhoneStateListener;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class PhoneStateNotifier implements IPhoneStateNotifier {
    private final EventObserver mEventObserver;
    private final PhoneStateHandler mHandler;
    private ImsPhoneStateListener mListener;
    private final Object mLock = new Object();
    private int mEvents = 0;

    public interface EventObserver {
        void onPhoneStateEventChanged(IPhoneStateNotifier iPhoneStateNotifier, int i, int i2);
    }

    public PhoneStateNotifier(Looper looper, EventObserver eventObserver) {
        this.mHandler = looper != null ? new PhoneStateHandler(looper) : null;
        this.mEventObserver = eventObserver;
    }

    @Override // com.android.imsstack.core.agents.IPhoneStateNotifier
    public int getEvents() {
        int i;
        synchronized (this.mLock) {
            i = this.mEvents;
        }
        return i;
    }

    @Override // com.android.imsstack.core.agents.IPhoneStateNotifier
    public void setEvents(int i) {
        int i2;
        synchronized (this.mLock) {
            i2 = this.mEvents;
            this.mEvents = i;
        }
        EventObserver eventObserver = this.mEventObserver;
        if (eventObserver == null || i2 == i) {
            return;
        }
        eventObserver.onPhoneStateEventChanged(this, getEvents(), i & (i2 ^ i));
    }

    @Override // com.android.imsstack.core.agents.IPhoneStateNotifier
    public void setListener(ImsPhoneStateListener imsPhoneStateListener) {
        synchronized (this.mLock) {
            this.mListener = imsPhoneStateListener;
        }
    }

    public void notifyCallState(int i) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onCallStateChanged(i);
        } else {
            Message.obtain(phoneStateHandler, 2, i, 0).sendToTarget();
        }
    }

    public void notifyCellInfo(List list) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onCellInfoChanged(list);
        } else {
            Message.obtain(phoneStateHandler, 16, list).sendToTarget();
        }
    }

    public void notifyPreciseCallState(PreciseCallState preciseCallState) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onPreciseCallStateChanged(preciseCallState);
        } else {
            Message.obtain(phoneStateHandler, 4, preciseCallState).sendToTarget();
        }
    }

    public void notifyServiceState(ServiceState serviceState) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onServiceStateChanged(serviceState);
        } else {
            Message.obtain(phoneStateHandler, 1, serviceState).sendToTarget();
        }
    }

    public void notifySignalStrengths(SignalStrength signalStrength) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onSignalStrengthsChanged(signalStrength);
        } else {
            Message.obtain(phoneStateHandler, 32, signalStrength).sendToTarget();
        }
    }

    public void notifySrvccState(int i) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onSrvccStateChanged(i);
        } else {
            Message.obtain(phoneStateHandler, 8, i, 0).sendToTarget();
        }
    }

    public void notifyPreciseDataConnectionState(PreciseDataConnectionState preciseDataConnectionState) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onPreciseDataConnectionStateChanged(preciseDataConnectionState);
        } else {
            Message.obtain(phoneStateHandler, 64, preciseDataConnectionState).sendToTarget();
        }
    }

    public void notifyBarringInfo(BarringInfo barringInfo) {
        PhoneStateHandler phoneStateHandler = this.mHandler;
        if (phoneStateHandler == null) {
            onBarringInfoChanged(barringInfo);
        } else {
            Message.obtain(phoneStateHandler, 128, barringInfo).sendToTarget();
        }
    }

    protected boolean isEventSet(int i) {
        boolean z;
        synchronized (this.mLock) {
            z = (this.mEvents & i) == i;
        }
        return z;
    }

    protected void onCallStateChanged(int i) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(2)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onCallStateChanged(i);
            }
        }
    }

    protected void onCellInfoChanged(List list) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(16)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onCellInfoChanged(list);
            }
        }
    }

    protected void onPreciseCallStateChanged(PreciseCallState preciseCallState) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(4)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onPreciseCallStateChanged(preciseCallState);
            }
        }
    }

    protected void onServiceStateChanged(ServiceState serviceState) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(1)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onServiceStateChanged(serviceState);
            }
        }
    }

    protected void onSignalStrengthsChanged(SignalStrength signalStrength) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(32)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onSignalStrengthsChanged(signalStrength);
            }
        }
    }

    protected void onSrvccStateChanged(int i) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(8)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onSrvccStateChanged(i);
            }
        }
    }

    protected void onPreciseDataConnectionStateChanged(PreciseDataConnectionState preciseDataConnectionState) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(64)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onPreciseDataConnectionStateChanged(preciseDataConnectionState);
            }
        }
    }

    protected void onBarringInfoChanged(BarringInfo barringInfo) {
        ImsPhoneStateListener imsPhoneStateListener;
        if (isEventSet(128)) {
            synchronized (this.mLock) {
                imsPhoneStateListener = this.mListener;
            }
            if (imsPhoneStateListener != null) {
                imsPhoneStateListener.onBarringInfoChanged(barringInfo);
            }
        }
    }

    final class PhoneStateHandler extends Handler {
        public PhoneStateHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 1) {
                PhoneStateNotifier.this.onServiceStateChanged((ServiceState) message.obj);
                return;
            }
            if (i == 2) {
                PhoneStateNotifier.this.onCallStateChanged(message.arg1);
                return;
            }
            if (i == 4) {
                PhoneStateNotifier.this.onPreciseCallStateChanged((PreciseCallState) message.obj);
                return;
            }
            if (i == 8) {
                PhoneStateNotifier.this.onSrvccStateChanged(message.arg1);
                return;
            }
            if (i == 16) {
                PhoneStateNotifier.this.onCellInfoChanged((List) message.obj);
                return;
            }
            if (i == 32) {
                PhoneStateNotifier.this.onSignalStrengthsChanged((SignalStrength) message.obj);
            } else if (i == 64) {
                PhoneStateNotifier.this.onPreciseDataConnectionStateChanged((PreciseDataConnectionState) message.obj);
            } else {
                if (i != 128) {
                    return;
                }
                PhoneStateNotifier.this.onBarringInfoChanged((BarringInfo) message.obj);
            }
        }
    }
}
