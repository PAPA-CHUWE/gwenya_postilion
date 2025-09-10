package com.nmbz.gwenyaplus.utils;

import com.nmbz.gwenyaplus.IsoValidation.IccDataHypercom;
import com.nmbz.gwenyaplus.messages.HyperComIsoMessageGeneration;
import postilion.realtime.sdk.util.XPostilion;
import postilion.realtime.sdk.util.convert.Transform;

import java.util.logging.Logger;

public class logTags {
    private static final Logger logger = Logger.getLogger(HyperComIsoMessageGeneration.class.getName());
    public static void generalLogging(IccDataHypercom srd) {
        System.out.println("\n\n\n>>>>> Entering generalLogging of Tags :\n\n\n");
        String[] tags = new String[]{"5A", "9F26", "9F37", "9F36", "82", "9F10", "95",
                "9F33", "9F02", "9A", "9C", "5F2A", "9F27", "9F1A", "9F03", "C2", "9A",
                "9F02", "9F03", "9F1A", "9F26", "9F27", "9F33", "9F34", "9F35", "9F36", "C7","9F39"};

        for (String tag : tags) {
            try {
                String data = srd.getPDSData(tag);
                logger.info(tag + " : " + Transform.fromBinToHex(data));
            } catch (Exception e) {
                logger.warning("Tag " + tag + " not found");
            }
        }
    }
    public static void posDevice( IccDataHypercom srd){
        System.out.println("\n\n\n>>>>> Entering channel: POS\n\n\n");
        String []tags = new String[]{"9F26", "9F37", "9F36", "82", "9F10", "95",
                "9F33", "9F02", "9A", "9C", "5F2A", "9F27", "9F1A", "9F03","C2","9F39"};
        for (String tag : tags) {
            try {
                String data = srd.getPDSData(tag);
                logger.info(tag + " : " + Transform.fromBinToHex(data));
            } catch (Exception e) {
                logger.warning("Tag " + tag + " not found");
            }
        }
    }
    public static String mobileDevice(IccDataHypercom srd) throws XPostilion {
        logger.info("\n\n\n>>>>> Entering channel: MOBILE\n\n\n");

        String[] tags = {"C0", "C2"};
        String KSN = "";
        String DATA = "";

        for (String tag : tags) {
            try {
                String data = srd.getPDSData(tag);
                if (tag.equals("C0")) {
                    KSN = Transform.fromBinToHex(data);
                    logger.info("KSN/C0: \t" + KSN);
                }
                if (tag.equals("C2")) {
                    DATA = Transform.fromBinToHex(data);
//                    DATA= new StringBuilder("370AED13EC8B995EDECEA5C8B38BB4B8D4B07BECAD8E947138C85799D3655A5408F1E7809B5BAF6C4A7928E1C87B548056E1102D8EB7F98CCB95FA1EF5CE1BD508B95B929D9F2D2CDFF90EEE3D3E6220629841F4921E66191849023D8C65AFC5017A3B2ABC4E36C98E036457A47DEED4EE7186F61A634ACC80EE409B9A3D65C25FDCD318E8FD0DD8109272AC34513182E939DD6BC8AC121CFC629A694765741D13C89270B23B1B6C2B510C34C024FE8612E24A57D5F32A60C1BA9C0C0E2F7232F53E863A9BE41432A26D7CEA5D6C498971E22616E55D519A564D72618DBC32604FF99430CC735202AFCE1557A5AC1FE25653518CCEFF37AAB31F555EE2D739DAA35E96A8FA2C46CA36D22725CA42F7232C23914F7DD8CE80B74B3FC3DA15AC0B06B9CB7C7C5EE29B88FC35D09EF1CBE79E9095C20FA43BC8B2E5C54B739ED1030229EB3A604CCDB47E0738EB51F4FB27180AF123537B923AE9B18B2FA7CCF890DDC1D68212D9884B3A385E164B46DB8F42ADFFF4AFC1E680A0307A35C1BF2AA080307F20519232E1BAE77AB7E845324BDC10E76CA62982036B2CBFFF597FBA267702ED8FC21F4C2327563891A7655E1916774972B358A2494E5E04D5A1CD101FCC4E45828047A1D9");
                    logger.info("DATA/C2: \t" + Transform.fromBinToHex(data));
                }


//                logger.info(tag + " : " + Transform.fromBinToHex(data));

            } catch (Exception e) {
                logger.warning("Tag " + tag + " not found");
            }
        }

//        while (DATA.length() % 16 != 0) {
//            DATA.append("0");
//        }

        // Printing extracted data
        logger.info("Printing DATA\n\n\n");
        String decryptedData = PosUtil.getData(KSN, DATA, PosUtil.Enum_key.DATA, PosUtil.Enum_mode.CBC);
        logger.info("Decrypted Data: " + decryptedData);

        logger.info("\n\n\n");

        return decryptedData;
    }
    public static String pinBlockDecryption(IccDataHypercom srd) {
        System.out.println("\n\n\nEntering pinBlockDecryption\n");
        String[] tags = {"C1","C7" };
        String KSN = "";
        String DATA = "";

        for (String tag : tags) {
            try {
                String data = srd.getPDSData(tag);
                if (tag.equals("C1")) {
                    KSN = Transform.fromBinToHex(data);
                    logger.info("KSN/C1: \t" + KSN);
                }
                if (tag.equals("C7")) {
                    DATA = Transform.fromBinToHex(data);
                    logger.info("DATA/C7: \t" + DATA);
                }

            } catch (Exception e) {
                // Handle any exceptions here
                System.out.println("Error occurred: " + e.getMessage());
            }
        }
        logger.info("Printing pinBlockDecryption DATA\n\n\n");
        String decryptedPin  = PosUtil.getData(KSN, DATA, PosUtil.Enum_key.PIN, PosUtil.Enum_mode.CBC);
        logger.info("Decrypted Data: " + decryptedPin);

        logger.info("\n\n\n");
        return decryptedPin;
    }

}
