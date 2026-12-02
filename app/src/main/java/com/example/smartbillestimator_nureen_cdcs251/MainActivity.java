package com.example.smartbillestimator_nureen_cdcs251;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekBarRebate;
    TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnViewHistory, btnAbout;

    DataHelper dbHelper;
    int rebatePercent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        // Bind UI components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Populate Month Spinner
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        // Update rebate percentage text when SeekBar moves
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                tvRebateLabel.setText("Rebate Percentage: " + rebatePercent + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Calculate & Save button listener
        btnCalculate.setOnClickListener(v -> calculateAndSaveBill());

        // Navigate to Saved Bills History
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // Navigate to About Page
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateAndSaveBill() {
        String unitStr = etUnit.getText().toString().trim();

        // Validate empty input
        if (unitStr.isEmpty()) {
            etUnit.setError("Please enter electricity units used");
            etUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitStr);

        // Validate unit range (1 - 1000 kWh)
        if (unit < 1 || unit > 1000) {
            etUnit.setError("Units must be between 1 and 1000 kWh");
            etUnit.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = calculateTotalCharges(unit);
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));

        // Display formatted results on the same screen
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost (After Rebate): RM %.2f", finalCost));

        // Save record into SQLite database
        boolean isInserted = dbHelper.insertBill(month, unit, totalCharges, rebatePercent, finalCost);
        if (isInserted) {
            Toast.makeText(this, "Bill calculated and saved for " + month + "!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill record.", Toast.LENGTH_SHORT).show();
        }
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
}