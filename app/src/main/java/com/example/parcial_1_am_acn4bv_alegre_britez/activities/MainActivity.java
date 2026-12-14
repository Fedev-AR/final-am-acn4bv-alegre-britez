package com.example.parcial_1_am_acn4bv_alegre_britez.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.fragments.FirstFragment;
import com.example.parcial_1_am_acn4bv_alegre_britez.fragments.FourthFragment;
import com.example.parcial_1_am_acn4bv_alegre_britez.fragments.SecondFragment;
import com.example.parcial_1_am_acn4bv_alegre_britez.fragments.ThirdFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        configurarNavegacion();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });
    }

    private void configurarNavegacion() {

        BottomNavigationView bottomNavigationView =
                findViewById(R.id.bottomNavigationView);

        Fragment firstFragment = new FirstFragment();
        Fragment secondFragment = new SecondFragment();
        Fragment thirdFragment = new ThirdFragment();
        Fragment fourthFragment = new FourthFragment();

        setCurrentFragment(firstFragment);

        bottomNavigationView.setOnItemSelectedListener(menuItem -> {
            int id = menuItem.getItemId();

            if (id == R.id.inicio) {
                setCurrentFragment(firstFragment);
            } else if (id == R.id.agenda) {
                setCurrentFragment(secondFragment);
            } else if (id == R.id.alumnos) {
                setCurrentFragment(thirdFragment);
            } else if (id == R.id.ingresos) {
                setCurrentFragment(fourthFragment);
            }

            return true;
        });
    }

    private void setCurrentFragment (Fragment fragment){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
}