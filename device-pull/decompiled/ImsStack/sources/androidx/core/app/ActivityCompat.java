package androidx.core.app;

import android.app.Activity;
import androidx.core.content.ContextCompat;

/* JADX INFO: loaded from: classes.dex */
public abstract class ActivityCompat extends ContextCompat {
    public static void recreate(Activity activity) {
        activity.recreate();
    }
}
