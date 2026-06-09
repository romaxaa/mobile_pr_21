package com.example.pz21valovmaximpr23101;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper sqlHelper;
    private SQLiteDatabase db;
    private Cursor cursor;
    private ListView philosopherList;
    private ArrayList<String> philosopherNames;
    private ArrayList<Long> philosopherIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sqlHelper = new DatabaseHelper(this);
        db = sqlHelper.getWritableDatabase();

        philosopherList = findViewById(R.id.philosopherList);
        philosopherNames = new ArrayList<>();
        philosopherIds = new ArrayList<>();

        findViewById(R.id.addButton).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserActivity.class);
            startActivity(intent);
        });

        philosopherList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, UserActivity.class);
            intent.putExtra("id", philosopherIds.get(position));
            startActivity(intent);
        });
    }

    private void loadPhilosophers() {
        philosopherNames.clear();
        philosopherIds.clear();
        cursor = db.rawQuery("SELECT " + DatabaseHelper.COLUMN_ID + ", " + DatabaseHelper.COLUMN_NAME +
                " FROM " + DatabaseHelper.TABLE, null);
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(0);
                String name = cursor.getString(1);
                philosopherIds.add(id);
                philosopherNames.add(name);
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, philosopherNames);
        philosopherList.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPhilosophers(); // обновляем список при возврате
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}