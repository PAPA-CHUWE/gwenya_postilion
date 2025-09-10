package com.nmbz.gwenyaplus.utils;

import org.springframework.stereotype.Component;

@Component
public class PinBlockCalculator {

    // Method to calculate the PIN block
    public static String calculatePinBlock(String pin, String pan) {
        // Step 1: Format the PIN
        String formattedPin = formatPin(pin);

        // Step 2: Format the PAN
        String formattedPAN = formatPAN(pan);

        // Step 3: XOR the formatted PIN and PAN
        String pinBlock = xorHex(formattedPin, formattedPAN);

        return pinBlock.toUpperCase(); // Return the PIN block in uppercase
    }

    private static String formatPin(String pin) {
        int pinLength = pin.length();
        String padding = "FFFFFF";
        String formattedPin = String.format("%02d", pinLength) + pin + padding;
        return formattedPin.toUpperCase();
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
