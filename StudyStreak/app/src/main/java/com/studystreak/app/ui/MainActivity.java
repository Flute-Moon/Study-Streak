package com.studystreak.app.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.studystreak.app.R;

public class MainActivity extends AppCompatActivity {

    /**
     * Result-launcher MUST be registered before {@link #onCreate} returns,
     * which is why it sits as a field initialized via
     * {@code registerForActivityResult}. Granted/denied is handled
     * silently — if the user denies, notifications just won't fire.
     */
    private final ActivityResultLauncher<String> notifPermLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { /* no-op */ });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Restore the real (non-splash) theme before the first frame draws.
        setTheme(R.style.Theme_StudyStreak);
        super.onCreate(savedInstanceState);

        // Edge-to-edge: the aurora background flows under the status / nav bars.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
            .findFragmentById(R.id.nav_host_fragment);
        if (host == null) return;

        NavController navController = host.getNavController();
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        NavigationUI.setupWithNavController(bottomNav, navController);

        // Hide the bottom nav on screens that aren't part of the top-level tabs.
        navController.addOnDestinationChangedListener((c, dest, args) -> {
            int id = dest.getId();
            boolean topLevel = id == R.id.homeFragment
                            || id == R.id.reviewsFragment
                            || id == R.id.statsFragment;
            bottomNav.setVisibility(topLevel ? View.VISIBLE : View.GONE);
        });

        applyWindowInsets(bottomNav);

        maybeRequestPostNotifications();
    }

    /** Lift the floating bottom nav above the system gesture / nav inset. */
    private void applyWindowInsets(View bottomNav) {
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
            Insets sb = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            int baseBottom = (int) (12 * getResources().getDisplayMetrics().density);
            lp.bottomMargin = baseBottom + sb.bottom;
            v.setLayoutParams(lp);
            return insets;
        });
    }

    /** Android 13+ requires runtime permission for notifications. */
    private void maybeRequestPostNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        int state = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS);
        if (state != PackageManager.PERMISSION_GRANTED) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
