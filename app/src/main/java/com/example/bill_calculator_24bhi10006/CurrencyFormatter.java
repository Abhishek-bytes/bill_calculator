package com.example.bill_calculator_24bhi10006;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CurrencyFormatter {

    private CurrencyFormatter() {
        // Utility class
    }

    public static String formatInr(double amount) {
        BigDecimal rounded = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        boolean isNegative = rounded.signum() < 0;
        String plain = rounded.abs().toPlainString();

        int dotIndex = plain.indexOf('.');
        String integerPart = dotIndex >= 0 ? plain.substring(0, dotIndex) : plain;
        String decimalPart = dotIndex >= 0 ? plain.substring(dotIndex) : ".00";

        String groupedInteger = groupIndianDigits(integerPart);
        return (isNegative ? "-₹" : "₹") + groupedInteger + decimalPart;
    }

    private static String groupIndianDigits(String digits) {
        int len = digits.length();
        if (len <= 3) {
            return digits;
        }
        String lastThree = digits.substring(len - 3);
        String remaining = digits.substring(0, len - 3);

        StringBuilder sb = new StringBuilder();
        int remLen = remaining.length();
        for (int i = 0; i < remLen; i++) {
            sb.append(remaining.charAt(i));
            int charsLeft = remLen - 1 - i;
            if (charsLeft > 0 && charsLeft % 2 == 0) {
                sb.append(',');
            }
        }
        sb.append(',').append(lastThree);
        return sb.toString();
    }
}
