package com.example.onlinegroceriesshoppingsystem;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.onlinegroceriesshoppingsystem.Controller.AppDatabase;

public class MainActivity extends AppCompatActivity {

    private AppDatabase dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database Helper
        dbHelper = new AppDatabase(this);

        // Create or open the database
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Show a toast message indicating database creation is complete
        Toast.makeText(this, "Database creation is complete!", Toast.LENGTH_LONG).show();
    }
}
