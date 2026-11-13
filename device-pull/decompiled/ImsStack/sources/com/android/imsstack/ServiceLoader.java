package com.android.imsstack;

import com.android.imsstack.base.AppContext;
import com.android.imsstack.base.MSimUtils;
import com.android.imsstack.core.agents.AgentFactory;
import com.android.imsstack.core.agents.ConfigAgent;
import com.android.imsstack.core.agents.ConfigInterface;
import com.android.imsstack.core.agents.dcm.DcFactory;
import com.android.imsstack.core.carrier.CarrierInfo;
import com.android.imsstack.core.config.FeatureConfig;
import com.android.imsstack.enabler.aos.AosFactory;
import com.android.imsstack.enabler.media.VideoConfigSpropGenerator;
import com.android.imsstack.imsservice.mmtel.ut.UtFactory;
import com.android.imsstack.internal.ImsStackRegistry;
import com.android.imsstack.internal.imsservice.ImsServiceRegistry;
import com.android.imsstack.jni.JniImsProxy;
import com.android.imsstack.jni.NativeCommands;
import com.android.imsstack.system.SystemInterface;
import com.android.imsstack.test.ImsTestMode;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class ServiceLoader {
    private boolean mInitialized;
    private boolean mJniReady;

    ServiceLoader() {
    }

    public boolean isInitialized() {
        return this.mInitialized;
    }

    public void initJni() {
        if (this.mJniReady) {
            return;
        }
        Log.i(this, "initJni");
        NativeCommands.setDeviceConfig(AppContext.getInstance());
        JniImsProxy.init();
        this.mJniReady = true;
    }

    public void init() {
        if (isInitialized()) {
            return;
        }
        Log.i(this, "init");
        AppContext appContext = AppContext.getInstance();
        ImsLog.init();
        NativeCommands.setDeviceConfig(appContext);
        SystemInterface.getInstance().init();
        AgentFactory agentFactory = AgentFactory.getInstance();
        agentFactory.createAgents();
        agentFactory.initAgents(appContext);
        this.mInitialized = true;
    }

    public void start(int i) {
        Log.i(this, "Started on slot" + i);
        AppContext appContext = AppContext.getInstance();
        initUserSettings(i);
        ImsTestMode.getInstance().init(i);
        FeatureConfig.init(i);
        SystemInterface.getInstance().start(i);
        AgentFactory agentFactory = AgentFactory.getInstance();
        agentFactory.createAgentsForSlot(i);
        agentFactory.initAgentsForSlot(appContext, i);
        AosFactory.getInstance().init(i);
        updateCarrierConfig(i);
        DcFactory.createDcAgents(i);
        DcFactory.initDcAgents(appContext, i);
        if (UtFactory.getInstance().getUtInterface(i) != null) {
            UtFactory.getInstance().getUtInterface(i).start(appContext);
        }
        ImsStackRegistry.setImsServiceState(i, true);
        AosFactory.getInstance().start(i);
        VideoConfigSpropGenerator.init(i);
    }

    public void stop(int i) {
        Log.i(this, "Stopped on slot" + i);
        ImsStackRegistry.setImsServiceState(i, false);
        if (UtFactory.getInstance().getUtInterface(i) != null) {
            UtFactory.getInstance().getUtInterface(i).close();
        }
        AosFactory.getInstance().stop(i);
        DcFactory.cleanUpDcAgents(i);
        AosFactory.getInstance().cleanup(i);
        AgentFactory.getInstance().destroyAgentsForSlot(i);
        SystemInterface.getInstance().stop(i);
        ImsTestMode.getInstance().cleanUp(i);
        VideoConfigSpropGenerator.cleanup(i);
    }

    public void startNativeEnabler(int i) {
        NativeCommands.startEnabler(i);
    }

    public void stopNativeEnabler(int i) {
        NativeCommands.stopEnabler(i);
    }

    public static void updateCarrierConfig(int i) {
        ConfigAgent configAgent = (ConfigAgent) AgentFactory.getInstance().getAgent(ConfigInterface.class, i);
        if (configAgent != null) {
            configAgent.updateCarrierConfig(MSimUtils.getSubId(i), CarrierInfo.getCarrierIdFromSim(i));
        }
    }

    public static void initUserSettings(int i) {
        Log.i(ServiceLoader.class, "initUserSettings on slot" + i);
        ImsServiceRegistry.getInstance(i).getMmTelFeatureRegistry().initUserSettings();
    }
}
