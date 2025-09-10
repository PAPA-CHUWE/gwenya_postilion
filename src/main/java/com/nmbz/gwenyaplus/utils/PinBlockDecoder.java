package com.nmbz.gwenyaplus.utils;

import org.springframework.stereotype.Component;

@Component
public class PinBlockDecoder {

    public static String decodePinBlock( String pan,String pinBlock) {
        String formattedPAN = formatPAN(pan);
        String pin = xorHex(pinBlock, formattedPAN);
        int pinLength = Integer.parseInt(pin.substring(1, 2));

        if (pinLength > pin.length() - 2 || pinLength <= 0) {
            throw new IllegalArgumentException("Invalid PIN length or PIN length exceeds available length");
        }

        return pin.substring(2, 2 + pinLength); // Return the decoded PIN
    }

    private static String formatPAN(String pan) {
        String rightMost12Digits = pan.substring(pan.length() - 13, pan.length() - 1); // Get the rightmost 12 digits
        return "0000" + rightMost12Digits;
    }

    private static String xorHex(String a, String b) {
        int len = Math.max(a.length(), b.length());
        StringBuilder sb = new StringBuilder();
        // Pad the shorter string with zeros
        a = String.format("%-" + len + "s", a).replace(' ', '0');
        b = String.format("%-" + len + "s", b).replace(' ', '0');
        for (int i = 0; i < len; i++) {
            sb.append(Integer.toHexString(Integer.parseInt(a.substring(i, i + 1), 16) ^
                    Integer.parseInt(b.substring(i, i + 1), 16)));
        }
        return sb.toString();
    }
}
