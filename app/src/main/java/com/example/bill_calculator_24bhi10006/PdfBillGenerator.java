package com.example.bill_calculator_24bhi10006;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class PdfBillGenerator {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;

    private PdfBillGenerator() {
        // Utility class
    }

    public static File generateBillPdf(Context context, BillRecord bill) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Background
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, PAGE_WIDTH, PAGE_HEIGHT, paint);

        // Header Banner
        paint.setColor(Color.parseColor("#1565C0"));
        canvas.drawRect(0, 0, PAGE_WIDTH, 130, paint);

        // Medical Cross Badge in Header
        paint.setColor(Color.WHITE);
        canvas.drawCircle(525, 65, 28, paint);
        paint.setColor(Color.parseColor("#1565C0"));
        canvas.drawRect(520, 48, 530, 82, paint);
        canvas.drawRect(508, 60, 542, 70, paint);

        // Header Text
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(22f);
        canvas.drawText(context.getString(R.string.app_name), 40, 58, paint);

        paint.setColor(Color.parseColor("#DCEEFF"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12f);
        canvas.drawText("OFFICIAL HOSPITAL BILL INVOICE", 40, 84, paint);

        // Invoice Metadata Card
        RectF metaRect = new RectF(40, 152, PAGE_WIDTH - 40, 222);
        paint.setColor(Color.parseColor("#F4F8FD"));
        canvas.drawRoundRect(metaRect, 10, 10, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        paint.setColor(Color.parseColor("#BBDEFB"));
        canvas.drawRoundRect(metaRect, 10, 10, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(Color.parseColor("#0D47A1"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(13f);
        canvas.drawText("Bill Number: " + bill.getBillNumber(), 58, 180, paint);

        paint.setColor(Color.parseColor("#486581"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12f);
        canvas.drawText("Bill Date: " + bill.getFormattedDate(), 58, 204, paint);

        // Patient Details Card
        RectF patientRect = new RectF(40, 238, PAGE_WIDTH - 40, 326);
        paint.setColor(Color.parseColor("#FFFFFF"));
        canvas.drawRoundRect(patientRect, 10, 10, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        paint.setColor(Color.parseColor("#E1EAF4"));
        canvas.drawRoundRect(patientRect, 10, 10, paint);
        paint.setStyle(Paint.Style.FILL);

        String notProvided = context.getString(R.string.patient_not_provided);
        String patientName = bill.getPatientName().trim().isEmpty()
                ? context.getString(R.string.patient_default_name)
                : bill.getPatientName().trim();
        String ageText = bill.getPatientAge().trim().isEmpty()
                ? notProvided
                : context.getString(R.string.patient_age_years, bill.getPatientAge().trim());
        String phoneText = bill.getPatientPhone().trim().isEmpty() ? notProvided : bill.getPatientPhone().trim();
        String deptText = bill.getPatientDepartment().trim().isEmpty() ? notProvided : bill.getPatientDepartment().trim();

        paint.setColor(Color.parseColor("#0D47A1"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(12.5f);
        canvas.drawText("Patient Details", 58, 262, paint);

        paint.setColor(Color.parseColor("#102A43"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(12f);
        canvas.drawText("Patient Name: " + patientName, 58, 286, paint);
        canvas.drawText("Contact: " + phoneText, 58, 308, paint);

        canvas.drawText("Age: " + ageText, 330, 286, paint);
        canvas.drawText("Department: " + deptText, 330, 308, paint);

        // Table Header
        RectF tableHeaderRect = new RectF(40, 348, PAGE_WIDTH - 40, 386);
        paint.setColor(Color.parseColor("#E3F2FD"));
        canvas.drawRoundRect(tableHeaderRect, 8, 8, paint);

        paint.setColor(Color.parseColor("#0D47A1"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(13f);
        canvas.drawText("Charge Description", 58, 372, paint);

        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Amount (INR)", PAGE_WIDTH - 58, 372, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Charge Rows
        int rowY = 424;
        rowY = drawChargeRow(canvas, paint, "Consultation Fees", CurrencyFormatter.formatInr(bill.getConsultationFees()), rowY);
        rowY = drawChargeRow(canvas, paint, "Medicine Charges", CurrencyFormatter.formatInr(bill.getMedicineCharges()), rowY);
        rowY = drawChargeRow(canvas, paint, "Laboratory Test Charges", CurrencyFormatter.formatInr(bill.getLabCharges()), rowY);

        // Total Highlight Box
        RectF totalRect = new RectF(40, rowY + 18, PAGE_WIDTH - 40, rowY + 76);
        paint.setColor(Color.parseColor("#E8F5E9"));
        canvas.drawRoundRect(totalRect, 10, 10, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);
        paint.setColor(Color.parseColor("#A5D6A7"));
        canvas.drawRoundRect(totalRect, 10, 10, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(Color.parseColor("#1B7A3D"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(15f);
        canvas.drawText("Total Hospital Bill", 58, rowY + 53, paint);

        paint.setTextAlign(Paint.Align.RIGHT);
        paint.setTextSize(18f);
        canvas.drawText(CurrencyFormatter.formatInr(bill.getTotalBill()), PAGE_WIDTH - 58, rowY + 54, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        // Footer
        paint.setColor(Color.parseColor("#E1EAF4"));
        paint.setStrokeWidth(1f);
        canvas.drawLine(40, PAGE_HEIGHT - 84, PAGE_WIDTH - 40, PAGE_HEIGHT - 84, paint);

        paint.setColor(Color.parseColor("#486581"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(11f);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(context.getString(R.string.pdf_footer_text), PAGE_WIDTH / 2f, PAGE_HEIGHT - 56, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        document.finishPage(page);

        File billsDir = new File(context.getCacheDir(), "bills");
        if (!billsDir.exists() && !billsDir.mkdirs()) {
            document.close();
            throw new IOException("Unable to create bills directory");
        }

        File pdfFile = new File(billsDir, bill.getBillNumber() + ".pdf");
        try (FileOutputStream out = new FileOutputStream(pdfFile)) {
            document.writeTo(out);
        } finally {
            document.close();
        }

        return pdfFile;
    }

    private static int drawChargeRow(Canvas canvas, Paint paint, String label, String value, int y) {
        paint.setColor(Color.parseColor("#102A43"));
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        paint.setTextSize(13.5f);
        canvas.drawText(label, 58, y, paint);

        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(value, PAGE_WIDTH - 58, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        paint.setColor(Color.parseColor("#E1EAF4"));
        paint.setStrokeWidth(1f);
        canvas.drawLine(40, y + 18, PAGE_WIDTH - 40, y + 18, paint);

        return y + 48;
    }

    public static void generateAndSharePdf(Context context, BillRecord bill) {
        if (bill == null) {
            Toast.makeText(context, R.string.error_no_bill_to_export, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File pdfFile = generateBillPdf(context, bill);
            Uri pdfUri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    pdfFile
            );

            String patientName = bill.getPatientName().trim().isEmpty()
                    ? context.getString(R.string.patient_default_name)
                    : bill.getPatientName().trim();

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.pdf_share_subject, bill.getBillNumber()));
            shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    context.getString(
                            R.string.pdf_share_body,
                            bill.getBillNumber(),
                            patientName,
                            CurrencyFormatter.formatInr(bill.getTotalBill())
                    )
            );
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.pdf_share_chooser_title)));
        } catch (IOException | IllegalArgumentException e) {
            Toast.makeText(context, R.string.error_pdf_generation_failed, Toast.LENGTH_LONG).show();
        }
    }
}
