package com.android.imsstack.core.agents;

import android.content.Context;
import android.util.SparseArray;
import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.util.IndentingPrintWriter;
import com.android.imsstack.util.Log;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/* JADX INFO: loaded from: classes.dex */
public final class AgentFactory {
    private static AgentFactory sInstance;
    private volatile Map mAgents = new LinkedHashMap();
    private volatile SparseArray mAgentsForSlot;
    private DefaultSystemCallAgent mDefaultSystemCallAgent;
    private final SparseArray mSystemCallAgents;

    private AgentFactory() {
        int supportedSimCount = DeviceConfig.getSupportedSimCount();
        this.mSystemCallAgents = new SparseArray(supportedSimCount);
        this.mAgentsForSlot = new SparseArray(supportedSimCount);
        for (int i = 0; i < supportedSimCount; i++) {
            this.mSystemCallAgents.put(i, null);
            this.mAgentsForSlot.put(i, new LinkedHashMap());
        }
    }

    public static AgentFactory getInstance() {
        if (sInstance == null) {
            sInstance = new AgentFactory();
        }
        return sInstance;
    }

    public void clear() {
        this.mAgents.clear();
        this.mSystemCallAgents.clear();
        this.mAgentsForSlot.clear();
    }

    public IAgent getAgent(Class cls) {
        return (IAgent) this.mAgents.get(cls);
    }

    public void setAgent(Class cls, IAgent iAgent) {
        this.mAgents.put(cls, iAgent);
    }

    public IAgent getAgent(Class cls, int i) {
        Map map;
        if (i < 0 || i >= this.mAgentsForSlot.size() || (map = (Map) this.mAgentsForSlot.get(i)) == null) {
            return null;
        }
        return (IAgent) map.get(cls);
    }

