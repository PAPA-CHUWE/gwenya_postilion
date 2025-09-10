package com.nmbz.gwenyaplus.IsoValidation;

import java.util.Hashtable;
import postilion.realtime.sdk.util.XPostilion;
import postilion.realtime.sdk.util.convert.Transform;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/21/23
 * Time: 1:04 PM
 */
public class IccDataHypercom {
    private Hashtable<String, String> tagged_subelements_hashtable = new Hashtable();

    public IccDataHypercom() {
    }

    private String addPDStoIccDataHypercom(String pds_tag, String sys_rel_data, boolean convert2bin) throws XPostilion {
        if (!this.isPDSPresent(pds_tag)) {
            return sys_rel_data;
        } else {
            String tag = Transform.fromHexToBin(pds_tag);
            String pds_data = this.getPDSData(pds_tag);
            if (convert2bin) {
                pds_data = Transform.fromHexToBin(pds_data);
            }

            int len = pds_data.length();
            return sys_rel_data == null ? tag + (char)len + pds_data : sys_rel_data + tag + (char)len + pds_data;
        }
    }

//    public int fromMsg(byte[] msg_data) throws XPostilion {
//        String fielddata = Transform.getString(msg_data);
//        System.out.println("DATA : " + fielddata);
//
//        int currentpos = 0;
//
//        while(currentpos < fielddata.length()) {
//            System.out.println("substring : " + currentpos + " - " + currentpos + 1);
//
//            String pds_tag = Transform.fromBinToHex(fielddata.substring(currentpos, currentpos + 1));
//            System.out.println("pds_tag : " + pds_tag);
//
//            ++currentpos;
//            if (pds_tag.equals("9F") || pds_tag.equals("5F")) {
//                pds_tag = pds_tag + Transform.fromBinToHex(fielddata.substring(currentpos, currentpos + 1));
//                ++currentpos;
//            }
//
//            int pds_len = fielddata.charAt(currentpos);
//            ++currentpos;
//            String pds_data="";
//            try{
//                pds_data = fielddata.substring(currentpos, currentpos + pds_len);
//            }catch (StringIndexOutOfBoundsException ex){
//
//            }
//            //String pds_data = fielddata.substring(currentpos, currentpos + pds_len);
//            currentpos += pds_len;
//            this.putPDSData(pds_tag, pds_data);
//        }
//
//        return 0;
//    }

    public int fromMsg(byte[] msg_data) throws XPostilion {
        String fielddata = Transform.getString(msg_data);
        System.out.println("********************* DATA BLOCK START *********************");
        System.out.println(fielddata);
        System.out.println("*********************  DATA BLOCK END  *********************");

        int currentpos = 0;
        while(currentpos < fielddata.length()) {
            try {
                System.out.println("substring : " + currentpos + " - " + currentpos + 1);

                String pds_tag = Transform.fromBinToHex(fielddata.substring(currentpos, currentpos + 1));
                System.out.println("pds_tag : " + pds_tag);

                ++currentpos;
                if (pds_tag.equals("9F") || pds_tag.equals("5F")) {
                    pds_tag = pds_tag + Transform.fromBinToHex(fielddata.substring(currentpos, currentpos + 1));
                    ++currentpos;
                }

                int pds_len = fielddata.charAt(currentpos);
                ++currentpos;
                String pds_data = fielddata.substring(currentpos, currentpos + pds_len);

                if (pds_tag.equals("C2")) {
                    pds_data = fielddata.substring(currentpos + 2);
                    System.out.println("---> " + Transform.fromBinToHex(pds_data));
                    this.putPDSData(pds_tag, pds_data);
                    return 0;
                }
                currentpos += pds_len;
                this.putPDSData(pds_tag, pds_data);
            }catch (StringIndexOutOfBoundsException ex){
                System.out.println("Exception : ");

            }
        }

        return 0;
    }
    public void merge(IccDataHypercom other) {
        Hashtable<String, String> otherData = other.getAllPDSData();
        for (String tag : otherData.keySet()) {
            this.putPDSData(tag, otherData.get(tag));
        }
    }

    public byte[] fromString2ByteArray(String st) throws XPostilion {
        byte[] t = new byte[st.length()];

        for(int k = 0; k < st.length(); ++k) {
            t[k] = (byte)st.charAt(k);
        }

        return t;
    }

    public String getPDSData(String pds_id) {
        return (String)this.tagged_subelements_hashtable.get(pds_id);
    }

    public Hashtable<String, String> getAllPDSData() {
        return this.tagged_subelements_hashtable;
    }

