package com.android.imsstack.core.config;

import android.os.PersistableBundle;
import java.io.IOException;
import java.util.Collection;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* JADX INFO: loaded from: classes.dex */
public abstract class ConfigXmlUtils {
    public static PersistableBundle readConfig(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        PersistableBundle persistableBundle = new PersistableBundle();
        String name = xmlPullParser.getName();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Document ended before ", name, " end tag");
                return null;
            }
            if (next == 2) {
                readConfig(xmlPullParser, persistableBundle);
            } else if (next == 3) {
                if (xmlPullParser.getName().equals(name)) {
                    return persistableBundle;
                }
                throw new XmlPullParserException("Expected " + name + " end tag at: " + xmlPullParser.getName());
            }
        }
    }

    public static void readConfigKeys(XmlPullParser xmlPullParser, Collection collection) throws XmlPullParserException, IOException {
        String name = xmlPullParser.getName();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Document ended before ", name, " end tag");
                return;
            }
            if (next == 2) {
                String name2 = xmlPullParser.getName();
                collection.add(xmlPullParser.getAttributeValue(null, "name"));
                int i = 1;
                while (true) {
                    int next2 = xmlPullParser.next();
                    if (next2 != 1) {
                        if (next2 == 2) {
                            if (xmlPullParser.getName().equals(name2)) {
                                i++;
                            }
                        } else if (next2 == 3 && xmlPullParser.getName().equals(name2) && (i = i - 1) == 0) {
                            break;
                        }
                    } else {
                        break;
                    }
                }
            } else if (next == 3) {
                if (xmlPullParser.getName().equals(name)) {
                    return;
                }
                throw new XmlPullParserException("Expected " + name + " end tag at: " + xmlPullParser.getName());
            }
        }
    }

    private static void readConfig(XmlPullParser xmlPullParser, PersistableBundle persistableBundle) throws XmlPullParserException, IOException {
        int next;
        String attributeValue = xmlPullParser.getAttributeValue(null, "name");
        String name = xmlPullParser.getName();
        if (name.equals("string")) {
            StringBuilder sb = new StringBuilder();
            while (true) {
                int next2 = xmlPullParser.next();
                if (next2 == 1) {
                    throw new XmlPullParserException("Unexpected end of document in <string>");
                }
                if (next2 == 3) {
                    if (xmlPullParser.getName().equals("string")) {
                        persistableBundle.putString(attributeValue, sb.toString());
                        return;
                    }
                    throw new XmlPullParserException("Unexpected end tag in <string>: " + xmlPullParser.getName());
                }
                if (next2 == 4) {
                    sb.append(xmlPullParser.getText());
                } else if (next2 == 2) {
                    throw new XmlPullParserException("Unexpected start tag in <string>: " + xmlPullParser.getName());
                }
            }
        } else {
            if (name.equals("int")) {
                persistableBundle.putInt(attributeValue, getValueInt(xmlPullParser.getAttributeValue(null, "value")));
            } else if (name.equals("long")) {
                persistableBundle.putLong(attributeValue, getValueLong(xmlPullParser.getAttributeValue(null, "value")));
            } else if (name.equals("boolean")) {
                persistableBundle.putBoolean(attributeValue, getValueBoolean(xmlPullParser.getAttributeValue(null, "value")));
            } else {
                if (name.equals("int-array")) {
                    persistableBundle.putIntArray(attributeValue, readIntArray(xmlPullParser, "int-array"));
                    return;
                }
                if (name.equals("long-array")) {
                    persistableBundle.putLongArray(attributeValue, readLongArray(xmlPullParser, "long-array"));
                    return;
                } else if (name.equals("string-array")) {
                    persistableBundle.putStringArray(attributeValue, readStringArray(xmlPullParser, "string-array"));
                    return;
                } else {
                    if (name.equals("pbundle_as_map")) {
                        persistableBundle.putPersistableBundle(attributeValue, readConfig(xmlPullParser));
                        return;
                    }
                    throw new XmlPullParserException("Unknown tag: ".concat(name));
                }
            }
            do {
                next = xmlPullParser.next();
                if (next == 1) {
                    ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Unexpected end of document in <", name, ">");
                    return;
                }
                if (next == 3) {
                    if (xmlPullParser.getName().equals(name)) {
                        return;
                    }
                    throw new XmlPullParserException("Unexpected end tag in <" + name + ">: " + xmlPullParser.getName());
                }
                if (next == 4) {
                    throw new XmlPullParserException("Unexpected text in <" + name + ">: " + xmlPullParser.getName());
                }
            } while (next != 2);
            throw new XmlPullParserException("Unexpected start tag in <" + name + ">: " + xmlPullParser.getName());
        }
    }

    private static boolean getValueBoolean(String str) throws XmlPullParserException {
        if ("true".equalsIgnoreCase(str)) {
            return true;
        }
        if ("false".equalsIgnoreCase(str)) {
            return false;
        }
        ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Invalid attribute(boolean=", str, ")");
        return false;
    }

    private static int getValueInt(String str) throws XmlPullParserException {
        try {
            return Integer.parseInt(str);
        } catch (Exception e) {
            throw new XmlPullParserException("Invalid attribute(int=" + str + "): " + e);
        }
    }

    private static long getValueLong(String str) throws XmlPullParserException {
        try {
            return Long.parseLong(str);
        } catch (Exception e) {
            throw new XmlPullParserException("Invalid attribute(long=" + str + "): " + e);
        }
    }

    private static int[] readIntArray(XmlPullParser xmlPullParser, String str) throws XmlPullParserException, IOException {
        int[] iArr = new int[getValueInt(xmlPullParser.getAttributeValue(null, "num"))];
        int i = 0;
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Document ended before ", str, " end tag");
                return null;
            }
            if (next == 2) {
                if (xmlPullParser.getName().equals("item")) {
                    iArr[i] = getValueInt(xmlPullParser.getAttributeValue(null, "value"));
                } else {
                    throw new XmlPullParserException("Expected item tag at: " + xmlPullParser.getName());
                }
            } else if (next != 3) {
                continue;
            } else {
                if (xmlPullParser.getName().equals(str)) {
                    return iArr;
                }
                if (!xmlPullParser.getName().equals("item")) {
                    throw new XmlPullParserException("Expected " + str + " end tag at: " + xmlPullParser.getName());
                }
                i++;
            }
        }
    }

    private static long[] readLongArray(XmlPullParser xmlPullParser, String str) throws XmlPullParserException, IOException {
        long[] jArr = new long[getValueInt(xmlPullParser.getAttributeValue(null, "num"))];
        int i = 0;
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Document ended before ", str, " end tag");
                return null;
            }
            if (next == 2) {
                if (xmlPullParser.getName().equals("item")) {
                    jArr[i] = getValueLong(xmlPullParser.getAttributeValue(null, "value"));
                } else {
                    throw new XmlPullParserException("Expected item tag at: " + xmlPullParser.getName());
                }
            } else if (next != 3) {
                continue;
            } else {
                if (xmlPullParser.getName().equals(str)) {
                    return jArr;
                }
                if (!xmlPullParser.getName().equals("item")) {
                    throw new XmlPullParserException("Expected " + str + " end tag at: " + xmlPullParser.getName());
                }
                i++;
            }
        }
    }

    private static String[] readStringArray(XmlPullParser xmlPullParser, String str) throws XmlPullParserException, IOException {
        String[] strArr = new String[getValueInt(xmlPullParser.getAttributeValue(null, "num"))];
        int i = 0;
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1) {
                ConfigXmlUtils$$ExternalSyntheticBUOutline0.m("Document ended before ", str, " end tag");
                return null;
            }
            if (next == 2) {
                if (xmlPullParser.getName().equals("item")) {
                    strArr[i] = xmlPullParser.getAttributeValue(null, "value");
                } else {
                    throw new XmlPullParserException("Expected item tag at: " + xmlPullParser.getName());
                }
            } else if (next != 3) {
                continue;
            } else {
                if (xmlPullParser.getName().equals(str)) {
                    return strArr;
                }
                if (!xmlPullParser.getName().equals("item")) {
                    throw new XmlPullParserException("Expected " + str + " end tag at: " + xmlPullParser.getName());
                }
                i++;
            }
        }
    }
}
