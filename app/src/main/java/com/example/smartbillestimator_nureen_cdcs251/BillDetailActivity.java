package com.example.smartbillestimator_nureen_cdcs251;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    TextView tvDetailMonth, tvDetailUnit, tvDetailTotal, tvDetailRebate, tvDetailFinal, tvEditRebateLabel;
    Spinner spinnerEditMonth;
    EditText etEditUnit;
    SeekBar seekBarEditRebate;
    Button btnUpdateBill, btnDeleteBill;

    DataHelper dbHelper;
    int billId = -1;
    int editRebatePercent = 0;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DataHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnit = findViewById(R.id.tvDetailUnit);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        tvEditRebateLabel = findViewById(R.id.tvEditRebateLabel);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnit = findViewById(R.id.etEditUnit);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerEditMonth.setAdapter(adapter);

        billId = getIntent().getIntExtra("BILL_ID", -1);
        if (billId != -1) {
            loadBillDetails(billId);
        }

        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                editRebatePercent = progress;
                tvEditRebateLabel.setText("Rebate Percentage: " + editRebatePercent + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnUpdateBill.setOnClickListener(v -> updateBillRecord());
        btnDeleteBill.setOnClickListener(v -> confirmDeleteBill());
    }

    private void loadBillDetails(int id) {
        Cursor cursor = dbHelper.getBillById(id);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DataHelper.COL_UNIT));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_TOTAL));
            int rebate = cursor.getInt(cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

            // Display all 5 required fields clearly
            tvDetailMonth.setText("Billing Month: " + month);
            tvDetailUnit.setText("Electricity Used: " + unit + " kWh");
            tvDetailTotal.setText(String.format("Total Charges: RM %.2f", total));
            tvDetailRebate.setText("Rebate Applied: " + rebate + "%");
            tvDetailFinal.setText(String.format("Final Cost: RM %.2f", finalCost));

            // Pre-fill edit fields
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }
            etEditUnit.setText(String.valueOf(unit));
            editRebatePercent = rebate;
            seekBarEditRebate.setProgress(rebate);
            tvEditRebateLabel.setText("Rebate Percentage: " + rebate + "%");
        }
        cursor.close();
    }

    private void updateBillRecord() {
        String unitStr = etEditUnit.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etEditUnit.setError("Please enter electricity units used");
            etEditUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitStr);
        if (unit < 1 || unit > 1000) {
            etEditUnit.setError("Units must be between 1 and 1000 kWh");
            etEditUnit.requestFocus();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        double totalCharges = calculateTotalCharges(unit);
        double finalCost = totalCharges - (totalCharges * (editRebatePercent / 100.0));

        boolean isUpdated = dbHelper.updateBill(billId, month, unit, totalCharges, editRebatePercent, finalCost);
        if (isUpdated) {
            Toast.makeText(this, "Bill record updated!", Toast.LENGTH_SHORT).show();
            loadBillDetails(billId); // Refresh summary card immediately
        } else {
            Toast.makeText(this, "Failed to update record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteBill() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to permanently delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean isDeleted = dbHelper.deleteBill(billId);
                    if (isDeleted) {
                        Toast.makeText(this, "Bill record deleted!", Toast.LENGTH_SHORT).show();
                        finish(); // Return to History list
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private double calculateTotalCharges(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
