package com.android.imsstack.test.menu;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.preference.ListPreference;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.appcompat.widget.SearchView;
import com.android.imsstack.R;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SearchableListPreference extends ListPreference {
    private ArrayAdapter mAdapter;
    private ListView mListView;
    private CharSequence[] mOriginalEntries;
    private CharSequence[] mOriginalEntryValues;
    private SearchView mSearchView;

    public SearchableListPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    public SearchableListPreference(Context context) {
        super(context);
    }

    @Override // android.preference.ListPreference, android.preference.DialogPreference
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        this.mOriginalEntries = getEntries();
        this.mOriginalEntryValues = getEntryValues();
        View viewInflate = LayoutInflater.from(getContext()).inflate(R.layout.searchable_list_preference_dialog, (ViewGroup) null);
        this.mListView = (ListView) viewInflate.findViewById(android.R.id.list);
        this.mSearchView = (SearchView) viewInflate.findViewById(R.id.search_view);
        ArrayAdapter arrayAdapter = new ArrayAdapter(getContext(), android.R.layout.simple_list_item_single_choice, new ArrayList(Arrays.asList(this.mOriginalEntries)));
        this.mAdapter = arrayAdapter;
        this.mListView.setAdapter((ListAdapter) arrayAdapter);
        int iFindIndexOfValue = findIndexOfValue(getValue());
        if (iFindIndexOfValue != -1) {
            this.mListView.setItemChecked(iFindIndexOfValue, true);
            this.mListView.setSelection(iFindIndexOfValue);
        }
        this.mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.android.imsstack.test.menu.SearchableListPreference$$ExternalSyntheticLambda0
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                this.f$0.lambda$onPrepareDialogBuilder$0(adapterView, view, i, j);
            }
        });
        this.mSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.android.imsstack.test.menu.SearchableListPreference.1
            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String str) {
                return false;
            }

            @Override // androidx.appcompat.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String str) {
                SearchableListPreference.this.filterList(str);
                return true;
            }
        });
        builder.setView(viewInflate);
        builder.setPositiveButton((CharSequence) null, (DialogInterface.OnClickListener) null);
        builder.setNegativeButton((CharSequence) null, (DialogInterface.OnClickListener) null);
        builder.setTitle(getDialogTitle());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onPrepareDialogBuilder$0(AdapterView adapterView, View view, int i, long j) {
        CharSequence charSequence = (CharSequence) this.mAdapter.getItem(i);
        int i2 = 0;
        while (true) {
            CharSequence[] charSequenceArr = this.mOriginalEntries;
            if (i2 >= charSequenceArr.length) {
                break;
            }
            if (charSequenceArr[i2].toString().equals(charSequence.toString())) {
                String string = this.mOriginalEntryValues[i2].toString();
                if (!callChangeListener(string)) {
                    break;
                }
                setValue(string);
                break;
            }
            i2++;
        }
        getDialog().dismiss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void filterList(String str) {
        this.mAdapter.clear();
        if (str == null || str.isEmpty()) {
            this.mAdapter.addAll(this.mOriginalEntries);
        } else {
            String lowerCase = str.toLowerCase(Locale.US);
            ArrayList arrayList = new ArrayList();
            for (CharSequence charSequence : this.mOriginalEntries) {
                if (charSequence.toString().toLowerCase(Locale.US).contains(lowerCase)) {
                    arrayList.add(charSequence);
                }
            }
            this.mAdapter.addAll(arrayList);
        }
        this.mAdapter.notifyDataSetChanged();
    }
}
