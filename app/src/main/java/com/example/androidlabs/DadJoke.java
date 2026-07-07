package com.example.androidlabs;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

public class DadJoke extends BaseActivity implements com.google.android.material.navigation.NavigationView.OnNavigationItemSelectedListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dad_joke);
        setupToolbarAndDrawer(R.id.nav_dad_joke);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        return handleNavigation(item);
    }
}