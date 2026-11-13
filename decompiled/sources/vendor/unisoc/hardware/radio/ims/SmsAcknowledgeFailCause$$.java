package vendor.unisoc.hardware.radio.ims;

import java.lang.reflect.Array;
import java.util.StringJoiner;

/* JADX INFO: loaded from: /tmp/imsx/classes.dex */
public interface SmsAcknowledgeFailCause$$ {
    static String toString(int _aidl_v) {
        if (_aidl_v == 211) {
            return "MEMORY_CAPACITY_EXCEEDED";
        }
        return _aidl_v == 255 ? "UNSPECIFIED_ERROR" : Integer.toString(_aidl_v);
    }

    static String arrayToString(Object _aidl_v) {
        if (_aidl_v == null) {
            return "null";
        }
        Class<?> _aidl_cls = _aidl_v.getClass();
        if (!_aidl_cls.isArray()) {
            throw new IllegalArgumentException("not an array: " + _aidl_v);
        }
        Class<?> comp = _aidl_cls.getComponentType();
        StringJoiner _aidl_sj = new StringJoiner(", ", "[", "]");
        if (comp.isArray()) {
            for (int _aidl_i = 0; _aidl_i < Array.getLength(_aidl_v); _aidl_i++) {
                _aidl_sj.add(arrayToString(Array.get(_aidl_v, _aidl_i)));
            }
        } else {
            if (_aidl_cls != int[].class) {
                throw new IllegalArgumentException("wrong type: " + _aidl_cls);
            }
            for (int e : (int[]) _aidl_v) {
                _aidl_sj.add(toString(e));
            }
        }
        return _aidl_sj.toString();
    }
}
