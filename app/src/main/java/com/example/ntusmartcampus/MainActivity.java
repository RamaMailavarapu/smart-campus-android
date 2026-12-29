package com.example.ntusmartcampus;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.Window;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNav;
    private Toolbar topToolbar;

    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_main);

        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.ntu_pink));

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
        }

        NotificationHelper.createNotificationChannel(this);

        notificationPermissionLauncher =
                registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                    // no-op
                });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        bottomNav = findViewById(R.id.bottomNav);
        topToolbar = findViewById(R.id.topToolbar);

        setSupportActionBar(topToolbar);
        topToolbar.setTitle("NTU Smart Campus");

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment == null) return;

        navController = navHostFragment.getNavController();

        navController.addOnDestinationChangedListener((controllerNav, destination, arguments) -> {
            int id = destination.getId();
            Menu menu = bottomNav.getMenu();

            if (id == R.id.facilitiesFragment
                    || id == R.id.facilityDetailFragment
                    || id == R.id.spaceBookingFragment
                    || id == R.id.foodFragment
                    || id == R.id.campusActivitiesFragment
                    || id == R.id.sportsFragment
                    || id == R.id.printersFragment) {
                menu.findItem(R.id.facilitiesFragment).setChecked(true);
            } else if (id == R.id.googleMapFragment) {
                menu.findItem(R.id.googleMapFragment).setChecked(true);
            } else if (id == R.id.profileFragment) {
                menu.findItem(R.id.profileFragment).setChecked(true);
            }

            topToolbar.setTitle("NTU Smart Campus");
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (navController.getCurrentDestination() == null) return false;
            int currentId = navController.getCurrentDestination().getId();

            if (itemId == R.id.facilitiesFragment &&
                    (currentId == R.id.facilitiesFragment
                            || currentId == R.id.facilityDetailFragment
                            || currentId == R.id.spaceBookingFragment
                            || currentId == R.id.foodFragment
                            || currentId == R.id.campusActivitiesFragment
                            || currentId == R.id.sportsFragment
                            || currentId == R.id.printersFragment)) {
                return true;
            }

            if (itemId == currentId) {
                return true;
            }

            NavOptions navOptions = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.facilitiesFragment, false)
                    .build();

            try {
                navController.navigate(itemId, null, navOptions);
                return true;
            } catch (Exception e) {
                return false;
            }
        });

        bottomNav.setOnItemReselectedListener(item -> {
            // no-op
        });
    }
}