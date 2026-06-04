package com.example.androidlabs;

import android.content.Intent;

import android.os.Bundle;

import android.widget.Button;

import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class NameActivity extends AppCompatActivity {

    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_name);

        TextView textViewWelcome = findViewById(R.id.textViewWelcome);

        Button buttonThankYou = findViewById(R.id.buttonThankYou);

        Button buttonDontCallMe = findViewById(R.id.buttonDontCallMe);

        // Get name from Intent

        String name = getIntent().getStringExtra("name");

        textViewWelcome.setText("Welcome " + name + "!");

        buttonThankYou.setOnClickListener(v -> {

            setResult(1);

            finish();

        });

        buttonDontCallMe.setOnClickListener(v -> {

            setResult(0);

            finish();

        });

    }

}