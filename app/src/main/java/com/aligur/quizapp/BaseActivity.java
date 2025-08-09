package com.aligur.quizapp;

import android.os.Bundle;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Padding will be set after setContentView in child activities
    }

    protected void applySafePadding() {
        View root = findViewById(R.id.layoutRoot);
        if (root != null) {
            int statusBarHeight = 0, navBarHeight = 0;
            int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resourceId > 0) statusBarHeight = getResources().getDimensionPixelSize(resourceId);
            int navResourceId = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (navResourceId > 0) navBarHeight = getResources().getDimensionPixelSize(navResourceId);
            int extraPadding = (int) (8 * getResources().getDisplayMetrics().density); // 8dp extra
            root.setPadding(
                root.getPaddingLeft(),
                statusBarHeight + extraPadding,
                root.getPaddingRight(),
                navBarHeight + extraPadding
            );
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
            );
        }
    }
} 