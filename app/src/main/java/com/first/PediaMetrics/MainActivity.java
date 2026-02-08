package com.first.PediaMetrics;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;
import com.bumptech.glide.Glide;  // New import for loading GIFs
import com.google.android.gms.ads.AdError;
import com.google.android.material.navigation.NavigationView;


import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import com.google.android.gms.ads.LoadAdError;


import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.FullScreenContentCallback;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private ViewPager2 viewPager;
    private Handler sliderHandler = new Handler();
    private int[] sliderImages = {R.drawable.image111, R.drawable.image22, R.drawable.image33,R.drawable.image4};
    private ImageSliderAdapter sliderAdapter;
    private Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPager.getCurrentItem() == sliderAdapter.getItemCount() - 1) {
                viewPager.setCurrentItem(0);
            } else {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            }
            sliderHandler.postDelayed(this, 5000);
        }
    };

    private Button searchButton;  // New button for search functionality
    private ImageView searchGif;  // New ImageView for GIF

    private AdView adView;
    private InterstitialAd interstitialAd;
    private boolean isAdLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup the toolbar
        Toolbar toolbar = findViewById(R.id.tool_bar);
        setSupportActionBar(toolbar);

//      Center the title in the action bar// Hide the default title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Set the custom title
        TextView toolbarTitle = findViewById(R.id.toolbar_title);
        toolbarTitle.setText("PediaMetrics");

        // Setup DrawerLayout
        drawerLayout = findViewById(R.id.drawer_layout);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Change the drawer icon color
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));

        // Setup Navigation Drawer
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_about_us) {
                    // Open About Us Activity
                    Intent aboutIntent = new Intent(MainActivity.this, AboutUsActivity.class);
                    startActivity(aboutIntent);
                } else if (itemId == R.id.nav_rate_us) {
                    // Redirect to Play Store for rating
                    try {
                        Intent rateIntent = new Intent(Intent.ACTION_VIEW,
                                Uri.parse("market://details?id=" + getPackageName()));
                        startActivity(rateIntent);
                    } catch (android.content.ActivityNotFoundException e) {
                        Intent rateIntent = new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                        startActivity(rateIntent);
                    }
                } else if (itemId == R.id.nav_share) {
                    // Share app link
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    String shareMessage = "Check out this amazing app: https://play.google.com/store/apps/details?id=" + getPackageName();
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                    startActivity(Intent.createChooser(shareIntent, "Share via"));
                }else if (itemId == R.id.nav_feedback) {
                    // Open email app for feedback
                    Intent feedbackIntent = new Intent(Intent.ACTION_SEND);
                    feedbackIntent.setType("message/rfc822");
                    feedbackIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"pediametrics.doc@gmail.com"}); // Replace with your email
                    feedbackIntent.putExtra(Intent.EXTRA_SUBJECT, "App Feedback");
                    startActivity(Intent.createChooser(feedbackIntent, "Send Feedback"));
                }
                else if (itemId == R.id.nav_facebook) {
                    // Redirect to Facebook Page
                    Intent fbIntent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.facebook.com/profile.php?id=61567021243722&mibextid=ZbWKwL"));  // Replace with your Facebook Page URL
                    startActivity(fbIntent);
                }

                // Close navigation drawer
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }

        });

        // Setup ViewPager for Image Slider
        viewPager = findViewById(R.id.viewPager);
        sliderAdapter = new ImageSliderAdapter(this, sliderImages);
        viewPager.setAdapter(sliderAdapter);

        // Auto slide
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 5000);  // Change image every 5 seconds
            }
        });

        // New functionality for search button and GIF

        // Initialize the GIF and search button
        searchGif = findViewById(R.id.searchGif);
        searchButton = findViewById(R.id.searchButton);

        // Load GIF using Glide
        Glide.with(this).load(R.drawable.search_animation).into(searchGif);

        // Set onClickListener for search button
        searchButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });



        // Initialize the Mobile Ads SDK
        MobileAds.initialize(this, initializationStatus -> {});

        // Find the AdView
        adView = findViewById(R.id.adView);

        // Create an ad request
        AdRequest adRequest = new AdRequest.Builder().build();

        // Load the ad into AdView
        adView.loadAd(adRequest);

        //interstitial add

        // Load the interstitial ad
        loadInterstitialAd();

        // Set the click listener for the search button
        findViewById(R.id.searchButton).setOnClickListener(v -> {
            if (isAdLoaded && interstitialAd != null) {
                interstitialAd.show(this);
            } else {
                // If the ad is not loaded, go directly to the search page
                goToSearchPage();
            }
        });

    }

    // Function to load interstitial ad
    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
//        ager real interstitial add id is "ca-app-pub-4291139884087450/9694474538"  ca-app-pub-3940256099942544/1033173712
        InterstitialAd.load(this, "ca-app-pub-4291139884087450/6207573906", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(InterstitialAd ad) {
                        interstitialAd = ad;
                        isAdLoaded = true;
                        setAdCallback();
                    }

                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        interstitialAd = null;
                        isAdLoaded = false;
                    }
                });
    }

    // Function to define behavior when the ad is closed
    private void setAdCallback() {
        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                // Ad closed, redirect to search page
                goToSearchPage();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                // Ad failed to show, go directly to search page
                goToSearchPage();
            }
        });
    }

    // Function to go to the search page
    private void goToSearchPage() {
        Intent intent = new Intent(MainActivity.this, SearchActivity.class);
        startActivity(intent);
    }








    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 5000);
    }
}
