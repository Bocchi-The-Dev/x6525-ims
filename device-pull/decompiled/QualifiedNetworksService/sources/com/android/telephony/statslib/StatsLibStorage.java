package com.android.telephony.statslib;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
class StatsLibStorage {
    private static final String LOG_TAG = "StatsLibStorage";
    private static final String STORAGE_FILE = StatsLibStorage.class.getSimpleName().concat("_persist_ID.pb");
    private final Context mContext;
    private final Handler mHandler;
    private final ConcurrentHashMap mPulled;
    private final ConcurrentHashMap mPushed;

    StatsLibStorage(Context context) {
        this.mContext = context;
        this.mPushed = new ConcurrentHashMap();
        this.mPulled = new ConcurrentHashMap();
        HandlerThread handlerThread = new HandlerThread("StatsLibStorage");
        handlerThread.start();
        this.mHandler = new Handler(handlerThread.getLooper());
        log("created StatsLibStorage.");
    }

    protected StatsLibStorage(Context context, ConcurrentHashMap concurrentHashMap, ConcurrentHashMap concurrentHashMap2, Handler handler) {
        this.mContext = context;
        this.mPushed = concurrentHashMap;
        this.mPulled = concurrentHashMap2;
        this.mHandler = handler;
        log("created StatsLibStorage for testing");
    }

    private void log(String str) {
        Log.d(LOG_TAG, str);
    }

    private void loge(String str) {
        Log.e(LOG_TAG, str);
    }

    private void logt(String str) {
        Log.d(LOG_TAG, str);
    }

    void init(int i) {
        List list = (List) this.mPushed.get(Integer.valueOf(i));
        if (list != null) {
            list.clear();
        }
        ConcurrentHashMap concurrentHashMap = (ConcurrentHashMap) this.mPulled.get(Integer.valueOf(i));
        if (concurrentHashMap != null) {
            concurrentHashMap.clear();
        }
    }