    public void setAgent(Class cls, IAgent iAgent, int i) {
        if (i < 0) {
            return;
        }
        Map linkedHashMap = (Map) this.mAgentsForSlot.get(i);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
            this.mAgentsForSlot.put(i, linkedHashMap);
        }
        linkedHashMap.put(cls, iAgent);
    }

    public void createAgents() {
        if (this.mAgents.isEmpty()) {
            Log.i(this, "createAgents");
            if (this.mDefaultSystemCallAgent == null) {
                this.mDefaultSystemCallAgent = new DefaultSystemCallAgent();
            }
            this.mAgents.put(PreferenceInterface.class, new PreferenceAgent());
            this.mAgents.put(WakeLockInterface.class, new WakeLockAgent());
            this.mAgents.put(TimerInterface.class, new TimerAgent());
            this.mAgents.put(BatteryStateInterface.class, new BatteryStateAgent());
            this.mAgents.put(WifiInterface.class, new WifiAgent());
            this.mAgents.put(ImsTrafficInterface.class, new ImsTrafficAgent());
        }
    }

    public void initAgents(Context context) {
        Log.i(this, "initAgents");
        if (this.mDefaultSystemCallAgent == null) {
            this.mDefaultSystemCallAgent = new DefaultSystemCallAgent();
        }
        for (IAgent iAgent : this.mAgents.values()) {
            if (iAgent != null) {
                iAgent.init(context);
            }
        }
    }

    public void createAgentsForSlot(int i) {
        Map linkedHashMap = (Map) this.mAgentsForSlot.get(i);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
            this.mAgentsForSlot.put(i, linkedHashMap);
        } else if (!linkedHashMap.isEmpty()) {
            return;
        }
        Log.i(this, "createAgentsForSlot" + i);
        this.mSystemCallAgents.put(i, new SystemCallAgent(i));
        linkedHashMap.put(NativeStateInterface.class, new NativeStateAgent(i));
        linkedHashMap.put(SimInterface.class, new SimAgent(i));
        linkedHashMap.put(ConfigInterface.class, new ConfigAgent(i));
        linkedHashMap.put(PhoneStateInterface.class, new PhoneStateAgent(i));
        linkedHashMap.put(TelephonyInterface.class, new TelephonyAgent(i));
        linkedHashMap.put(LocationInterface.class, new LocationAgent(i));
        linkedHashMap.put(IpSecInterface.class, new IpSecAgent(i));
        linkedHashMap.put(SubsInfoInterface.class, new SubsInfoAgent(i));
        linkedHashMap.put(GbaInterface.class, new GbaAgent(i));
        linkedHashMap.put(ImsRadioInterface.class, new ImsRadioAgent(i));
        linkedHashMap.put(CellInfoInterface.class, new CellInfoAgent(i));
        linkedHashMap.put(EmergencyStateInterface.class, new EmergencyStateAgent(i));
    }

    public void destroyAgentsForSlot(int i) {
        Log.i(this, "destroyAgentsForSlot" + i);
        Map map = (Map) this.mAgentsForSlot.get(i);
        if (map != null) {
            for (IAgent iAgent : reverseCollection(map.values())) {
                if (iAgent != null) {
                    iAgent.cleanup();
                }
            }
        }
        SystemCallAgent systemCallAgent = (SystemCallAgent) this.mSystemCallAgents.get(i);
        if (systemCallAgent != null) {
            systemCallAgent.destroy();
        }
        this.mSystemCallAgents.put(i, null);
    }

    public void initAgentsForSlot(Context context, int i) {
        Log.i(this, "initAgentsForSlot" + i);
        if (((SystemCallAgent) this.mSystemCallAgents.get(i)) == null) {
            this.mSystemCallAgents.put(i, new SystemCallAgent(i));
        }
        Map map = (Map) this.mAgentsForSlot.get(i);
        if (map != null) {
            for (IAgent iAgent : map.values()) {
                if (iAgent != null) {
                    iAgent.init(context);
                }
            }
        }
    }

    public void dump(PrintWriter printWriter) {
        IndentingPrintWriter indentingPrintWriter = new IndentingPrintWriter(printWriter, "  ");
        indentingPrintWriter.println("Common:");
        indentingPrintWriter.increaseIndent();
        for (IAgent iAgent : this.mAgents.values()) {
            if (iAgent != null) {
                iAgent.dump(indentingPrintWriter);
            }
        }
        indentingPrintWriter.decreaseIndent();
        for (int i = 0; i < this.mAgentsForSlot.size(); i++) {
            int iKeyAt = this.mAgentsForSlot.keyAt(i);
            indentingPrintWriter.printf("Slot%d:\n", Integer.valueOf(iKeyAt));
            indentingPrintWriter.increaseIndent();
            for (IAgent iAgent2 : ((Map) this.mAgentsForSlot.get(iKeyAt)).values()) {
                if (iAgent2 != null && !(iAgent2 instanceof ConfigInterface)) {
                    iAgent2.dump(indentingPrintWriter);
                }
            }
            indentingPrintWriter.decreaseIndent();
        }
        indentingPrintWriter.println();
        indentingPrintWriter.flush();
        indentingPrintWriter.println("### Carrier Configs");
        for (int i2 = 0; i2 < this.mAgentsForSlot.size(); i2++) {
            ConfigInterface configInterface = (ConfigInterface) getAgent(ConfigInterface.class, this.mAgentsForSlot.keyAt(i2));
            if (configInterface != null) {
                configInterface.dump(indentingPrintWriter);
                indentingPrintWriter.flush();
            }
        }
        indentingPrintWriter.println();
        indentingPrintWriter.println("### System Interface");
        DefaultSystemCallAgent defaultSystemCallAgent = this.mDefaultSystemCallAgent;
        if (defaultSystemCallAgent != null) {
            defaultSystemCallAgent.dump(indentingPrintWriter);
        }
    }

    private static Collection reverseCollection(Collection collection) {
        return (Collection) collection.stream().collect(Collectors.collectingAndThen(Collectors.toList(), new Function() { // from class: com.android.imsstack.core.agents.AgentFactory$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return AgentFactory.$r8$lambda$bhEyo2XSF8uI_IuXIf63FeNrijw((List) obj);
            }
        }));
    }

    public static /* synthetic */ List $r8$lambda$bhEyo2XSF8uI_IuXIf63FeNrijw(List list) {
        Collections.reverse(list);
        return list;
    }
}
