package kotlin.collections;

import java.util.Map;
import kotlin.collections.builders.MapBuilder;

/* JADX INFO: Access modifiers changed from: package-private */
/* JADX INFO: compiled from: MapsJVM.kt */
/* JADX INFO: loaded from: classes.dex */
public abstract class MapsKt__MapsJVMKt extends MapsKt__MapWithDefaultKt {
    public static Map createMapBuilder(int i) {
        return new MapBuilder(i);
    }

    public static Map build(Map map) {
        map.getClass();
        return ((MapBuilder) map).build();
    }
}
