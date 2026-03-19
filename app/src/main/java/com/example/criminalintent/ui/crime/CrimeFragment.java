package com.example.criminalintent.ui.crime;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.criminalintent.R;
import com.example.criminalintent.model.Crime;
import com.example.criminalintent.model.CrimeLab;

import java.util.Date;
import java.util.UUID;

public class CrimeFragment extends Fragment implements 
        DatePickerFragment.OnDateSelectedListener, 
        TimePickerFragment.OnTimeSelectedListener {

    private static final String ARG_CRIME_ID = "crime_id";
    private static final String DIALOG_DATE = "DialogDate";
    private static final String DIALOG_TIME = "DialogTime";
    private static final int REQUEST_DATE = 0;
    private static final int REQUEST_TIME = 1;

    private Crime mCrime;
    private EditText mTitleField;
    private Button mDateButton;
    private Button mTimeButton;
    private CheckBox mSolvedCheckBox;
    private TextView mStatusTextView;

    public static CrimeFragment newInstance(UUID crimeId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_CRIME_ID, crimeId);

        CrimeFragment fragment = new CrimeFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        UUID crimeId = (UUID) getArguments().getSerializable(ARG_CRIME_ID);
        mCrime = CrimeLab.get(requireContext()).getCrime(crimeId);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_crime, container, false);

        mTitleField = view.findViewById(R.id.crime_title);
        mDateButton = view.findViewById(R.id.crime_date);
        mTimeButton = view.findViewById(R.id.crime_time);
        mSolvedCheckBox = view.findViewById(R.id.crime_solved);
        mStatusTextView = view.findViewById(R.id.crime_status);

        mTitleField.setText(mCrime.getTitle());
        updateDate();
        updateTime();
        mSolvedCheckBox.setChecked(mCrime.isSolved());
        updateStatusText();

        mTitleField.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int s, int c1, int a) {}
            public void onTextChanged(CharSequence c, int s, int b, int c1) {
                mCrime.setTitle(c.toString());
            }
            public void afterTextChanged(Editable e) {}
        });

        mDateButton.setOnClickListener(v -> {
            FragmentManager manager = getParentFragmentManager();
            DatePickerFragment dialog = DatePickerFragment.newInstance(mCrime.getDate());
            dialog.setTargetFragment(CrimeFragment.this, REQUEST_DATE);
            dialog.show(manager, DIALOG_DATE);
        });

        mTimeButton.setOnClickListener(v -> {
            FragmentManager manager = getParentFragmentManager();
            TimePickerFragment dialog = TimePickerFragment.newInstance(mCrime.getDate());
            dialog.setTargetFragment(CrimeFragment.this, REQUEST_TIME);
            dialog.show(manager, DIALOG_TIME);
        });

        mSolvedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            mCrime.setSolved(isChecked);
            updateStatusText();
        });

        return view;
    }

    @Override
    public void onDateSelected(Date date) {
        mCrime.setDate(date);
        updateDate();
    }

    @Override
    public void onTimeSelected(Date date) {
        mCrime.setDate(date);
        updateTime();
    }

    private void updateDate() {
        mDateButton.setText(DateFormat.format("EEEE, MMM dd, yyyy", mCrime.getDate()));
    }

    private void updateTime() {
        mTimeButton.setText(DateFormat.format("HH:mm", mCrime.getDate()));
    }

    private void updateStatusText() {
        if (mCrime.isSolved()) {
            mStatusTextView.setText("STATUS: CASE CLOSED");
            mStatusTextView.setTextColor(ContextCompat.getColor(requireContext(), R.color.green));
        } else {
            mStatusTextView.setText("STATUS: OPEN");
            mStatusTextView.setTextColor(ContextCompat.getColor(requireContext(), R.color.red));
        }
    }
}
