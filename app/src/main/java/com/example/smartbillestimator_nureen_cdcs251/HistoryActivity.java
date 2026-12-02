package com.example.smartbillestimator_nureen_cdcs251;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    DataHelper dbHelper;
    ArrayList<String> displayList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Bills History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listViewBills = findViewById(R.id.listViewBills);
        dbHelper = new DataHelper(this);
        displayList = new ArrayList<>();
        billIds = new ArrayList<>();

        // Open new page (BillDetailActivity) when an item is clicked
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedId = billIds.get(position);
            Intent intent = new Intent(HistoryActivity.this, BillDetailActivity.class);
            intent.putExtra("BILL_ID", selectedId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills(); // Automatically refresh list after editing or deleting
    }

    private void loadBills() {
        displayList.clear();
        billIds.clear();

        Cursor cursor = dbHelper.getAllBills();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved bills found yet.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DataHelper.COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

                billIds.add(id);
                displayList.add(String.format("%s  —  Final Cost: RM %.2f", month, finalCost));
            }
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewBills.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}