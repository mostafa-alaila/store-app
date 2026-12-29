package com.example.store.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.store.R;
import com.example.store.apis.RetrofitClient;
import com.example.store.data.SessionManager;
import com.example.store.fragments.CartFragment;
import com.example.store.fragments.ProductsFragment;
import com.example.store.fragments.ProfileFragment;
import com.example.store.fragments.SettingsFragment;
import com.example.store.model.Result;
import com.example.store.model.User;
import com.example.store.util.Navigation;
import com.example.store.util.Ui;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* الشاشة الرئيسية: شريط علوي وقائمة جانبية، والمحتوى يتغير داخل container. */
public class MainActivity extends AppCompatActivity {

    private static final String STATE_PAGE = "page";

    private DrawerLayout drawer;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private int currentPage = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // الشريط العلوي داكن، فنطلب أيقونات بيضاء للساعة والبطارية
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);

        drawer = findViewById(R.id.drawer);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);
        Ui.applyInsets(findViewById(R.id.content), findViewById(R.id.appBar), findViewById(R.id.container));

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        toolbar.inflateMenu(R.menu.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            openPage(R.id.nav_cart);
            return true;
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            int id = item.getItemId();
            if (id == R.id.nav_log_out) {
                signOut();
                return false;
            }
            if (id == R.id.nav_about) {
                showAbout();
                return false;
            }
            openPage(id);
            return true;
        });

        // زر الرجوع: يغلق القائمة، ثم يرجع إلى المنتجات، ثم يخرج من التطبيق
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else if (currentPage != R.id.nav_home) {
                    openPage(R.id.nav_home);
                } else {
                    finish();
                }
            }
        });

        showUser();

        if (savedInstanceState == null) {
            openPage(R.id.nav_home);
        } else {
            // بعد تدوير الشاشة يعيد أندرويد الـ Fragment بنفسه، ونحن نعيد العنوان فقط
            markPage(savedInstanceState.getInt(STATE_PAGE, R.id.nav_home));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_PAGE, currentPage);
    }

    public void openPage(int page) {
        Fragment fragment;
        if (page == R.id.nav_favorites) {
            fragment = ProductsFragment.newInstance(true);
        } else if (page == R.id.nav_cart) {
            fragment = new CartFragment();
        } else if (page == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else if (page == R.id.nav_settings) {
            fragment = new SettingsFragment();
        } else {
            fragment = ProductsFragment.newInstance(false);
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
        markPage(page);
    }

    private void markPage(int page) {
        currentPage = page;
        navigationView.setCheckedItem(page);
        toolbar.setTitle(navigationView.getMenu().findItem(page).getTitle());
    }

    // بيانات المستخدم في رأس القائمة. تستدعيها شاشة Profile أيضاً بعد التعديل
    public void showUser() {
        User user = new SessionManager(this).getUser();
        View header = navigationView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.headerName)).setText(user.getName());
        ((TextView) header.findViewById(R.id.headerEmail)).setText(user.getEmail());
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about)
                .setMessage(R.string.about_text)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    // نلغي الرمز على السيرفر ثم نخرج، حتى لو كان الاتصال مقطوعاً
    private void signOut() {
        RetrofitClient.getApi(this).signOut().enqueue(new Callback<Result>() {
            @Override
            public void onResponse(@NonNull Call<Result> call, @NonNull Response<Result> response) {
                Navigation.signOutLocally(MainActivity.this);
            }

            @Override
            public void onFailure(@NonNull Call<Result> call, @NonNull Throwable t) {
                Navigation.signOutLocally(MainActivity.this);
            }
        });
    }
}
