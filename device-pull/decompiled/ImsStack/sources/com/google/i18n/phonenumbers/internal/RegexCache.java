package com.google.i18n.phonenumbers.internal;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class RegexCache {
    private LRUCache cache;

    public RegexCache(int i) {
        this.cache = new LRUCache(i);
    }

    public Pattern getPatternForRegex(String str) {
        Pattern pattern = (Pattern) this.cache.get(str);
        if (pattern != null) {
            return pattern;
        }
        Pattern patternCompile = Pattern.compile(str);
        this.cache.put(str, patternCompile);
        return patternCompile;
    }

    class LRUCache {
        private LinkedHashMap map;
        private int size;

        public LRUCache(int i) {
            this.size = i;
            this.map = new LinkedHashMap(((i * 4) / 3) + 1, 0.75f, true) { // from class: com.google.i18n.phonenumbers.internal.RegexCache.LRUCache.1
                @Override // java.util.LinkedHashMap
                protected boolean removeEldestEntry(Map.Entry entry) {
                    return size() > LRUCache.this.size;
                }
            };
        }

        public synchronized Object get(Object obj) {
            return this.map.get(obj);
        }

        public synchronized void put(Object obj, Object obj2) {
            this.map.put(obj, obj2);
        }
    }
}
