package com.android.imsstack.enabler.ssc;

import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class SscNodeListImpl implements NodeList {
    private final List mList = new ArrayList();

    public void add(Node node) {
        this.mList.add(node);
    }

    @Override // org.w3c.dom.NodeList
    public Node item(int i) {
        if (i < 0 || i >= this.mList.size()) {
            return null;
        }
        return (Node) this.mList.get(i);
    }

    @Override // org.w3c.dom.NodeList
    public int getLength() {
        return this.mList.size();
    }
}
