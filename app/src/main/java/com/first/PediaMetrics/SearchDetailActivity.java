package com.first.PediaMetrics;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SearchDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_detail);

        TextView name = findViewById(R.id.detail_name);
        TextView dosage = findViewById(R.id.detail_dosage);
        TextView MediType = findViewById(R.id.detail_MediType);
        TextView MediGr = findViewById(R.id.detail_MediGr);
        TextView Manufr = findViewById(R.id.detail_Manufr);

        // Get the data passed from the intent and display it
        name.setText(getIntent().getStringExtra("name"));
        dosage.setText(getIntent().getStringExtra("dosage"));
        MediType.setText(getIntent().getStringExtra("MediType"));
        MediGr.setText(getIntent().getStringExtra("MediGr"));
        Manufr.setText(getIntent().getStringExtra("Manufr"));
    }
}
