package com.example.bill_calculator_24bhi10006;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class BillHistoryActivity extends AppCompatActivity {

    private BillDatabaseHelper dbHelper;
    private ListView lvBillHistory;
    private LinearLayout layoutEmptyHistory;
    private List<BillRecord> billRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_bill_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.historyMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new BillDatabaseHelper(this);
        lvBillHistory = findViewById(R.id.lvBillHistory);
        layoutEmptyHistory = findViewById(R.id.layoutEmptyHistory);
        ImageButton btnBack = findViewById(R.id.btnHistoryBack);

        btnBack.setOnClickListener(v -> finish());

        lvBillHistory.setOnItemClickListener((parent, view, position, id) -> {
            if (billRecords != null && position >= 0 && position < billRecords.size()) {
                BillRecord selectedBill = billRecords.get(position);
                Intent intent = new Intent(BillHistoryActivity.this, BillDetailActivity.class);
                intent.putExtra(BillDetailActivity.EXTRA_BILL_RECORD, selectedBill);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        billRecords = dbHelper.getAllBills();
        if (billRecords.isEmpty()) {
            lvBillHistory.setVisibility(View.GONE);
            layoutEmptyHistory.setVisibility(View.VISIBLE);
        } else {
            layoutEmptyHistory.setVisibility(View.GONE);
            lvBillHistory.setVisibility(View.VISIBLE);
            BillHistoryAdapter adapter = new BillHistoryAdapter(this, billRecords);
            lvBillHistory.setAdapter(adapter);
        }
    }
}
