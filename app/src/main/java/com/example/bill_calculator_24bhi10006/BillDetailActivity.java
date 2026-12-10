package com.example.bill_calculator_24bhi10006;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class BillDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_RECORD = "extra_bill_record";

    private BillRecord billRecord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_bill_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        billRecord = IntentCompat.getSerializableExtra(getIntent(), EXTRA_BILL_RECORD, BillRecord.class);
        if (billRecord == null) {
            Toast.makeText(this, R.string.error_bill_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnDetailBack);
        TextView tvBillNumber = findViewById(R.id.tvDetailBillNumber);
        TextView tvBillDate = findViewById(R.id.tvDetailBillDate);
        TextView tvPatientName = findViewById(R.id.tvDetailPatientName);
        TextView tvPatientAge = findViewById(R.id.tvDetailPatientAge);
        TextView tvPatientPhone = findViewById(R.id.tvDetailPatientPhone);
        TextView tvPatientDepartment = findViewById(R.id.tvDetailPatientDepartment);
        TextView tvConsultation = findViewById(R.id.tvDetailConsultation);
        TextView tvMedicine = findViewById(R.id.tvDetailMedicine);
        TextView tvLab = findViewById(R.id.tvDetailLab);
        TextView tvTotal = findViewById(R.id.tvDetailTotal);
        MaterialButton btnGeneratePdf = findViewById(R.id.btnDetailGeneratePdf);

        tvBillNumber.setText(getString(R.string.invoice_bill_number_format, billRecord.getBillNumber()));
        tvBillDate.setText(getString(R.string.invoice_bill_date_format, billRecord.getFormattedDate()));

        String notProvided = getString(R.string.patient_not_provided);
        String name = billRecord.getPatientName().trim();
        String age = billRecord.getPatientAge().trim();
        String phone = billRecord.getPatientPhone().trim();
        String department = billRecord.getPatientDepartment().trim();

        tvPatientName.setText(name.isEmpty() ? getString(R.string.patient_default_name) : name);
        tvPatientAge.setText(age.isEmpty() ? notProvided : getString(R.string.patient_age_years, age));
        tvPatientPhone.setText(phone.isEmpty() ? notProvided : phone);
        tvPatientDepartment.setText(department.isEmpty() ? notProvided : department);

        tvConsultation.setText(CurrencyFormatter.formatInr(billRecord.getConsultationFees()));
        tvMedicine.setText(CurrencyFormatter.formatInr(billRecord.getMedicineCharges()));
        tvLab.setText(CurrencyFormatter.formatInr(billRecord.getLabCharges()));
        tvTotal.setText(CurrencyFormatter.formatInr(billRecord.getTotalBill()));

        btnBack.setOnClickListener(v -> finish());
        btnGeneratePdf.setOnClickListener(v -> PdfBillGenerator.generateAndSharePdf(this, billRecord));
    }
}
