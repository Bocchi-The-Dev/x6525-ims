package com.android.imsstack.imsservice.mmtel;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.LocationInterface;
import com.android.imsstack.core.agents.NativeStateInterface;
import com.android.imsstack.core.agents.SimInterface;
import com.android.imsstack.core.agents.UsatInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.agents.dcmif.IDcNetWatcher;
import com.android.imsstack.enabler.mtc.CallFeature;
import com.android.imsstack.enabler.mtc.IServiceStateTracker;
import com.android.imsstack.enabler.mtc.MtcApp;
import com.android.imsstack.enabler.mtc.MtcServiceStateTracker;
import com.android.imsstack.imsservice.mmtel.base.ICallContext;
import com.android.imsstack.imsservice.mmtel.base.ICallLocationPolicy;
import com.android.imsstack.imsservice.mmtel.base.ISrvccStateTracker;
import com.android.imsstack.imsservice.mmtel.base.ImsApp;
import com.android.imsstack.imsservice.mmtel.base.TtyModeTracker;
import com.android.imsstack.imsservice.mmtel.internal.SrvccStateTracker;
import com.android.imsstack.imsservice.mmtel.internal.WfcSettingTracker;
import com.android.imsstack.internal.ImsStackRegistry;
import com.android.imsstack.util.ImsLog;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class ImsCallContext implements ICallContext {
    private final ImsApp mApp;
    private ImsCallLocationPolicy mCallLocationPolicy;
    private final Context mContext;
    private final Executor mExecutor;
    private final Handler mHandler;
    private MtcApp mMtcApp;
    private MtcServiceStateTracker mServiceStateTracker;
    private SrvccStateTracker mSrvccStateTracker;
    private TtyModeTracker mTtyModeTracker;
    private WfcSettingTracker mWfcSettingTracker;

    public ImsCallContext(Context context, Executor executor, Looper looper, ImsApp imsApp) {
        this.mContext = context;
        this.mExecutor = executor;
        this.mApp = imsApp;
        this.mHandler = new Handler(looper);
        this.mWfcSettingTracker = new WfcSettingTracker(this);
        this.mServiceStateTracker = new MtcServiceStateTracker(this);
        MtcApp mtcApp = new MtcApp(this);
        this.mMtcApp = mtcApp;
        mtcApp.setServiceStateListener(this.mServiceStateTracker);
    }

    public ImsCallContext(Context context, Executor executor, ImsApp imsApp, WfcSettingTracker wfcSettingTracker, MtcServiceStateTracker mtcServiceStateTracker, MtcApp mtcApp, Looper looper) {
        this.mContext = context;
        this.mExecutor = executor;
        this.mApp = imsApp;
        this.mWfcSettingTracker = wfcSettingTracker;
        this.mServiceStateTracker = mtcServiceStateTracker;
        this.mMtcApp = mtcApp;
        mtcApp.setServiceStateListener(mtcServiceStateTracker);
        this.mHandler = new Handler(looper);
    }

    public void init() {
        this.mMtcApp.init();
        this.mMtcApp.setServiceStateListener(this.mServiceStateTracker);
        this.mWfcSettingTracker.init();
    }

    public void clear() {
        log("clear");
        this.mMtcApp.setServiceStateListener(null);
        this.mMtcApp.clear();
        this.mServiceStateTracker.clear();
        this.mWfcSettingTracker.clear();
        this.mCallLocationPolicy = null;
        SrvccStateTracker srvccStateTracker = this.mSrvccStateTracker;
        if (srvccStateTracker != null) {
            srvccStateTracker.dispose();
            this.mSrvccStateTracker = null;
        }
        this.mHandler.removeCallbacksAndMessages(null);
    }

    public void dispose() {
        log("dispose");
        this.mWfcSettingTracker.dispose();
        this.mServiceStateTracker.dispose();
        this.mMtcApp.setServiceStateListener(null);
        this.mMtcApp.close();
        this.mTtyModeTracker = null;
        this.mCallLocationPolicy = null;
        SrvccStateTracker srvccStateTracker = this.mSrvccStateTracker;
        if (srvccStateTracker != null) {
            srvccStateTracker.dispose();
            this.mSrvccStateTracker = null;
        }
        this.mHandler.removeCallbacksAndMessages(null);
    }

    @Override // com.android.imsstack.enabler.IContext
    public Context getContext() {
        return this.mContext;
    }

    @Override // com.android.imsstack.enabler.IContext
    public Executor getExecutor() {
        return this.mExecutor;
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public Handler getCallHandler() {
        return this.mHandler;
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public Looper getCallLooper() {
        return getLooper();
    }

    @Override // com.android.imsstack.enabler.IContext
    public Handler getDefaultHandler() {
        return AppContext.getInstance().getMainHandler();
    }

    @Override // com.android.imsstack.enabler.IContext
    public Looper getDefaultLooper() {
        return AppContext.getInstance().getMainLooper();
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getPhoneId() {
        return this.mApp.getPhoneId();
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getSlotId() {
        return getPhoneId();
    }

    @Override // com.android.imsstack.enabler.IContext
    public int getSubId() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, getSlotId());
        return simInterface != null ? simInterface.getSubId() : MSimUtils.getSubId(getPhoneId());
    }

    public Looper getLooper() {
        return this.mHandler.getLooper();
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public IServiceStateTracker getServiceStateTracker() {
        return this.mServiceStateTracker;
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public IDcNetWatcher getDcNetWatcher() {
        return (IDcNetWatcher) DcFactory.getDcAgent(IDcNetWatcher.class, getSlotId());
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public NativeStateInterface getNativeStateInterface() {
        return (NativeStateInterface) AgentFactory.getInstance().getAgent(NativeStateInterface.class, getSlotId());
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public LocationInterface getLocationInterface() {
        return (LocationInterface) AgentFactory.getInstance().getAgent(LocationInterface.class, getSlotId());
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public UsatInterface getUsatInterface() {
        SimInterface simInterface = (SimInterface) AgentFactory.getInstance().getAgent(SimInterface.class, getSlotId());
        if (simInterface != null) {
            return simInterface.getUsatInterface();
        }
        return null;
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public boolean isImsServiceStarted() {
        return ImsStackRegistry.isImsServiceStarted(getSlotId());
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public void addImsServiceListener(ImsStackRegistry.ImsServiceListener imsServiceListener) {
        ImsStackRegistry.addImsServiceListener(imsServiceListener);
    }

    @Override // com.android.imsstack.enabler.IBaseContext
    public void removeImsServiceListener(ImsStackRegistry.ImsServiceListener imsServiceListener) {
        ImsStackRegistry.removeImsServiceListener(imsServiceListener);
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public ImsApp getApp() {
        return this.mApp;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public ICallLocationPolicy getCallLocationPolicy() {
        if (this.mCallLocationPolicy == null && isLocationRequiredForCall()) {
            this.mCallLocationPolicy = new ImsCallLocationPolicy(this);
        }
        return this.mCallLocationPolicy;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public ISrvccStateTracker getSrvccStateTracker() {
        if (this.mSrvccStateTracker == null && CallFeature.isSrvccSupported(getSlotId())) {
            this.mSrvccStateTracker = new SrvccStateTracker(this);
        }
        return this.mSrvccStateTracker;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public TtyModeTracker getTtyModeTracker() {
        if (this.mTtyModeTracker == null && CallFeature.isTtySupported(getSlotId())) {
            this.mTtyModeTracker = new TtyModeTracker();
        }
        return this.mTtyModeTracker;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public int getMediaCapabilities(int i, int i2) {
        if (i2 == 1) {
            return getAudioCapabilities(i);
        }
        if (i2 == 2) {
            return getVideoCapabilities();
        }
        return 0;
    }

    @Override // com.android.imsstack.imsservice.mmtel.base.ICallContext
    public Object getMtcCall(long j) {
        return this.mMtcApp.getCallManager().getCall(j);
    }

    public boolean isLocationRequiredForCall() {
        return ImsCallLocationPolicy.isLocationRequired(this.mContext, getSlotId());
    }

    public MtcApp getMtcApp() {
        return this.mMtcApp;
    }

    public boolean hasAccessBearerCapabilitiesForHDCall() {
        IDcNetWatcher dcNetWatcher = getDcNetWatcher();
        if (dcNetWatcher != null && (dcNetWatcher.is4G() || dcNetWatcher.is5G())) {
            return true;
        }
        WfcSettingTracker wfcSettingTracker = this.mWfcSettingTracker;
        return wfcSettingTracker != null && wfcSettingTracker.isWfcEnabled() && this.mWfcSettingTracker.isWfcAvailable();
    }

    public int getAudioHDQuality() {
        return CallFeature.isAudioEvsSupported(getSlotId()) ? 19 : 2;
    }

    public int getVideoHDQuality() {
        return (!CallFeature.isVideoHevcSupported(getSlotId()) || TextUtils.isEmpty(ImsPrivateProperties.Ephemeral.get("h265_video_quality", "720p", getSlotId()))) ? 16 : 524288;
    }

    private int getAudioCapabilities(int i) {
        if (ImsCallUtils.isVoiceCall(i)) {
            return getAudioHDQuality();
        }
        if (ImsCallUtils.isVideoCall(i) && hasAccessBearerCapabilitiesForHDCall()) {
            return getAudioHDQuality();
        }
        return 1;
    }

    private int getVideoCapabilities() {
        if (hasAccessBearerCapabilitiesForHDCall()) {
            return getVideoHDQuality();
        }
        return 4;
    }

    private static void log(String str) {
        ImsLog.d("[ISIL] " + str);
    }
}
