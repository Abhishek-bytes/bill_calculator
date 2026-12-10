package com.example.bill_calculator_24bhi10006;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class BillRecord implements Serializable {

    private static final long serialVersionUID = 2L;
    private static final AtomicInteger SEQUENCE = new AtomicInteger(100);

    private long id;
    private final String billNumber;
    private final long createdAtMillis;
    private final String formattedDate;
    private final String patientName;
    private final String patientAge;
    private final String patientPhone;
    private final String patientDepartment;
    private final double consultationFees;
    private final double medicineCharges;
    private final double labCharges;
    private final double totalBill;

    public BillRecord(
            long id,
            String billNumber,
            long createdAtMillis,
            String formattedDate,
            String patientName,
            String patientAge,
            String patientPhone,
            String patientDepartment,
            double consultationFees,
            double medicineCharges,
            double labCharges,
            double totalBill
    ) {
        this.id = id;
        this.billNumber = billNumber;
        this.createdAtMillis = createdAtMillis;
        this.formattedDate = formattedDate;
        this.patientName = patientName != null ? patientName : "";
        this.patientAge = patientAge != null ? patientAge : "";
        this.patientPhone = patientPhone != null ? patientPhone : "";
        this.patientDepartment = patientDepartment != null ? patientDepartment : "";
        this.consultationFees = consultationFees;
        this.medicineCharges = medicineCharges;
        this.labCharges = labCharges;
        this.totalBill = totalBill;
    }

    public static BillRecord createNew(
            String patientName,
            String patientAge,
            String patientPhone,
            String patientDepartment,
            double consultationFees,
            double medicineCharges,
            double labCharges,
            double totalBill
    ) {
        long now = System.currentTimeMillis();
        Date currentDate = new Date(now);
        String timestampPart = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(currentDate);
        int suffix = SEQUENCE.getAndIncrement();
        if (suffix > 999) {
            SEQUENCE.set(100);
        }
        String billNo = "HBC-" + timestampPart + "-" + suffix;
        String dateText = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(currentDate);

        return new BillRecord(
                0L,
                billNo,
                now,
                dateText,
                patientName,
                patientAge,
                patientPhone,
                patientDepartment,
                consultationFees,
                medicineCharges,
                labCharges,
                totalBill
        );
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public String getFormattedDate() {
        return formattedDate;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientAge() {
        return patientAge;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public String getPatientDepartment() {
        return patientDepartment;
    }

    public double getConsultationFees() {
        return consultationFees;
    }

    public double getMedicineCharges() {
        return medicineCharges;
    }

    public double getLabCharges() {
        return labCharges;
    }

    public double getTotalBill() {
        return totalBill;
    }
}
