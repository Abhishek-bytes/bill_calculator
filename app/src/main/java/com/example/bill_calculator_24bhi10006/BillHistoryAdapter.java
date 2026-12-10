package com.example.bill_calculator_24bhi10006;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class BillHistoryAdapter extends ArrayAdapter<BillRecord> {

    private final LayoutInflater inflater;

    public BillHistoryAdapter(@NonNull Context context, @NonNull List<BillRecord> bills) {
        super(context, 0, bills);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_bill_history, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        BillRecord bill = getItem(position);
        if (bill != null) {
            holder.tvBillNumber.setText(bill.getBillNumber());
            holder.tvBillDate.setText(bill.getFormattedDate());

            String patientName = bill.getPatientName().trim().isEmpty()
                    ? getContext().getString(R.string.patient_default_name)
                    : bill.getPatientName().trim();
            String dept = bill.getPatientDepartment().trim();
            String patientDisplay = dept.isEmpty() ? patientName : patientName + " (" + dept + ")";
            holder.tvPatientName.setText(patientDisplay);

            String breakdown = getContext().getString(
                    R.string.history_item_breakdown,
                    CurrencyFormatter.formatInr(bill.getConsultationFees()),
                    CurrencyFormatter.formatInr(bill.getMedicineCharges()),
                    CurrencyFormatter.formatInr(bill.getLabCharges())
            );
            holder.tvBreakdown.setText(breakdown);
            holder.tvTotal.setText(CurrencyFormatter.formatInr(bill.getTotalBill()));
        }

        return convertView;
    }

    private static final class ViewHolder {
        final TextView tvBillNumber;
        final TextView tvBillDate;
        final TextView tvPatientName;
        final TextView tvBreakdown;
        final TextView tvTotal;

        ViewHolder(View itemView) {
            tvBillNumber = itemView.findViewById(R.id.tvItemBillNumber);
            tvBillDate = itemView.findViewById(R.id.tvItemBillDate);
            tvPatientName = itemView.findViewById(R.id.tvItemPatientName);
            tvBreakdown = itemView.findViewById(R.id.tvItemBreakdown);
            tvTotal = itemView.findViewById(R.id.tvItemTotal);
        }
    }
}
