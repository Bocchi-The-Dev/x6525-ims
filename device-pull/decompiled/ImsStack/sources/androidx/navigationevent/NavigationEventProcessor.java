package androidx.navigationevent;

import androidx.appcompat.app.WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0;
import androidx.collection.MutableOrderedScatterSet;
import androidx.collection.OrderedScatterSetKt;
import java.util.Iterator;
import kotlin.collections.ArrayDeque;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.flow.FlowKt;
import kotlinx.coroutines.flow.MutableStateFlow;
import kotlinx.coroutines.flow.StateFlow;
import kotlinx.coroutines.flow.StateFlowKt;

/* JADX INFO: compiled from: NavigationEventProcessor.kt */
/* JADX INFO: loaded from: classes.dex */
public final class NavigationEventProcessor {
    private final MutableStateFlow _history;
    private final MutableStateFlow _transitionState;
    private final ArrayDeque defaultHandlers;
    private final MutableOrderedScatterSet defaultInputs;
    private boolean hasEnabledAnyHandlers;
    private boolean hasEnabledDefaultHandlers;
    private boolean hasEnabledOverlayHandlers;
    private final StateFlow history;
    private int inProgressDirection;
    private NavigationEventInput inProgressInput;
    private final ArrayDeque overlayHandlers;
    private final MutableOrderedScatterSet overlayInputs;
    private final StateFlow transitionState;
    private final MutableOrderedScatterSet unspecifiedInputs;

    public NavigationEventProcessor() {
        MutableStateFlow MutableStateFlow = StateFlowKt.MutableStateFlow(NavigationEventTransitionState.Idle.INSTANCE);
        this._transitionState = MutableStateFlow;
        this.transitionState = FlowKt.asStateFlow(MutableStateFlow);
        MutableStateFlow MutableStateFlow2 = StateFlowKt.MutableStateFlow(new NavigationEventHistory());
        this._history = MutableStateFlow2;
        this.history = FlowKt.asStateFlow(MutableStateFlow2);
        this.overlayHandlers = new ArrayDeque();
        this.defaultHandlers = new ArrayDeque();
        this.unspecifiedInputs = OrderedScatterSetKt.mutableOrderedScatterSetOf();
        this.defaultInputs = OrderedScatterSetKt.mutableOrderedScatterSetOf();
        this.overlayInputs = OrderedScatterSetKt.mutableOrderedScatterSetOf();
    }

    public final void addInput(NavigationEventDispatcher navigationEventDispatcher, NavigationEventInput navigationEventInput, int i) {
        MutableOrderedScatterSet mutableOrderedScatterSet;
        boolean z;
        navigationEventDispatcher.getClass();
        navigationEventInput.getClass();
        if (navigationEventInput.getDispatcher$navigationevent() != null) {
            StringBuilder sb = new StringBuilder("Input '");
            sb.append(navigationEventInput);
            NavigationEventDispatcher dispatcher$navigationevent = navigationEventInput.getDispatcher$navigationevent();
            sb.append("' is already added to dispatcher ");
            sb.append(dispatcher$navigationevent);
            sb.append('.');
            throw new IllegalArgumentException(sb.toString().toString());
        }
        if (i == 0) {
            mutableOrderedScatterSet = this.overlayInputs;
        } else if (i == 1) {
            mutableOrderedScatterSet = this.defaultInputs;
        } else {
            mutableOrderedScatterSet = this.unspecifiedInputs;
        }
        mutableOrderedScatterSet.plusAssign(navigationEventInput);
        navigationEventInput.setDispatcher$navigationevent(navigationEventDispatcher);
        navigationEventInput.doOnAdded$navigationevent(navigationEventDispatcher);
        navigationEventInput.doOnHistoryChanged$navigationevent((NavigationEventHistory) this.history.getValue());
        if (i == 0) {
            z = this.hasEnabledOverlayHandlers;
        } else if (i == 1) {
            z = this.hasEnabledDefaultHandlers;
        } else {
            z = this.hasEnabledAnyHandlers;
        }
        navigationEventInput.doOnHasEnabledHandlersChanged$navigationevent(z);
    }

    public final void dispatchOnStarted(NavigationEventInput navigationEventInput, int i, NavigationEvent navigationEvent) {
        navigationEventInput.getClass();
        if (this.inProgressDirection != 0) {
            return;
        }
        resolveEnabledHandler(i);
        this.inProgressDirection = i;
        this.inProgressInput = navigationEventInput;
        if (navigationEvent != null) {
            this._transitionState.setValue(new NavigationEventTransitionState.InProgress(navigationEvent, i));
        }
    }

    public final void dispatchOnProgressed(NavigationEventInput navigationEventInput, int i, NavigationEvent navigationEvent) {
        navigationEventInput.getClass();
        navigationEvent.getClass();
        if (Intrinsics.areEqual(navigationEventInput, this.inProgressInput) && i == this.inProgressDirection) {
            resolveEnabledHandler(i);
            this._transitionState.setValue(new NavigationEventTransitionState.InProgress(navigationEvent, i));
        }
    }

    public final void dispatchOnCompleted(NavigationEventInput navigationEventInput, int i, OnBackCompletedFallback onBackCompletedFallback, OnForwardCompletedFallback onForwardCompletedFallback) {
        navigationEventInput.getClass();
        if (Intrinsics.areEqual(navigationEventInput, this.inProgressInput) && i == this.inProgressDirection) {
            resolveEnabledHandler(i);
            this.inProgressDirection = 0;
            this.inProgressInput = null;
            if (i != -1) {
                if (i == 1 && onForwardCompletedFallback != null) {
                    onForwardCompletedFallback.onForwardCompletedFallback();
                }
            } else if (onBackCompletedFallback != null) {
                onBackCompletedFallback.onBackCompletedFallback();
            }
            this._transitionState.setValue(NavigationEventTransitionState.Idle.INSTANCE);
        }
    }

    public final void dispatchOnCancelled(NavigationEventInput navigationEventInput, int i) {
        navigationEventInput.getClass();
        if (Intrinsics.areEqual(navigationEventInput, this.inProgressInput) && i == this.inProgressDirection) {
            resolveEnabledHandler(i);
            this.inProgressDirection = 0;
            this.inProgressInput = null;
            this._transitionState.setValue(NavigationEventTransitionState.Idle.INSTANCE);
        }
    }

    private final NavigationEventHandler resolveEnabledHandler(int i) {
        if (i == -1) {
            Iterator<E> it = this.overlayHandlers.iterator();
            if (it.hasNext()) {
                WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it.next());
                throw null;
            }
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
            Iterator<E> it2 = this.defaultHandlers.iterator();
            if (it2.hasNext()) {
                WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it2.next());
                throw null;
            }
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
            return null;
        }
        if (i == 0) {
            Iterator<E> it3 = this.overlayHandlers.iterator();
            if (it3.hasNext()) {
                WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it3.next());
                throw null;
            }
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
            Iterator<E> it4 = this.defaultHandlers.iterator();
            if (it4.hasNext()) {
                WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it4.next());
                throw null;
            }
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
            return null;
        }
        if (i != 1) {
            throw new IllegalStateException(("Unsupported direction: '" + i + "'.").toString());
        }
        Iterator<E> it5 = this.overlayHandlers.iterator();
        if (it5.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it5.next());
            throw null;
        }
        WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
        Iterator<E> it6 = this.defaultHandlers.iterator();
        if (it6.hasNext()) {
            WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(it6.next());
            throw null;
        }
        WindowDecorActionBar$$ExternalSyntheticThrowCCEIfNotNull0.m(null);
        return null;
    }
}
