package com.android.imsstack.imsservice.mmtel;

import android.os.DeadObjectException;
import android.telephony.ims.ImsCallForwardInfo;
import android.telephony.ims.ImsReasonInfo;
import android.telephony.ims.ImsSsInfo;
import android.telephony.ims.ImsUtListener;
import android.telephony.ims.stub.ImsUtImplBase;
import android.text.TextUtils;
import com.android.imsstack.enabler.IBaseContext;
import com.android.imsstack.imsservice.mmtel.ut.UtCommand;
import com.android.imsstack.imsservice.mmtel.ut.UtFactory;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtListener;
import com.android.imsstack.util.ImsLog;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class ImsUtImpl extends ImsUtImplBase {
    private static boolean DBG = ImsLog.isDebuggable();
    private final IBaseContext mContext;
    ImsUtListener mListener = null;
    private IUtInterface mUt = null;
    private IUtListener mUtListenerProxy = null;
    private int mTransactionId = 1;

    public ImsUtImpl(IBaseContext iBaseContext) {
        this.mContext = iBaseContext;
        init();
    }

    public void init() {
        IUtInterface utInterface = UtFactory.getInstance().getUtInterface(this.mContext.getSlotId());
        this.mUt = utInterface;
        if (utInterface == null) {
            return;
        }
        utInterface.start(this.mContext.getContext());
        UtListenerProxy utListenerProxy = new UtListenerProxy();
        this.mUtListenerProxy = utListenerProxy;
        this.mUt.setListener(utListenerProxy);
    }

    public void clear() {
        IUtInterface iUtInterface = this.mUt;
        if (iUtInterface == null) {
            return;
        }
        iUtInterface.close();
        this.mUtListenerProxy = null;
        this.mUt.setListener(null);
        this.mUt = null;
    }

    public void dispose() {
        clear();
        UtFactory.getInstance().releaseUtInterface(this.mContext.getSlotId());
    }

    public IUtInterface getUtInterface() {
        return this.mUt;
    }

    private int getTransactionId() {
        int i;
        synchronized (this) {
            try {
                if (this.mTransactionId == Integer.MAX_VALUE) {
                    this.mTransactionId = 1;
                }
                i = this.mTransactionId;
                this.mTransactionId = i + 1;
            } catch (Throwable th) {
                throw th;
            }
        }
        return i;
    }

    public void close() {
        if (DBG) {
            log("close");
        }
    }

    public int queryCallBarring(int i) {
        if (DBG) {
            log("queryCallBarring :: cbType=" + i);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 0, 5, this.mUtListenerProxy).setCondition(i).build().startTransaction();
        return transactionId;
    }

    public int queryCallBarringForServiceClass(int i, int i2) {
        if (DBG) {
            log("queryCallBarringForServiceClass :: cbType=" + i + ", serviceClass=" + i2);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 0, 5, this.mUtListenerProxy).setCondition(i).setServiceClass(i2).build().startTransaction();
        return transactionId;
    }

    public int queryCallForward(int i, String str) {
        if (DBG) {
            log("queryCallForward :: condition=" + i + ", number=" + str);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 1, 5, this.mUtListenerProxy).setCondition(i).setTargetNumber(str).build().startTransaction();
        return transactionId;
    }

    public int queryCallWaiting() {
        if (DBG) {
            log("queryCallWaiting :: ");
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 2, 5, this.mUtListenerProxy).build().startTransaction();
        return transactionId;
    }

    public int queryCLIR() {
        if (DBG) {
            log("queryCLIR :: ");
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 3, 5, this.mUtListenerProxy).build().startTransaction();
        return transactionId;
    }

    public int queryCLIP() {
        if (DBG) {
            log("queryCLIP :: ");
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 4, 5, this.mUtListenerProxy).build().startTransaction();
        return transactionId;
    }

    public int queryCOLR() {
        if (DBG) {
            log("queryCOLR :: ");
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 5, 5, this.mUtListenerProxy).build().startTransaction();
        return transactionId;
    }

    public int queryCOLP() {
        if (DBG) {
            log("queryCOLP :: ");
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 6, 5, this.mUtListenerProxy).build().startTransaction();
        return transactionId;
    }

    public int updateCallBarring(int i, int i2, String[] strArr) {
        if (DBG) {
            log("updateCallBarring :: cbType=" + i + ", action=" + i2 + ", barringList=" + Arrays.toString(strArr));
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 0, i2, this.mUtListenerProxy).setCondition(i).setBarringList(strArr).build().startTransaction();
        return transactionId;
    }

    public int updateCallBarringForServiceClass(int i, int i2, String[] strArr, int i3) {
        if (DBG) {
            log("updateCallBarringForServiceClass :: cbType=" + i + ", action=" + i2 + ", serviceClass=" + i3 + ", barringList=" + Arrays.toString(strArr));
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 0, i2, this.mUtListenerProxy).setCondition(i).setBarringList(strArr).setServiceClass(i3).build().startTransaction();
        return transactionId;
    }

    public int updateCallBarringWithPassword(int i, int i2, String[] strArr, int i3, String str) {
        if (DBG) {
            StringBuilder sb = new StringBuilder("updateCallBarringWithPassword :: cbType=");
            sb.append(i);
            sb.append(", action=");
            sb.append(i2);
            sb.append(", serviceClass=");
            sb.append(i3);
            sb.append(", barringList=");
            sb.append(Arrays.toString(strArr));
            sb.append(", password=");
            sb.append(TextUtils.isEmpty(str) ? null : "****");
            log(sb.toString());
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 0, i2, this.mUtListenerProxy).setCondition(i).setBarringList(strArr).setServiceClass(i3).setPassword(str).build().startTransaction();
        return transactionId;
    }

    public int updateCallForward(int i, int i2, String str, int i3, int i4) {
        if (DBG) {
            log("updateCallForward :: action=" + i + ", condition=" + i2 + ", number=" + str + ", serviceClass=" + i3 + ", timeSeconds=" + i4);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 1, i, this.mUtListenerProxy).setCondition(i2).setTargetNumber(str).setServiceClass(i3).setNoReplyTimer(i4).build().startTransaction();
        return transactionId;
    }

    public int updateCallWaiting(boolean z, int i) {
        if (DBG) {
            log("updateCallWaiting :: enable=" + z + ", serviceClass=" + i);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 2, z ? 1 : 0, this.mUtListenerProxy).setEnable(z).setServiceClass(i).build().startTransaction();
        return transactionId;
    }

    public int updateCLIR(int i) {
        if (DBG) {
            log("updateCLIR :: clirMode=" + i);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 3, i != 1 ? 0 : 1, this.mUtListenerProxy).setClirMode(i).build().startTransaction();
        return transactionId;
    }

    public int updateCLIP(boolean z) {
        if (DBG) {
            log("updateCLIP :: enable=" + z);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 4, z ? 1 : 0, this.mUtListenerProxy).setEnable(z).build().startTransaction();
        return transactionId;
    }

    public int updateCOLR(int i) {
        if (DBG) {
            log("updateCOLR :: presentation=" + i);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 5, i != 1 ? 0 : 1, this.mUtListenerProxy).setColrPresentation(i).build().startTransaction();
        return transactionId;
    }

    public int updateCOLP(boolean z) {
        if (DBG) {
            log("updateCOLP :: enable=" + z);
        }
        if (this.mUt == null) {
            return -802;
        }
        int transactionId = getTransactionId();
        new UtCommand.Builder(this.mContext, transactionId, 6, z ? 1 : 0, this.mUtListenerProxy).setEnable(z).build().startTransaction();
        return transactionId;
    }

    public void setListener(ImsUtListener imsUtListener) {
        this.mListener = imsUtListener;
    }

    public void changeCapabilities(List list, List list2) {
        IUtInterface iUtInterface = this.mUt;
        if (iUtInterface == null) {
            return;
        }
        iUtInterface.changeCapabilities(list, list2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void postAndRunTask(Runnable runnable) {
        this.mContext.getExecutor().execute(runnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(Throwable th, String str) {
        ImsLog.e(this.mContext.getSlotId(), "[ISIL] " + str + th, th);
        if (th instanceof DeadObjectException) {
            this.mListener = null;
        }
    }

    private void log(String str) {
        ImsLog.d(this.mContext.getSlotId(), "[ISIL] " + str);
    }

    class UtListenerProxy implements IUtListener {
        private UtListenerProxy() {
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationUpdated(final int i) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationUpdated(i);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationUpdated");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationUpdateFailed(final int i, final ImsReasonInfo imsReasonInfo) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationUpdateFailed(i, imsReasonInfo);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationUpdateFailed");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void lineIdentificationSupplementaryServiceResponse(final int i, final ImsSsInfo imsSsInfo) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onLineIdentificationSupplementaryServiceResponse(i, imsSsInfo);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationQueried");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationCallBarringQueried(final int i, final ImsSsInfo[] imsSsInfoArr) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.4
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationCallBarringQueried(i, imsSsInfoArr);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationQueried");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationCallForwardQueried(final int i, final ImsCallForwardInfo[] imsCallForwardInfoArr) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.5
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationCallForwardQueried(i, imsCallForwardInfoArr);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationQueried");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationCallWaitingQueried(final int i, final ImsSsInfo[] imsSsInfoArr) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.6
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationCallWaitingQueried(i, imsSsInfoArr);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationQueried");
                    }
                }
            });
        }

        @Override // com.android.imsstack.imsservice.mmtel.ut.base.IUtListener
        public void utConfigurationQueryFailed(final int i, final ImsReasonInfo imsReasonInfo) {
            ImsUtImpl imsUtImpl = ImsUtImpl.this;
            if (imsUtImpl.mListener == null) {
                return;
            }
            imsUtImpl.postAndRunTask(new Runnable() { // from class: com.android.imsstack.imsservice.mmtel.ImsUtImpl.UtListenerProxy.7
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ImsUtImpl.this.mListener.onUtConfigurationQueryFailed(i, imsReasonInfo);
                    } catch (Throwable th) {
                        ImsUtImpl.this.log(th, "onConfigurationQueryFailed");
                    }
                }
            });
        }
    }
}