    void appendPushedAtoms(AtomsPushed atomsPushed) {
        ((List) this.mPushed.computeIfAbsent(Integer.valueOf(atomsPushed.getStatsId()), new Function() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda1
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return StatsLibStorage.$r8$lambda$_IyqmtfDeszogLFdKMhbTj7QYvY((Integer) obj);
            }
        })).add(atomsPushed.copy());
        logt("appendPushedAtoms, AtomsPushed:" + atomsPushed);
    }

    public static /* synthetic */ List $r8$lambda$_IyqmtfDeszogLFdKMhbTj7QYvY(Integer num) {
        return new ArrayList();
    }

    void appendPulledAtoms(AtomsPulled atomsPulled) {
        ConcurrentHashMap concurrentHashMap = (ConcurrentHashMap) this.mPulled.computeIfAbsent(Integer.valueOf(atomsPulled.getStatsId()), new Function() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda3
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return StatsLibStorage.$r8$lambda$sYEtRnuJoc_MB3V4jVO62QrXiY8((Integer) obj);
            }
        });
        AtomsPulled atomsPulled2 = (AtomsPulled) concurrentHashMap.get(atomsPulled.getDimension());
        if (atomsPulled2 == null) {
            concurrentHashMap.put(atomsPulled.getDimension(), atomsPulled.copy());
            logt("appendPulledAtoms, AtomsPulled:" + atomsPulled);
        } else {
            atomsPulled2.accumulate(atomsPulled);
            logt("appendPulledAtoms, alreadyExistPulled:" + atomsPulled2);
        }
        if (isSerializable(atomsPulled)) {
            saveToFile(atomsPulled.getStatsId());
        }
    }

    public static /* synthetic */ ConcurrentHashMap $r8$lambda$sYEtRnuJoc_MB3V4jVO62QrXiY8(Integer num) {
        return new ConcurrentHashMap();
    }

    AtomsPulled[] popPulledAtoms(int i) {
        ConcurrentHashMap concurrentHashMap = (ConcurrentHashMap) this.mPulled.get(Integer.valueOf(i));
        if (concurrentHashMap == null) {
            return null;
        }
        AtomsPulled[] atomsPulledArr = (AtomsPulled[]) concurrentHashMap.values().toArray(new AtomsPulled[0]);
        logt("popPulledAtoms, atoms:" + concurrentHashMap);
        concurrentHashMap.clear();
        saveToFile(i);
        return atomsPulledArr;
    }

    void saveToFile(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() throws Throwable {
                this.f$0.lambda$saveToFile$3(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:52:0x00c2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:60:0x00ac A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:75:? A[SYNTHETIC] */
    /* JADX INFO: renamed from: saveToFileImmediately, reason: merged with bridge method [inline-methods] */
    public void lambda$saveToFile$3(int i) throws Throwable {
        ObjectOutputStream objectOutputStream;
        StringBuilder sb;
        List serializablePulledAtoms = getSerializablePulledAtoms(i);
        FileOutputStream fileOutputStream = null;
        try {
            String fileName = getFileName(i);
            FileOutputStream fileOutputStreamOpenFileOutput = this.mContext.openFileOutput(fileName, 0);
            try {
                objectOutputStream = new ObjectOutputStream(fileOutputStreamOpenFileOutput);
                try {
                    objectOutputStream.writeObject(serializablePulledAtoms);
                    objectOutputStream.flush();
                    logt("saveToFileImmediately, " + fileName + " saved, toFileList:" + serializablePulledAtoms);
                    if (fileOutputStreamOpenFileOutput != null) {
                        try {
                            fileOutputStreamOpenFileOutput.close();
                        } catch (IOException e) {
                            loge("exception in saveToFile filestream close, e:" + e);
                        }
                    }
                    try {
                        objectOutputStream.close();
                    } catch (IOException e2) {
                        e = e2;
                        sb = new StringBuilder("exception in saveToFile object stream close, e:");
                        sb.append(e);
                        loge(sb.toString());
                    }
                } catch (IOException e3) {
                    e = e3;
                    fileOutputStream = fileOutputStreamOpenFileOutput;
                    try {
                        loge("cannot save atoms, e:" + e);
                        if (fileOutputStream != null) {
                            try {
                                fileOutputStream.close();
                            } catch (IOException e4) {
                                loge("exception in saveToFile filestream close, e:" + e4);
                            }
                        }
                        if (objectOutputStream != null) {
                            try {
                                objectOutputStream.close();
                            } catch (IOException e5) {
                                e = e5;
                                sb = new StringBuilder("exception in saveToFile object stream close, e:");
                                sb.append(e);
                                loge(sb.toString());
                            }
                        }
                    } catch (Throwable th) {
                        th = th;
                        if (fileOutputStream != null) {
                            try {
                                fileOutputStream.close();
                            } catch (IOException e6) {
                                loge("exception in saveToFile filestream close, e:" + e6);
                            }
                        }
                        if (objectOutputStream != null) {
                            try {
                                objectOutputStream.close();
                                throw th;
                            } catch (IOException e7) {
                                loge("exception in saveToFile object stream close, e:" + e7);
                                throw th;
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                    fileOutputStream = fileOutputStreamOpenFileOutput;
                    if (fileOutputStream != null) {
                        fileOutputStream.close();
                    }
                    if (objectOutputStream != null) {
                        objectOutputStream.close();
                        throw th;
                    }
                    throw th;
                }
            } catch (IOException e8) {
                e = e8;
                objectOutputStream = null;
            } catch (Throwable th3) {
                th = th3;
                objectOutputStream = null;
            }
        } catch (IOException e9) {
            e = e9;
            objectOutputStream = null;
        } catch (Throwable th4) {
            th = th4;
            objectOutputStream = null;
        }
    }

    private boolean isSerializable(AtomsPulled atomsPulled) {
        return atomsPulled instanceof Serializable;
    }

    private String getFileName(int i) {
        return STORAGE_FILE.replace("ID", Integer.toString(i));
    }

    private List getSerializablePulledAtoms(int i) {
        ConcurrentHashMap concurrentHashMap = (ConcurrentHashMap) this.mPulled.computeIfAbsent(Integer.valueOf(i), new Function() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return StatsLibStorage.$r8$lambda$gSPm7HdT3tXDqwJUrfeeSt67gso((Integer) obj);
            }
        });
        ArrayList arrayList = new ArrayList();
        for (AtomsPulled atomsPulled : concurrentHashMap.values()) {
            if (isSerializable(atomsPulled)) {
                arrayList.add(atomsPulled);
            }
        }
        return arrayList;
    }

    public static /* synthetic */ ConcurrentHashMap $r8$lambda$gSPm7HdT3tXDqwJUrfeeSt67gso(Integer num) {
        return new ConcurrentHashMap();
    }

    private void setSerializablePulledAtoms(int i, List list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        ConcurrentHashMap concurrentHashMap = (ConcurrentHashMap) this.mPulled.computeIfAbsent(Integer.valueOf(i), new Function() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda5
            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return StatsLibStorage.$r8$lambda$rrSJbS0VL14r0iGFSSIILwSUrLA((Integer) obj);
            }
        });
        Iterator it = list.iterator();
        while (it.hasNext()) {
            AtomsPulled atomsPulled = (AtomsPulled) it.next();
            AtomsPulled atomsPulled2 = (AtomsPulled) concurrentHashMap.get(atomsPulled.getDimension());
            if (atomsPulled2 == null) {
                concurrentHashMap.put(atomsPulled.getDimension(), atomsPulled.copy());
            } else {
                atomsPulled2.accumulate(atomsPulled);
            }
        }
    }

    public static /* synthetic */ ConcurrentHashMap $r8$lambda$rrSJbS0VL14r0iGFSSIILwSUrLA(Integer num) {
        return new ConcurrentHashMap();
    }

    void loadFromFile(final int i) {
        this.mHandler.post(new Runnable() { // from class: com.android.telephony.statslib.StatsLibStorage$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() throws Throwable {
                this.f$0.lambda$loadFromFile$6(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: loadFromFileImmediately, reason: merged with bridge method [inline-methods] */
    public void lambda$loadFromFile$6(int i) throws Throwable {
        ObjectInputStream objectInputStream;
        StringBuilder sb;
        FileInputStream fileInputStream = null;
        try {
            try {
                String fileName = getFileName(i);
                FileInputStream fileInputStreamOpenFileInput = this.mContext.openFileInput(fileName);
                try {
                    objectInputStream = new ObjectInputStream(fileInputStreamOpenFileInput);
                    try {
                        ArrayList arrayList = (ArrayList) objectInputStream.readObject();
                        logt("loadFromFile, " + fileName + " loaded, fromFileList:" + arrayList);
                        setSerializablePulledAtoms(i, arrayList);
                        if (fileInputStreamOpenFileInput != null) {
                            try {
                                fileInputStreamOpenFileInput.close();
                            } catch (IOException e) {
                                loge("exception in loadFromFile filestream close, e:" + e);
                            }
                        }
                        try {
                            objectInputStream.close();
                        } catch (IOException e2) {
                            e = e2;
                            sb = new StringBuilder("exception in loadFromFile object stream close, e:");
                            sb.append(e);
                            loge(sb.toString());
                        }
                    } catch (IOException e3) {
                        e = e3;
                        fileInputStream = fileInputStreamOpenFileInput;
                        loge("IOException cannot load atoms, e:" + e);
                        if (fileInputStream != null) {
                            try {
                                fileInputStream.close();
                            } catch (IOException e4) {
                                loge("exception in loadFromFile filestream close, e:" + e4);
                            }
                        }
                        if (objectInputStream != null) {
                            try {
                                objectInputStream.close();
                            } catch (IOException e5) {
                                e = e5;
                                sb = new StringBuilder("exception in loadFromFile object stream close, e:");
                                sb.append(e);
                                loge(sb.toString());
                            }
                        }
                    } catch (ClassNotFoundException e6) {
                        e = e6;
                        fileInputStream = fileInputStreamOpenFileInput;
                        loge("ClassNotFoundException cannot load atoms, e:" + e);
                        if (fileInputStream != null) {
                            try {
                                fileInputStream.close();
                            } catch (IOException e7) {
                                loge("exception in loadFromFile filestream close, e:" + e7);
                            }
                        }
                        if (objectInputStream != null) {
                            try {
                                objectInputStream.close();
                            } catch (IOException e8) {
                                e = e8;
                                sb = new StringBuilder("exception in loadFromFile object stream close, e:");
                                sb.append(e);
                                loge(sb.toString());
                            }
                        }
                    } catch (Throwable th) {
                        th = th;
                        fileInputStream = fileInputStreamOpenFileInput;
                        if (fileInputStream != null) {
                            try {
                                fileInputStream.close();
                            } catch (IOException e9) {
                                loge("exception in loadFromFile filestream close, e:" + e9);
                            }
                        }
                        if (objectInputStream == null) {
                            throw th;
                        }
                        try {
                            objectInputStream.close();
                            throw th;
                        } catch (IOException e10) {
                            loge("exception in loadFromFile object stream close, e:" + e10);
                            throw th;
                        }
                    }
                } catch (IOException e11) {
                    e = e11;
                    objectInputStream = null;
                } catch (ClassNotFoundException e12) {
                    e = e12;
                    objectInputStream = null;
                } catch (Throwable th2) {
                    th = th2;
                    objectInputStream = null;
                }
            } catch (Throwable th3) {
                th = th3;
            }
        } catch (IOException e13) {
            e = e13;
            objectInputStream = null;
        } catch (ClassNotFoundException e14) {
            e = e14;
            objectInputStream = null;
        } catch (Throwable th4) {
            th = th4;
            objectInputStream = null;
        }
    }
}
