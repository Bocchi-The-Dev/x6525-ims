package com.android.imsstack.test.menu;

import android.content.res.Configuration;
import android.os.Bundle;
import android.preference.PreferenceActivity;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatCallback;
import androidx.appcompat.app.AppCompatDelegate;

/* JADX INFO: loaded from: classes.dex */
public abstract class AppCompatActivity extends PreferenceActivity {
    private AppCompatDelegate mCompatDelegate;

    @Override // android.preference.PreferenceActivity
    protected boolean isValidFragment(String str) {
        return str != null;
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        AppCompatDelegate appCompatDelegateCreate = AppCompatDelegate.create(this, (AppCompatCallback) null);
        this.mCompatDelegate = appCompatDelegateCreate;
        appCompatDelegateCreate.installViewFactory();
        super.onCreate(bundle);
        this.mCompatDelegate.onCreate(bundle);
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
            supportActionBar.setDisplayShowTitleEnabled(true);
        }
    }

    @Override // android.app.Activity
    protected void onPostCreate(Bundle bundle) {
        super.onPostCreate(bundle);
        this.mCompatDelegate.onPostCreate(bundle);
    }

    @Override // android.app.Activity
    public MenuInflater getMenuInflater() {
        return this.mCompatDelegate.getMenuInflater();
    }

    @Override // android.app.Activity
    public void setContentView(int i) {
        this.mCompatDelegate.setContentView(i);
    }

    @Override // android.app.Activity
    public void setContentView(View view) {
        this.mCompatDelegate.setContentView(view);
    }

    @Override // android.app.Activity
    public void setContentView(View view, ViewGroup.LayoutParams layoutParams) {
        this.mCompatDelegate.setContentView(view, layoutParams);
    }

    @Override // android.app.Activity
    public void addContentView(View view, ViewGroup.LayoutParams layoutParams) {
        this.mCompatDelegate.addContentView(view, layoutParams);
    }

    @Override // android.app.Activity
    protected void onPostResume() {
        super.onPostResume();
        this.mCompatDelegate.onPostResume();
    }

    @Override // android.app.Activity
    protected void onTitleChanged(CharSequence charSequence, int i) {
        super.onTitleChanged(charSequence, i);
        this.mCompatDelegate.setTitle(charSequence);
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.mCompatDelegate.onConfigurationChanged(configuration);
    }

    @Override // android.preference.PreferenceActivity, android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.mCompatDelegate.onDestroy();
    }

    @Override // android.app.Activity
    public void invalidateOptionsMenu() {
        this.mCompatDelegate.invalidateOptionsMenu();
    }

    protected ActionBar getSupportActionBar() {
        return this.mCompatDelegate.getSupportActionBar();
    }
}
