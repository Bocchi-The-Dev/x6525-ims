package kotlin.collections;

import java.util.Collections;
import java.util.List;
import kotlin.collections.builders.ListBuilder;

/* JADX INFO: Access modifiers changed from: package-private */
/* JADX INFO: compiled from: CollectionsJVM.kt */
/* JADX INFO: loaded from: classes.dex */
public abstract class CollectionsKt__CollectionsJVMKt {
    public static List listOf(Object obj) {
        List listSingletonList = Collections.singletonList(obj);
        listSingletonList.getClass();
        return listSingletonList;
    }

    public static List createListBuilder() {
        return new ListBuilder(0, 1, null);
    }

    public static List createListBuilder(int i) {
        return new ListBuilder(i);
    }

    public static List build(List list) {
        list.getClass();
        return ((ListBuilder) list).build();
    }

    public static Object[] terminateCollectionToArray(int i, Object[] objArr) {
        objArr.getClass();
        if (i < objArr.length) {
            objArr[i] = null;
        }
        return objArr;
    }
}
