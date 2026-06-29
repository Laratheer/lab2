package com.example.androidlabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class DetailsFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);

        Bundle args = getArguments();
        if (args != null) {
            ((TextView) view.findViewById(R.id.tvName)).setText(args.getString("name"));
            ((TextView) view.findViewById(R.id.tvHeight)).setText(args.getString("height"));
            ((TextView) view.findViewById(R.id.tvMass)).setText(args.getString("mass"));
            ((TextView) view.findViewById(R.id.tvBirthYear)).setText(args.getString("birth_year"));
            ((TextView) view.findViewById(R.id.tvEyeColor)).setText(args.getString("eye_color"));
            ((TextView) view.findViewById(R.id.tvGender)).setText(args.getString("gender"));
        }

        return view;
    }
}