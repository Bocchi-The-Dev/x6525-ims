package com.google.android.iwlan.epdg;

import android.net.ipsec.ike.ChildSaProposal;
import android.util.Pair;

/* JADX INFO: loaded from: classes.dex */
public class EpdgChildSaProposal extends EpdgSaProposal {
    private boolean mAddChildSessionRekeyKePayload = false;

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedAeadAlgorithm(int i, int[] iArr) {
        super.addProposedAeadAlgorithm(i, iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedDhGroups(int[] iArr) {
        super.addProposedDhGroups(iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedEncryptionAlgorithm(int i, int[] iArr) {
        super.addProposedEncryptionAlgorithm(i, iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void addProposedIntegrityAlgorithm(int[] iArr) {
        super.addProposedIntegrityAlgorithm(iArr);
    }

    @Override // com.google.android.iwlan.epdg.EpdgSaProposal
    public /* bridge */ /* synthetic */ void enableReorderingSaferProposals() {
        super.enableReorderingSaferProposals();
    }

    public void enableAddChildSessionRekeyKePayload() {
        this.mAddChildSessionRekeyKePayload = true;
    }

    public ChildSaProposal buildProposedChildSaProposal() {
        return buildProposal(false, true);
    }

    public ChildSaProposal buildProposedChildSaAeadProposal() {
        return buildProposal(true, true);
    }

    public ChildSaProposal buildSupportedChildSaProposal() {
        return buildProposal(false, false);
    }

    public ChildSaProposal buildSupportedChildSaAeadProposal() {
        return buildProposal(true, false);
    }

    private ChildSaProposal buildProposal(boolean z, boolean z2) {
        Pair[] encryptionAlgos;
        ChildSaProposal.Builder builder = new ChildSaProposal.Builder();
        if (this.mAddChildSessionRekeyKePayload) {
            for (int i : getDhGroups()) {
                builder.addDhGroup(i);
            }
        }
        if (z) {
            encryptionAlgos = z2 ? getAeadAlgos() : getSupportedAeadAlgos();
        } else {
            encryptionAlgos = z2 ? getEncryptionAlgos() : getSupportedEncryptionAlgos();
        }
        for (Pair pair : encryptionAlgos) {
            builder.addEncryptionAlgorithm(((Integer) pair.first).intValue(), ((Integer) pair.second).intValue());
        }
        if (!z) {
            for (int i2 : z2 ? getIntegrityAlgos() : getSupportedIntegrityAlgos()) {
                builder.addIntegrityAlgorithm(i2);
            }
        }
        return builder.build();
    }
}
