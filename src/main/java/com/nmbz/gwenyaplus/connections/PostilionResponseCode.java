package com.nmbz.gwenyaplus.connections;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:28 AM
 */
import java.util.HashMap;
import java.util.Map;

public final class PostilionResponseCode {
    public static Map<String, String> getErrorMessage() {
        Map<String, String> map = new HashMap<>();
        map.put("00", "Approved or completed successfully");
        map.put("01", "Refer to card issuer");
        map.put("02", "Refer to card issuer, special condition");
        map.put("03", "Invalid merchant");
        map.put("04", "Pick-up card");
        map.put("05", "Do not honor");
        map.put("06", "Error");
        map.put("07", "Pick-up card, special condition");
        map.put("08", "Honor with identification");
        map.put("09", "Request in progress");
        map.put("10", "Approved, partial");
        map.put("11", "Approved, VIP");
        map.put("12", "Invalid transaction");
        map.put("13", "Invalid amount");
        map.put("14", "Invalid card number");
        map.put("15", "No such issuer");
        map.put("16", "Approved, update track 3");
        map.put("17", "Customer cancellation");
        map.put("18", "Customer dispute");
        map.put("19", "Re-enter transaction");
        map.put("20", "Invalid response");
        map.put("21", "No action taken");
        map.put("22", "Suspected malfunction");
        map.put("23", "Unacceptable transaction fee");
        map.put("24", "File update not supported");
        map.put("25", "Unable to locate record");
        map.put("26", "Duplicate record");
        map.put("27", "File update field edit error");
        map.put("28", "File update file locked");
        map.put("29", "File update failed");
        map.put("30", "Format error");
        map.put("31", "Bank not supported");
        map.put("32", "Completed partially");
        map.put("33", "Expired card, pick-up");
        map.put("34", "Suspected fraud, pick-up");
        map.put("35", "Contact acquirer, pick-up");
        map.put("36", "Restricted card, pick-up");
        map.put("37", "Call acquirer security, pick-up");
        map.put("38", "PIN tries exceeded, pick-up");
        map.put("39", "No credit account");
        map.put("40", "Function not supported");
        map.put("41", "Lost card, pick-up");
        map.put("42", "No universal account");
        map.put("43", "Stolen card, pick-up");
        map.put("44", "No investment account");
        map.put("45", "Account closed");
        map.put("46", "Identification required");
        map.put("47", "Identification cross-check required");
        map.put("51", "Not sufficient funds");
        map.put("52", "No check account");
        map.put("53", "No savings account");
        map.put("54", "Expired card");
        map.put("55", "Incorrect PIN");
        map.put("56", "No card record");
        map.put("57", "Transaction not permitted to cardholder");
        map.put("58", "Transaction not permitted on terminal");
        map.put("59", "Suspected fraud");
        map.put("60", "Contact acquirer");
        map.put("61", "Exceeds withdrawal limit");
        map.put("62", "Restricted card");
        map.put("63", "Security violation");
        map.put("64", "Original amount incorrect");
        map.put("65", "Exceeds withdrawal frequency");
        map.put("66", "Call acquirer security");
        map.put("67", "Hard capture");
        map.put("68", "Response received too late");
        map.put("69", "Advice received too late");
        map.put("75", "PIN tries exceeded");
        map.put("76", "Reserved for future Postilion use");
        map.put("77", "Intervene, bank approval required");
        map.put("78", "Intervene, bank approval required for partial amount");
        map.put("90", "Cut-off in progress");
        map.put("91", "Issuer or switch inoperative");
        map.put("92", "Routing error");
        map.put("93", "Violation of law");
        map.put("94", "Duplicate transaction");
        map.put("95", "Reconcile error");
        map.put("96", "System malfunction");
        map.put("97", "Reserved for future Postilion use");
        map.put("98", "Exceeds cash limit");
        map.put("99", "Reserved for future Postilion use");
        map.put("Zero A to A Zero", "Reserved for future Postilion use");
        map.put("A1", "ATC not incremented");
        map.put("A2", "ATC limit exceeded");
        map.put("A3", "ATC configuration error");
        map.put("A4", "CVR check failure");
        map.put("A5", "CVR configuration error");
        map.put("A6", "TVR check failure");
        map.put("A7", "TVR configuration error");
        map.put("A8 to BZ", "Reserved for future Postilion use");
        map.put("C", "Zero Unacceptable PIN");
        map.put("C1", "PIN Change failed");
        map.put("C2", "PIN Unblock failed");
        map.put("C3 to D Zero", "Reserved for future Postilion use");
        map.put("D1", "MAC Error");
        map.put("D2 to E Zero", "Reserved for future Postilion use");
        map.put("E1", "Prepay error");
        map.put("E2 to MZ", "Reserved for future Postilion use");
        map.put("N Zero to ZZ", "Reserved for client-specific use (declined");
        return map;
    }
}

