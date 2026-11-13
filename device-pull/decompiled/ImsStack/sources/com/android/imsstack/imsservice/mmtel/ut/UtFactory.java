package com.android.imsstack.imsservice.mmtel.ut;

import com.android.imsstack.base.DeviceConfig;
import com.android.imsstack.enabler.ssc.SscServiceImpl;
import com.android.imsstack.imsservice.mmtel.ut.base.IUtInterface;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public final class UtFactory {
    private static final UtFactory sUtFactory = new UtFactory();
    private final IUtInterface[] mUtInterfaces;

    private UtFactory() {
        IUtInterface[] iUtInterfaceArr = new IUtInterface[DeviceConfig.getSupportedSimCount()];
        this.mUtInterfaces = iUtInterfaceArr;
        Arrays.fill(iUtInterfaceArr, (Object) null);
    }

    public static UtFactory getInstance() {
        return sUtFactory;
    }

    public IUtInterface getUtInterface(int i) {
        if (i < 0) {
            return null;
        }
        IUtInterface[] iUtInterfaceArr = this.mUtInterfaces;
        if (i >= iUtInterfaceArr.length) {
            return null;
        }
        if (iUtInterfaceArr[i] == null) {
            setUtInterfaceForSlot(i, new SscServiceImpl(i));
        }
        return this.mUtInterfaces[i];
    }

    public void releaseUtInterface(int i) {
        if (i < 0 || i >= this.mUtInterfaces.length) {
            return;
        }
        setUtInterfaceForSlot(i, null);
    }

    public void setUtInterfaceForSlot(int i, IUtInterface iUtInterface) {
        IUtInterface iUtInterface2 = this.mUtInterfaces[i];
        if (iUtInterface2 != null) {
            iUtInterface2.close();
        }
        this.mUtInterfaces[i] = iUtInterface;
    }
}