    public boolean isPDSPresent(String pds_tag) {
        return this.tagged_subelements_hashtable.containsKey(pds_tag);
    }

    public void putPDSData(String pds_tag, String pds_data) {
        if (pds_data != null) {
            this.tagged_subelements_hashtable.put(pds_tag, pds_data);
        }

    }

    public void removePDSData(String pds_tag) {
        if (pds_tag != null) {
            this.tagged_subelements_hashtable.remove(pds_tag);
        }

    }

    public byte[] toMsg() throws XPostilion {
        if (this.tagged_subelements_hashtable.size() == 0) {
            return null;
        } else {
            String srd = null;
            srd = this.addPDStoIccDataHypercom("5F2A", srd, false);
            srd = this.addPDStoIccDataHypercom("71", srd, false);
            srd = this.addPDStoIccDataHypercom("72", srd, false);
            srd = this.addPDStoIccDataHypercom("82", srd, false);
            srd = this.addPDStoIccDataHypercom("84", srd, false);
            srd = this.addPDStoIccDataHypercom("91", srd, false);
            srd = this.addPDStoIccDataHypercom("95", srd, false);
            srd = this.addPDStoIccDataHypercom("9A", srd, false);
            srd = this.addPDStoIccDataHypercom("9C", srd, false);
            srd = this.addPDStoIccDataHypercom("9F02", srd, false);
            srd = this.addPDStoIccDataHypercom("9F03", srd, false);
            srd = this.addPDStoIccDataHypercom("9F09", srd, false);
            srd = this.addPDStoIccDataHypercom("9F10", srd, false);
            srd = this.addPDStoIccDataHypercom("9F1A", srd, false);
            srd = this.addPDStoIccDataHypercom("9F1E", srd, false);
            srd = this.addPDStoIccDataHypercom("9F26", srd, false);
            srd = this.addPDStoIccDataHypercom("9F27", srd, false);
            srd = this.addPDStoIccDataHypercom("9F33", srd, false);
            srd = this.addPDStoIccDataHypercom("9F34", srd, false);
            srd = this.addPDStoIccDataHypercom("9F35", srd, false);
            srd = this.addPDStoIccDataHypercom("9F36", srd, false);
            srd = this.addPDStoIccDataHypercom("9F37", srd, false);
            srd = this.addPDStoIccDataHypercom("9F41", srd, false);
            srd = this.addPDStoIccDataHypercom("9F53", srd, false);
            srd = this.addPDStoIccDataHypercom("5F34", srd, false);
            return srd == null ? null : Transform.getData(srd);
        }
    }
    public String parseDataForTag(String dataUnderTag70, String tagToFind) {
        int currentIndex = 0;
        while (currentIndex < dataUnderTag70.length()) {
            String currentTag = Transform.fromBinToHex(dataUnderTag70.substring(currentIndex, currentIndex + 1));
            currentIndex++;
            if (currentTag.equals("9F") || currentTag.equals("5F")) {
                currentTag = currentTag + Transform.fromBinToHex(dataUnderTag70.substring(currentIndex, currentIndex + 1));
                currentIndex++;
            }
            int dataLength = dataUnderTag70.charAt(currentIndex);
            currentIndex++;
            String currentData = dataUnderTag70.substring(currentIndex, currentIndex + dataLength);
            currentIndex += dataLength;
            if (currentTag.equals(tagToFind)) {
                return currentData;
            }
        }
        return null; // Tag not found
    }

    public String toString() {
        try {
            System.out.println("Transform.getString(toMsg())                         : \n" + Transform.getString(toMsg()));
            System.out.println("Transform.fromBinToHex(Transform.getString(toMsg())) : \n" + Transform.fromBinToHex(Transform.getString(toMsg())));
            System.out.println("Transform.fromHexToBin(Transform.fromBinToHex(Transform.getString(toMsg()))) : \n" + Transform.fromHexToBin(Transform.fromBinToHex(Transform.getString(toMsg()))));
            return Transform.fromHexToBin(Transform.fromBinToHex(Transform.getString(toMsg())));
        } catch (XPostilion xPostilion) {
            xPostilion.printStackTrace();
            return "ERROR";
        }
    }

    public String getMessage() {
        try {
//            System.out.println("Transform.getString(toMsg())                         : \n" + Transform.getString(toMsg()));
//            System.out.println("Transform.fromBinToHex(Transform.getString(toMsg())) : \n" + Transform.fromBinToHex(Transform.getString(toMsg())));
            return Transform.fromBinToHex(Transform.getString(toMsg()));
        } catch (XPostilion xPostilion) {
            xPostilion.printStackTrace();
            return "ERROR";
        }
    }

}
