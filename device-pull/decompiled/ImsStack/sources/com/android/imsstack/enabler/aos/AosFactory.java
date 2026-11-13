package com.android.imsstack.enabler.aos;

import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.base.ImsPrivateProperties;
import com.android.imsstack.enabler.aos.service.AosService;
import com.android.imsstack.util.ImsLog;
import com.android.imsstack.util.IndentingPrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* JADX INFO: loaded from: classes.dex */
public class AosFactory {
    private static volatile AosFactory sFactory;
    private final Map mAosServices = new ConcurrentHashMap(DeviceConfig.getSupportedSimCount());
    private final Map mAosSettingServices = new ConcurrentHashMap(DeviceConfig.getSupportedSimCount());
    private final Map mAosDebugs = new ConcurrentHashMap(DeviceConfig.getSupportedSimCount());
    private final Map mAosTelephonyCallbackTrackers = new ConcurrentHashMap(DeviceConfig.getSupportedSimCount());

    private AosFactory() {
    }

    public static AosFactory getInstance() {
        if (sFactory == null) {
            synchronized (AosFactory.class) {
                try {
                    if (sFactory == null) {
                        sFactory = new AosFactory();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sFactory;
    }

    public void init(int i) {
        ImsLog.d(i, "");
        AosService aosService = new AosService();
        aosService.init(i);
        this.mAosServices.put(Integer.valueOf(i), aosService);
        AosSettingService aosSettingService = new AosSettingService(i);
        aosSettingService.init();
        this.mAosSettingServices.put(Integer.valueOf(i), aosSettingService);
        if (isDebugScreenEnabled(i)) {
            AosDebug aosDebug = new AosDebug(i);
            aosDebug.init();
            this.mAosDebugs.put(Integer.valueOf(i), aosDebug);
        }
        AosTelephonyCallbackTracker aosTelephonyCallbackTracker = new AosTelephonyCallbackTracker(i);
        aosTelephonyCallbackTracker.init();
        this.mAosTelephonyCallbackTrackers.put(Integer.valueOf(i), aosTelephonyCallbackTracker);
    }

    public void cleanup(int i) {
        ImsLog.d(i, "");
        AosTelephonyCallbackTracker aosTelephonyCallbackTracker = (AosTelephonyCallbackTracker) this.mAosTelephonyCallbackTrackers.remove(Integer.valueOf(i));
        if (aosTelephonyCallbackTracker != null) {
            aosTelephonyCallbackTracker.cleanup();
        }
        AosDebug aosDebug = (AosDebug) this.mAosDebugs.remove(Integer.valueOf(i));
        if (aosDebug != null) {
            aosDebug.cleanup();
        }
        AosSettingService aosSettingService = (AosSettingService) this.mAosSettingServices.remove(Integer.valueOf(i));
        if (aosSettingService != null) {
            aosSettingService.cleanup();
        }
        AosService aosService = (AosService) this.mAosServices.remove(Integer.valueOf(i));
        if (aosService != null) {
            aosService.cleanup();
        }
    }

    public void start(int i) {
        AosService aosService = (AosService) this.mAosServices.get(Integer.valueOf(i));
        if (aosService == null) {
            throw new IllegalStateException("AosService not found for slotId: " + i);
        }
        aosService.start();
    }

    public void stop(int i) {
        AosService aosService = (AosService) this.mAosServices.get(Integer.valueOf(i));
        if (aosService != null) {
            aosService.stop();
        } else {
            ImsLog.d(i, "AosService not found, cannot stop.");
        }
    }

    public IAosRegistration getAosRegistration(int i) {
        return (IAosRegistration) this.mAosServices.get(Integer.valueOf(i));
    }

    public IAosInfo getAosInfo(int i) {
        return (IAosInfo) this.mAosServices.get(Integer.valueOf(i));
    }

    public IAosDebug getAosDebug(int i) {
        return (IAosDebug) this.mAosDebugs.get(Integer.valueOf(i));
    }

    private static boolean isDebugScreenEnabled(int i) {
        return ImsPrivateProperties.Persistent.getBoolean("test_debug_screen_enabled", false, i);
    }

    public void replaceService(int i, AosService aosService) {
        Map map = this.mAosServices;
        if (aosService != null) {
            map.put(Integer.valueOf(i), aosService);
        } else {
            map.remove(Integer.valueOf(i));
        }
    }

    public void replaceSettingService(int i, AosSettingService aosSettingService) {
        Map map = this.mAosSettingServices;
        if (aosSettingService != null) {
            map.put(Integer.valueOf(i), aosSettingService);
        } else {
            map.remove(Integer.valueOf(i));
        }
    }

    public void replaceDebug(int i, AosDebug aosDebug) {
        Map map = this.mAosDebugs;
        if (aosDebug != null) {
            map.put(Integer.valueOf(i), aosDebug);
        } else {
            map.remove(Integer.valueOf(i));
        }
    }

    public void dump(int i, IndentingPrintWriter indentingPrintWriter) {
        indentingPrintWriter.println("Aos:");
        indentingPrintWriter.increaseIndent();
        AosService aosService = (AosService) this.mAosServices.get(Integer.valueOf(i));
        if (aosService != null) {
            aosService.dump(indentingPrintWriter);
        }
        indentingPrintWriter.decreaseIndent();
    }
}
