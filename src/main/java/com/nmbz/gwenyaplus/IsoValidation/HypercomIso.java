package com.nmbz.gwenyaplus.IsoValidation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:25 AM
 */

import postilion.realtime.sdk.eventrecorder.EventRecorder;
import postilion.realtime.sdk.message.FieldFormatter;
import postilion.realtime.sdk.message.FieldSensitizer;
import postilion.realtime.sdk.message.LengthFormatter;
import postilion.realtime.sdk.message.Validator;
import postilion.realtime.sdk.message.bitmap.*;
import postilion.realtime.sdk.util.Convert;
import postilion.realtime.sdk.util.DateTime;
import postilion.realtime.sdk.util.XPostilion;
import postilion.realtime.sdk.util.convert.Transform;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class HypercomIso extends Iso8583 {

    protected PostilionPrivBits priv_bits;

    private static String _127_DOT = "127.";

    private BitmapMessage bitmap;

    private String bitmap_name;

    private String field_nr;

    private String field_type;

    private String param_3;

    private byte[] data;

    public DateTime date_time;

    TPDU tpdu;

    static int tpdu_len = 0;

    protected static Template template = null;

    public static int getTPDULength() {
        return tpdu_len;
    }

    public static void setTPDULength(int p_tpdu_len) {
        if (p_tpdu_len >= 5)
            tpdu_len = p_tpdu_len;
    }

    public HypercomIso() {
        this(template);
        this.priv_bits = new PostilionPrivBits(true);
        this.date_time = new DateTime();
    }

    public HypercomIso(Template t) {
        super(t);
        this.tpdu = null;
        if (tpdu_len >= 5) {
            this.tpdu = new TPDU();
        }

    }


    public int fromMsg(byte[] msg, int offset) throws XPostilion {
        if (this.tpdu != null)
            offset = this.tpdu.fromMsg(msg, offset);
        offset = super.fromMsg(msg, offset);
        return offset;
    }

    public TPDU getTPDU() {
        return this.tpdu;
    }

    public boolean isManualEntryTran() throws XPostilion {
        if (isFieldSet(22)) {
            String pan_mode = getPosEntryMode().getPanEntryMode();
            if ("01".equals(pan_mode))
                return true;
        }
        return false;
    }

    public void putAdditionalData(AdditionalData data) throws XPostilion {
        if (data == null) {
            clearField(63);
        } else {
            String field_63 = Transform.getString(data.toMsg());
            putField(63, field_63);
        }
    }

    public void setTPDU(String tpdu_str) throws Exception {
        this.tpdu.fromMsg(tpdu_str);
    }

    public void setTPDU(TPDU p_tpdu) throws Exception {
        this.tpdu = p_tpdu;
    }

    public void addAdditionalDataElement(AdditionalDataElement data_element) throws XPostilion {
        AdditionalData data = getAdditionalData();
        if (data == null)
            data = new AdditionalData();
        data.addAdditionalDataElement(data_element);
        putAdditionalData(data);
    }

    public AdditionalData getAdditionalData() throws XPostilion {
        String field_63 = getField(63);
        if (field_63 == null)
            return null;
        AdditionalData additional_data = new AdditionalData();
        additional_data.fromMsg(field_63);
        return additional_data;
    }

    public void putAddData(String tagId, String tagData) throws XPostilion {
        AdditionalDataElement add_data_elem = new AdditionalDataElement();
        add_data_elem.putField("table_id", tagId);
        add_data_elem.putField("data", tagData);
        addAdditionalDataElement(add_data_elem);
    }

    public String getAddData(String tagId) throws XPostilion {
        if (!isFieldSet(63))
            return null;
        AdditionalData addData = getAdditionalData();
        AdditionalDataElement elem = addData.getFirstElementWithId(tagId);
        return (elem == null) ? null : elem.getField("data");
    }

    public String getAddDataHex(String tagId) throws XPostilion {
        String data = getAddData(tagId);
        return (data == null) ? null : Transform.fromBinToHex(data);
    }

    public void putField(int field_nr, String field) throws XPostilion {
        if (field_nr == 127) {
            byte[] temp = Convert.toData(field);


                this.priv_bits.fromMsg(temp, 0);


            super.putField(field_nr, temp);
        } else {
            super.putField(field_nr, field);
        }

    }

    public void copyFields(Iso8583Post iso8583Post) throws XPostilion {

            for (String field : iso8583Post.getFieldnames()) {
                try {
                    System.out.println("field : " + field);
                    putField(Integer.valueOf(field), iso8583Post.getField(field));
                }catch (Exception ex){
//                    putField(Double.valueOf(field), iso8583Post.getField(field));

                }

            }
    }

    public final byte[] generate() throws XPostilion {
        return super.toMsg();
    }



        public final byte[] toMsg() throws XPostilion {
            if (this.tpdu != null) {
            System.out.println("Start building packet.....");
            byte[] tpdu_data = this.tpdu.toMsg();
            System.out.println("tpdu_data : " + Arrays.toString(tpdu_data));
            System.out.println("tpdu_data String : " + new String(tpdu_data));

            byte[] iso_data = super.toMsg();
            System.out.println("iso_data : " + Arrays.toString(iso_data));
            System.out.println("iso_data String : " + new String(iso_data, StandardCharsets.US_ASCII));

            byte[] data = new byte[tpdu_data.length + iso_data.length];
            System.out.println("data : " + Arrays.toString(data));
            System.arraycopy(tpdu_data, 0, data, 0, tpdu_data.length);
            System.out.println("data 1 : " + Arrays.toString(data));
            System.arraycopy(iso_data, 0, data, tpdu_data.length, iso_data.length);
            System.out.println("data 2 : " + Arrays.toString(data));
            return data;
        }
        return super.toMsg();
    }

    public final byte[] toMsg(byte[] iso_data) throws XPostilion {
        if (this.tpdu != null) {
            byte[] tpdu_data = this.tpdu.toMsg();
            byte[] data = new byte[tpdu_data.length + iso_data.length];
            System.arraycopy(tpdu_data, 0, data, 0, tpdu_data.length);
            System.arraycopy(iso_data, 0, data, tpdu_data.length, iso_data.length);
            return data;
        }
        return super.toMsg();
    }



        public String toString(int field_nr) {
        if (field_nr == 63 && isFieldSet(63))
            try {
                String field_63 = getField(63);
                StringBuffer sb = new StringBuffer();
                sb.append(super.toString(field_nr));
                sb.append("\n");
                AdditionalData data = new AdditionalData();
                data.fromMsg(field_63);
                AdditionalDataElement[] elements = data.getAdditionalDataElements();
                AdditionalDataElement[] arr$ = elements;
                int len$ = elements.length;
                for (int i$ = 0; i$ < len$; i$++) {
                    AdditionalDataElement add_element = arr$[i$];
                    sb.append("\t[Field 63] 63.");
                    sb.append(add_element.getField("table_id"));
                    sb.append(" [");
                    String elem_data = add_element.getField("data");
                    sb.append(Transform.fromBinToHex(elem_data));
                    sb.append("]");
                    sb.append("\n");
                }
                return sb.toString();
            } catch (Exception var11) {
                return super.toString(field_nr);
            }

        if (field_nr == 127) {
            String s = this.priv_bits.toString();
            int len = s.length();
            if (len > 0) {
                s = s.substring(0, len - 1);
            }

            return s;
        } else {
            return super.toString(field_nr);
        }
    }

    public PostilionPrivBits getPriv_bits() {
        return priv_bits;
    }

    public void setPriv_bits(PostilionPrivBits priv_bits) {
        this.priv_bits = priv_bits;
    }

    public StructuredData getStructuredData() throws XPostilion {
        return this.priv_bits.getStructuredData();
    }

    public void putStructuredData(StructuredData value) throws XPostilion {
        this.priv_bits.putStructuredData(value);
    }

    public StructuredIccData getStructuredIccData() throws XPostilion {
        return this.priv_bits.getStructuredIccData();
    }

    public void putStructuredIccData(StructuredIccData value) throws XPostilion {
        this.priv_bits.putStructuredIccData(value);
    }

    static {
        try {
            template = new Template(4, 0, 4, 0);
            template.putFieldFormatter(2, new Formatter(LengthFormatter.getVarBcd(2, 19), FieldFormatter.getBcd(false, 15), Validator.getAns(), FieldSensitizer.getPan()));
            template.putFieldFormatter(35, new Formatter(LengthFormatter.getVarBcd(2, 37), FieldFormatter.getBcd(false, 15), Validator.getAns(), FieldSensitizer.getTrack2()));
            template.putFieldFormatter(37, new Formatter(LengthFormatter.getFixed(12), FieldFormatter.getNone(), Validator.getAns()));
            template.putFieldFormatter(48, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone(), FieldSensitizer.getAll()));
            template.putFieldFormatter(54, new Formatter(LengthFormatter.getVarBcd(3, 120), FieldFormatter.getNone(), Validator.getNone()));
            template.putFieldFormatter(55, new Formatter(LengthFormatter.getVarBcd(3, 255), FieldFormatter.getNone(), Validator.getNone(), FieldSensitizer.getAll()));
            template.putFieldFormatter(60, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
            template.putFieldFormatter(61, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
            template.putFieldFormatter(62, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
            template.putFieldFormatter(63, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
        } catch (Exception var1) {
            EventRecorder.recordEvent(EventRecorder.constructEventRecord(var1));
            System.exit(1);
        }
    }


    public static class TranType extends postilion.realtime.sdk.message.bitmap.Iso8583.TranType {
        public static final String _02_RE_AUTH = "02";
        public static final String _38_CARD_VERIFICATION = "38";
        public static final String _02_PREPAID_CARD_ISSUE = "02";
        public static final String _02_SALE_VOID = "02";
        public static final String _21_PAYMENT = "21";
        public static final String _22_PAYMENT_REVERSAL = "22";
        public static final String _22_VOID_REFUND_ONLINE = "22";
        public static final String _20_OFFLINE_REFUND = "20";
        public static final String _22_REFUND_ADJUSTMENT = "22";
        public static final String _90_GUARANTEED_LATE_ARRIVAL = "90";
        public static final String _90_SIGNATURE_DATA = "90";
        public static final String _92_SETTLE_REQ = "92";
        public static final String _95_BATCH_DOWNLOAD = "95";
        public static final String _96_SETTLE_AFTER_UPLOAD = "96";
        public static final String _91_STATISTICS = "91";
        public static final String _92_LOGON = "92";
        public static final String _93_INITIALIZATION = "93";
        public static final String _94_ICEPAC_INITIALIZATION = "94";
        public static final String _95_HELP_NEEDED = "95";
        public static final String _98_SIMPLE_DATA_UPLOAD = "98";
        public static final String _99_TEST_REQ = "99";

        private TranType() {
        }
    }

    public static class Tags {
        public static final String _T1_TERMINAL_TYPE = "T1";
        public static final String _T2_TERMINAL_SERIAL_NUMBER = "T2";
        public static final String _T3_TERMINAL_APPLICATION_VERSION = "T3";
        public static final String _T4_TERMINAL_TELLER_CARD = "T4";
        public static final String _T5_TERMINAL_TELLER_BITMAP = "T5";
        public static final String _T6_TERMINAL_TELLER_AMOUNT = "T6";
        public static final String _T7_TERMINAL_TELLER_PIN = "T7";
        public static final String _T8_TERMINAL_SUPERVISOR_CARD = "T8";
        public static final String _T9_TERMINAL_SUPERVISOR_PIN = "T9";
        public static final String _PD_GZIP_RECEIPT_DATA = "PD";
        public static final String _29_RECEIPT_DATA = "29";
        public static final String _22_SCREEN_DATA = "22";
        public static final String _B6_DEPOSIT_SOF_REF = "B6";
        public static final String _B7_DEPOSIT_REF = "B7";
        public static final String _BP_BILL_PAYMENT_PROVIDER_CODE = "BP";
        public static final String _B2_BILL_PAYMENT_PAYEE_ACCOUNT_ID = "B2";
        public static final String _C4_BILL_PAYMENT_REFERENCE_NUMBER = "C4";
        public static final String _P0_ADD_AUTH_REF = "P0";
        public static final String _ET_EXTENDED_TRAN_TYPE = "ET";
        public static final String _A1_FROM_ACCOUNT = "A1";
        public static final String _A2_TO_ACCOUNT = "A2";
        public static final String _A3_RECEIVING_BANK = "A3";
        public static final String _A4_MOBILE_NR = "A4";
        public static final String _B1_NEW_PIN_BLOCK = "B1";
        public static final String _H1_HOTCARD_HOLDCODE = "H1";
        public static final String _H2_HOTCARD_ACCOUNT = "H2";
        public static final String _VT_VOID_TRAN = "VT";
        public static final String _S1_OLD_PIN = "S1";
        public static final String _S2_NEW_PIN = "S2";
        public static final String _D1_CASH_TAG = "D1";
        public static final String _D5_DEPOSITOR_NAME = "D5";
        public static final String _L1_WITHDRAWAL_LIMIT = "L1";
        public static final String _L2_DEPOSIT_LIMIT = "L2";
        public static final String _L3_TRANSFER_LIMIT = "L3";
        public static final String _VP_VERSION_PROFILE = "VP";
        public static final String _MT_MODEL_TERMINAL = "MT";
        public static final String _VR_VERSION_APP = "VR";
        public static final String _SN_SERIAL_NR = "SN";
        public static final String _LEGACY_T3_WITHDRAWAL_LIMIT = "T3";
        public static final String _LEGACY_T4_TRANSFER_LIMIT = "T4";
        public static final String _LEGACY_T5_DEPOSIT_LIMIT = "T5";
        public static final String _OT_OG_TRAN_DATA = "OT";

        public Tags() {
        }
    }

    public static class RspCode extends postilion.realtime.sdk.message.bitmap.Iso8583.RspCode {
        public static final String _77_SETTLEMENT_ERROR = "77";
        public static final String _95_TOTALS_MISMATCH = "95";

        public RspCode() {
        }
    }

    public static class PanEntryMode {
        public static final String _00_UNSPECIFIED = "00";
        public static final String _01_MANUAL = "01";
        public static final String _02_MAGNETIC_STRIPE = "02";
        public static final String _05_ICC_READ = "05";
        public static final String _80_MAGSTRIPE_FOR_ICC = "80";
        public static final String _91_PROXIMITY_PAYMENT_MAG_STRIPE = "91";

        public PanEntryMode() {
        }
    }

    public static class MsgType extends postilion.realtime.sdk.message.bitmap.Iso8583.MsgType {
        public static final int _0240_TRAN_NTF = 576;
        public static final int _0250_TRAN_NTF_RSP = 592;
        public static final int _0320_BATCH_UPLOAD_ADV = 800;
        public static final int _0330_BATCH_UPLOAD_ADV_RSP = 816;

        public MsgType() {
        }
    }

    public static class ExtendedTranType {
        public static final String _3100_CARD_ACTIVATION = "3100";
        public static final String _3301_CARD_ISSUE = "3301";
        public static final String _4000_HOT_CARD = "4000";
        public static final String _6101_CHECK_DEPOSIT = "6101";
        public static final String _6400_PREPAID = "6400";
        public static final String _9200_MERCH_VOID = "9200";
        public static final String _9500_PIN_REISSUE = "9500";
        public static final String _9600_TELLER_LOG_OFF = "9600";
        public static final String _7000_MOBILE_REG = "7000";
        public static final String _7005_NEW_MOBILE_REG = "7005";

        public ExtendedTranType() {
        }
    }

    public static class Bit extends postilion.realtime.sdk.message.bitmap.Iso8583.Bit {
        public static final int _055_ICC_DATA = 55;
        public static final int _059_ECHO_DATA = 59;
        public static final int _060_BATCH_NR = 60;
        public static final int _060_ORIGINAL_DATA = 60;
        public static final int _061_PRODUCT_CODES = 61;
        public static final int _062_INVOICE_REF_NR = 62;
        public static final int _063_ADDITIONAL_DATA = 63;

        public Bit() {
        }
    }
}

