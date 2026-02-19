package com.example.criminalintent.ui;

import androidx.fragment.app.Fragment;

import com.example.criminalintent.ui.crime.CrimeListFragment;

public class CrimeListActivity extends SingleFragmentActivity {

    @Override
    protected Fragment createFragment() {
        return new CrimeListFragment();
    }
}
