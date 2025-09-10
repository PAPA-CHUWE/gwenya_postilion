//package com.nmbz.gwenyaplus.IsoValidation;
//
///**
// * Created by IntelliJ IDEA.
// * User: arnoldm
// * Email: arnoldmanyere@gmail.com
// * Phone: +263 779 056 314
// * Date: 12/8/22
// * Time: 11:25 AM
// */
//import postilion.realtime.sdk.eventrecorder.EventRecorder;
//import postilion.realtime.sdk.message.FieldFormatter;
//import postilion.realtime.sdk.message.FieldSensitizer;
//import postilion.realtime.sdk.message.LengthFormatter;
//import postilion.realtime.sdk.message.Validator;
//import postilion.realtime.sdk.message.bitmap.*;
//import postilion.realtime.sdk.util.DateTime;
//import postilion.realtime.sdk.util.XPostilion;
//import postilion.realtime.sdk.util.convert.Transform;
//
//public class Iso8583PostHypercom extends Iso8583Post {
//    protected PostilionPrivBits priv_bits;
//
//    private static String _127_DOT = "127.";
//
//    private BitmapMessage bitmap;
//
//    private String bitmap_name;
//
//    private String field_nr;
//
//    private String field_type;
//
//    private String param_3;
//
//    private byte[] data;
//
//    public DateTime date_time;
//
//    TPDU tpdu;
//
//    static int tpdu_len = 0;
//
//    protected static Template template = null;
//
//    public static int getTPDULength() {
//        return tpdu_len;
//    }
//
//    public static void setTPDULength(int p_tpdu_len) {
//        if (p_tpdu_len >= 5)
//            tpdu_len = p_tpdu_len;
//    }
//
//    public Iso8583PostHypercom() {
//        this(template);
//        this.priv_bits = new PostilionPrivBits(true);
//        this.date_time = new DateTime();
//    }
//
//    public Iso8583PostHypercom(Template t) {
//        super(t);
//        this.tpdu = null;
//        if (tpdu_len >= 5)
//            this.tpdu = new TPDU();
//    }
//
//
//    public Iso8583PB() throws XInputParameterError {
//        this.formatters = this.getFormatters(0, 0);
//        this.priv_bits = new PBPrivBits(0, 0);
//    }
//
//    public int fromMsg(byte[] msg, int offset) throws XPostilion {
//        if (this.tpdu != null)
//            offset = this.tpdu.fromMsg(msg, offset);
//        offset = super.fromMsg(msg, offset);
//        return offset;
//    }
//
//    public TPDU getTPDU() {
//        return this.tpdu;
//    }
//
//    public boolean isManualEntryTran() throws XPostilion {
//        if (isFieldSet(22)) {
//            String pan_mode = getPosEntryMode().getPanEntryMode();
//            if ("01".equals(pan_mode))
//                return true;
//        }
//        return false;
//    }
//
//    public void putAdditionalData(AdditionalData data) throws XPostilion {
//        if (data == null) {
//            clearField(63);
//        } else {
//            String field_63 = Transform.getString(data.toMsg());
//            putField(63, field_63);
//        }
//    }
//
//    public void setTPDU(String tpdu_str) throws Exception {
//        this.tpdu.fromMsg(tpdu_str);
//    }
//
//    public void setTPDU(TPDU p_tpdu) throws Exception {
//        this.tpdu = p_tpdu;
//    }
//
//    public void addAdditionalDataElement(AdditionalDataElement data_element) throws XPostilion {
//        AdditionalData data = getAdditionalData();
//        if (data == null)
//            data = new AdditionalData();
//        data.addAdditionalDataElement(data_element);
//        putAdditionalData(data);
//    }
//
//    public AdditionalData getAdditionalData() throws XPostilion {
//        String field_63 = getField(63);
//        if (field_63 == null)
//            return null;
//        AdditionalData additional_data = new AdditionalData();
//        additional_data.fromMsg(field_63);
//        return additional_data;
//    }
//
//    public void putAddData(String tagId, String tagData) throws XPostilion {
//        AdditionalDataElement add_data_elem = new AdditionalDataElement();
//        add_data_elem.putField("table_id", tagId);
//        add_data_elem.putField("data", tagData);
//        addAdditionalDataElement(add_data_elem);
//    }
//
//    public String getAddData(String tagId) throws XPostilion {
//        if (!isFieldSet(63))
//            return null;
//        AdditionalData addData = getAdditionalData();
//        AdditionalDataElement elem = addData.getFirstElementWithId(tagId);
//        return (elem == null) ? null : elem.getField("data");
//    }
//
//    public String getAddDataHex(String tagId) throws XPostilion {
//        String data = getAddData(tagId);
//        return (data == null) ? null : Transform.fromBinToHex(data);
//    }
//
//    public final byte[] toMsg() throws XPostilion {
//        if (this.tpdu != null) {
//            byte[] tpdu_data = this.tpdu.toMsg();
//            byte[] iso_data = super.toMsg();
//            byte[] data = new byte[tpdu_data.length + iso_data.length];
//            System.arraycopy(tpdu_data, 0, data, 0, tpdu_data.length);
//            System.arraycopy(iso_data, 0, data, tpdu_data.length, iso_data.length);
//            return data;
//        }
//        return super.toMsg();
//    }
//
//    public String toString(int field_nr) {
//        if (field_nr == 63 && isFieldSet(63))
//            try {
//                String field_63 = getField(63);
//                StringBuffer sb = new StringBuffer();
//                sb.append(super.toString(field_nr));
//                sb.append("\n");
//                AdditionalData data = new AdditionalData();
//                data.fromMsg(field_63);
//                AdditionalDataElement[] elements = data.getAdditionalDataElements();
//                AdditionalDataElement[] arr$ = elements;
//                int len$ = elements.length;
//                for (int i$ = 0; i$ < len$; i$++) {
//                    AdditionalDataElement add_element = arr$[i$];
//                    sb.append("\t[Field 63] 63.");
//                    sb.append(add_element.getField("table_id"));
//                    sb.append(" [");
//                    String elem_data = add_element.getField("data");
//                    sb.append(Transform.fromBinToHex(elem_data));
//                    sb.append("]");
//                    sb.append("\n");
//                }
//                return sb.toString();
//            } catch (Exception var11) {
//                return super.toString(field_nr);
//            }
//
//        if (field_nr == 127) {
//            String s = this.priv_bits.toString();
//            int len = s.length();
//            if (len > 0) {
//                s = s.substring(0, len - 1);
//            }
//
//            return s;
//        } else {
//            return super.toString(field_nr);
//        }
////        return super.toString(field_nr);
//    }
//
//    static {
//        try {
//            template = new Template(4, 0, 4, 0);
//            template.putFieldFormatter(2, new Formatter(LengthFormatter.getVarBcd(2, 19), FieldFormatter.getBcd(false, 15), Validator.getAns(), FieldSensitizer.getPan()));
//            template.putFieldFormatter(35, new Formatter(LengthFormatter.getVarBcd(2, 37), FieldFormatter.getBcd(false, 15), Validator.getAns(), FieldSensitizer.getTrack2()));
//            template.putFieldFormatter(37, new Formatter(LengthFormatter.getFixed(12), FieldFormatter.getNone(), Validator.getAns()));
//            template.putFieldFormatter(48, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone(), FieldSensitizer.getAll()));
//            template.putFieldFormatter(54, new Formatter(LengthFormatter.getVarBcd(3, 120), FieldFormatter.getNone(), Validator.getNone()));
//            template.putFieldFormatter(55, new Formatter(LengthFormatter.getVarBcd(3, 255), FieldFormatter.getNone(), Validator.getNone(), FieldSensitizer.getAll()));
//            template.putFieldFormatter(60, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
//            template.putFieldFormatter(61, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
//            template.putFieldFormatter(62, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
//            template.putFieldFormatter(63, new Formatter(LengthFormatter.getVarBcd(3, 999), FieldFormatter.getNone(), Validator.getNone()));
//        } catch (Exception var1) {
//            EventRecorder.recordEvent(EventRecorder.constructEventRecord(var1));
//            System.exit(1);
//        }
//    }
//
//    public void putStructuredData(StructuredData value) throws XPostilion {
//        this.priv_bits.putStructuredData(value);
//    }
//
//    public StructuredIccData getStructuredIccData() throws XPostilion {
//        return this.priv_bits.getStructuredIccData();
//    }
//
//    public void putStructuredIccData(StructuredIccData value) throws XPostilion {
//        this.priv_bits.putStructuredIccData(value);
//    }
//}
//
