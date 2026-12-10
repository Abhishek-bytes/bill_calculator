package com.example.bill_calculator_24bhi10006;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etPatientName;
    private EditText etPatientAge;
    private EditText etPatientPhone;
    private EditText etPatientDepartment;

    private EditText etConsultationFees;
    private EditText etMedicineCharges;
    private EditText etLabCharges;

    private MaterialButton btnCalculateBill;
    private MaterialButton btnReset;
    private MaterialButton btnBillHistory;
    private MaterialButton btnGeneratePdf;

    private TextView tvErrorBanner;
    private MaterialCardView cardResult;
    private TextView tvInvoiceBillNumber;
    private TextView tvInvoiceBillDate;
    private TextView tvInvoicePatientName;
    private TextView tvInvoicePatientMeta;
    private TextView tvResultConsultation;
    private TextView tvResultMedicine;
    private TextView tvResultLab;
    private TextView tvResultTotal;

    private BillDatabaseHelper dbHelper;
    private BillRecord currentBill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new BillDatabaseHelper(this);
        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        etPatientName = findViewById(R.id.etPatientName);
        etPatientAge = findViewById(R.id.etPatientAge);
        etPatientPhone = findViewById(R.id.etPatientPhone);
        etPatientDepartment = findViewById(R.id.etPatientDepartment);

        etConsultationFees = findViewById(R.id.etConsultationFees);
        etMedicineCharges = findViewById(R.id.etMedicineCharges);
        etLabCharges = findViewById(R.id.etLabCharges);

        btnCalculateBill = findViewById(R.id.btnCalculateBill);
        btnReset = findViewById(R.id.btnReset);
        btnBillHistory = findViewById(R.id.btnBillHistory);
        btnGeneratePdf = findViewById(R.id.btnGeneratePdf);

        tvErrorBanner = findViewById(R.id.tvErrorBanner);
        cardResult = findViewById(R.id.cardResult);
        tvInvoiceBillNumber = findViewById(R.id.tvInvoiceBillNumber);
        tvInvoiceBillDate = findViewById(R.id.tvInvoiceBillDate);
        tvInvoicePatientName = findViewById(R.id.tvInvoicePatientName);
        tvInvoicePatientMeta = findViewById(R.id.tvInvoicePatientMeta);
        tvResultConsultation = findViewById(R.id.tvResultConsultation);
        tvResultMedicine = findViewById(R.id.tvResultMedicine);
        tvResultLab = findViewById(R.id.tvResultLab);
        tvResultTotal = findViewById(R.id.tvResultTotal);
    }

    private void setupListeners() {
        btnCalculateBill.setOnClickListener(v -> calculateBill());

        btnReset.setOnClickListener(v -> resetCalculator());

        btnBillHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BillHistoryActivity.class);
            startActivity(intent);
        });

        btnGeneratePdf.setOnClickListener(v -> PdfBillGenerator.generateAndSharePdf(this, currentBill));

        attachInputWatcher(etPatientName);
        attachInputWatcher(etPatientAge);
        attachInputWatcher(etPatientPhone);
        attachInputWatcher(etPatientDepartment);
        attachInputWatcher(etConsultationFees);
        attachInputWatcher(etMedicineCharges);
        attachInputWatcher(etLabCharges);
    }

    private void attachInputWatcher(final EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                editText.setError(null);
                tvErrorBanner.setVisibility(View.GONE);
                clearResult();
            }
        });
    }

    private void calculateBill() {
        clearAllErrors();

        boolean patientValid = validatePatientDetails();

        Double consultationFees = parseAndValidateCharge(
                etConsultationFees,
                getString(R.string.error_empty_consultation),
                getString(R.string.error_negative_consultation),
                getString(R.string.error_invalid_consultation)
        );

        Double medicineCharges = parseAndValidateCharge(
                etMedicineCharges,
                getString(R.string.error_empty_medicine),
                getString(R.string.error_negative_medicine),
                getString(R.string.error_invalid_medicine)
        );

        Double labCharges = parseAndValidateCharge(
                etLabCharges,
                getString(R.string.error_empty_lab),
                getString(R.string.error_negative_lab),
                getString(R.string.error_invalid_lab)
        );

        if (!patientValid || consultationFees == null || medicineCharges == null || labCharges == null) {
            clearResult();
            tvErrorBanner.setText(getString(R.string.error_fix_inputs));
            tvErrorBanner.setVisibility(View.VISIBLE);
            focusFirstInvalidField();
            return;
        }

        String patientName = etPatientName.getText().toString().trim();
        String patientAge = etPatientAge.getText().toString().trim();
        String patientPhone = etPatientPhone.getText().toString().trim();
        String patientDepartment = etPatientDepartment.getText().toString().trim();

        double totalBill = consultationFees + medicineCharges + labCharges;

        BillRecord bill = BillRecord.createNew(
                patientName,
                patientAge,
                patientPhone,
                patientDepartment,
                consultationFees,
                medicineCharges,
                labCharges,
                totalBill
        );
        dbHelper.insertBill(bill);
        currentBill = bill;

        tvInvoiceBillNumber.setText(getString(R.string.invoice_bill_number_format, bill.getBillNumber()));
        tvInvoiceBillDate.setText(getString(R.string.invoice_bill_date_format, bill.getFormattedDate()));
        tvInvoicePatientName.setText(getString(R.string.summary_patient_name_label) + " " + patientName);

        String metaSummary = buildPatientMetaSummary(patientAge, patientPhone, patientDepartment);
        if (metaSummary.isEmpty()) {
            tvInvoicePatientMeta.setVisibility(View.GONE);
        } else {
            tvInvoicePatientMeta.setText(metaSummary);
            tvInvoicePatientMeta.setVisibility(View.VISIBLE);
        }

        tvResultConsultation.setText(CurrencyFormatter.formatInr(consultationFees));
        tvResultMedicine.setText(CurrencyFormatter.formatInr(medicineCharges));
        tvResultLab.setText(CurrencyFormatter.formatInr(labCharges));
        tvResultTotal.setText(CurrencyFormatter.formatInr(totalBill));

        cardResult.setVisibility(View.VISIBLE);
        hideKeyboard();
    }

    private boolean validatePatientDetails() {
        boolean isValid = true;

        String patientName = etPatientName.getText().toString().trim();
        if (patientName.isEmpty()) {
            etPatientName.setError(getString(R.string.error_empty_patient_name));
            isValid = false;
        }

        String ageText = etPatientAge.getText().toString().trim();
        if (!ageText.isEmpty()) {
            try {
                int age = Integer.parseInt(ageText);
                if (age < 1 || age > 150) {
                    etPatientAge.setError(getString(R.string.error_invalid_patient_age));
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etPatientAge.setError(getString(R.string.error_invalid_patient_age));
                isValid = false;
            }
        }

        String phoneText = etPatientPhone.getText().toString().trim();
        if (!phoneText.isEmpty()) {
            String digitsOnly = phoneText.replaceAll("[^0-9]", "");
            if (digitsOnly.length() < 10 || digitsOnly.length() > 15) {
                etPatientPhone.setError(getString(R.string.error_invalid_patient_phone));
                isValid = false;
            }
        }

        return isValid;
    }

    private String buildPatientMetaSummary(String age, String phone, String department) {
        List<String> parts = new ArrayList<>();
        if (!age.isEmpty()) {
            parts.add("Age: " + getString(R.string.patient_age_years, age));
        }
        if (!phone.isEmpty()) {
            parts.add("Contact: " + phone);
        }
        if (!department.isEmpty()) {
            parts.add("Dept: " + department);
        }
        return android.text.TextUtils.join("  •  ", parts);
    }

    private Double parseAndValidateCharge(
            EditText field,
            String emptyError,
            String negativeError,
            String invalidError
    ) {
        String rawInput = field.getText().toString().trim();

        if (rawInput.isEmpty()) {
            field.setError(emptyError);
            return null;
        }

        try {
            double value = Double.parseDouble(rawInput);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                field.setError(invalidError);
                return null;
            }
            if (value < 0) {
                field.setError(negativeError);
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            field.setError(invalidError);
            return null;
        }
    }

    private void resetCalculator() {
        etPatientName.setText("");
        etPatientAge.setText("");
        etPatientPhone.setText("");
        etPatientDepartment.setText("");
        etConsultationFees.setText("");
        etMedicineCharges.setText("");
        etLabCharges.setText("");

        clearAllErrors();
        clearResult();

        etPatientName.clearFocus();
        etPatientAge.clearFocus();
        etPatientPhone.clearFocus();
        etPatientDepartment.clearFocus();
        etConsultationFees.clearFocus();
        etMedicineCharges.clearFocus();
        etLabCharges.clearFocus();
        hideKeyboard();
    }

    private void clearAllErrors() {
        etPatientName.setError(null);
        etPatientAge.setError(null);
        etPatientPhone.setError(null);
        etPatientDepartment.setError(null);
        etConsultationFees.setError(null);
        etMedicineCharges.setError(null);
        etLabCharges.setError(null);
        tvErrorBanner.setVisibility(View.GONE);
    }

    private void clearResult() {
        currentBill = null;
        tvInvoiceBillNumber.setText("");
        tvInvoiceBillDate.setText("");
        tvInvoicePatientName.setText("");
        tvInvoicePatientMeta.setText("");
        tvInvoicePatientMeta.setVisibility(View.GONE);
        tvResultConsultation.setText("");
        tvResultMedicine.setText("");
        tvResultLab.setText("");
        tvResultTotal.setText("");
        cardResult.setVisibility(View.GONE);
    }

    private void focusFirstInvalidField() {
        EditText[] fields = {
                etPatientName,
                etPatientAge,
                etPatientPhone,
                etConsultationFees,
                etMedicineCharges,
                etLabCharges
        };
        for (EditText field : fields) {
            if (field.getError() != null) {
                field.requestFocus();
                return;
            }
        }
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }
}
