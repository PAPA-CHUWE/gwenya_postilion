//package com.nmbz.gwenyaplus.IsoValidation;
//
///**
// * Created by IntelliJ IDEA.
// * User: arnoldm
// * Email: arnoldmanyere@gmail.com
// * Phone: +263 779 056 314
// * Date: 11/17/23
// * Time: 2:48 PM
// */
//import java.util.Hashtable;
//import postilion.realtime.sdk.message.FieldFormatter;
//import postilion.realtime.sdk.message.FieldSensitizer;
//import postilion.realtime.sdk.message.IFieldFormatter;
//import postilion.realtime.sdk.message.LengthFormatter;
//import postilion.realtime.sdk.message.Validator;
//import postilion.realtime.sdk.message.bitmap.Formatter;
//import postilion.realtime.sdk.message.bitmap.Iso8583Post;
//import postilion.realtime.sdk.message.bitmap.ValidatorAdditionalAmounts;
//import postilion.realtime.sdk.message.bitmap.ValidatorReplacementAmounts;
//import postilion.realtime.sdk.message.bitmap.ValidatorSignedNumeric;
//import postilion.realtime.sdk.util.XInputParameterError;
//import postilion.realtime.sdk.util.convert.Format;
//import postilion.realtime.sdk.util.convert.Transform;
//
//public class Iso8583PB extends Iso8583Post {
//    protected static Hashtable ht_formatters = new Hashtable();
//    protected static Hashtable tag_sensitizers = new Hashtable();
//    private byte[] xml_binary_data = null;
//
//    public Iso8583PB(byte[] xml_binary_data) {
//        this.xml_binary_data = xml_binary_data;
//    }
//
//    public Iso8583PB(int bitmap_packing, int char_encoding) throws XInputParameterError {
//        this.formatters = this.getFormatters(bitmap_packing, char_encoding);
//        this.priv_bits = new PBPrivBits(bitmap_packing, char_encoding);
//        if (char_encoding == 2) {
//            super.msg_type_formatter = new Formatter(LengthFormatter.getFixed(4), FieldFormatter.getEbcdic(), Validator.getN());
//        }
//
//    }
//
//    public String toString(int field_nr) {
//        String s = super.toString(field_nr);
//        return s.contains("127.025 *ERROR*") ? s.replace("127.025 *ERROR*", "127.025 ") : s;
//    }
//
//    public Iso8583PB() throws XInputParameterError {
//        this.formatters = this.getFormatters(0, 0);
//        this.priv_bits = new PBPrivBits(0, 0);
//    }
//
//    public byte[] getBinaryData() {
//        if (this.xml_binary_data == null) {
//            return super.getBinaryData();
//        } else {
//            String data_string = Transform.getString(this.xml_binary_data);
//            if (data_string.indexOf("<?xml") > -1 && data_string.indexOf("<?xml") < 10) {
//                data_string = data_string.substring(data_string.indexOf("<?xml"));
//            }
//
//            return Transform.getData(Format.toXmlDump(data_string, "", false, tag_sensitizers));
//        }
//    }
//
//    protected Formatter[] getFormatters(int bp, int char_encoding) throws XInputParameterError {
//        String key = bp + String.valueOf(char_encoding);
//        Formatter[] formatters = (Formatter[])((Formatter[])ht_formatters.get(key));
//        if (formatters == null) {
//            IFieldFormatter bitmap_packing;
//            if (char_encoding == 0) {
//                if (bp != 0 && bp != 2) {
//                    bitmap_packing = FieldFormatter.getHex();
//                } else {
//                    bitmap_packing = FieldFormatter.getNone();
//                }
//
//                formatters = new Formatter[this.formatters.length];
//                formatters[0] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getBitmap(bitmap_packing, 8, true), Validator.getNone());
//
//                for(int i = 1; i < this.formatters.length; ++i) {
//                    formatters[i] = this.formatters[i];
//                }
//
//                if (bp == 3) {
//                    formatters[52] = new Formatter(LengthFormatter.getFixed(8), FieldFormatter.getHex(), Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[53] = new Formatter(LengthFormatter.getFixed(48), FieldFormatter.getHex(), Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[128] = new Formatter(LengthFormatter.getFixed(8), FieldFormatter.getHex(), Validator.getNone());
//                }
//            } else {
//                boolean valid_hex = bp == 3 || bp == 1;
//                if (char_encoding == 2 && valid_hex) {
//                    bitmap_packing = FieldFormatter.getHexEbcdic();
//                } else if (char_encoding == 2) {
//                    bitmap_packing = FieldFormatter.getNone();
//                } else if (bp != 0 && bp != 2) {
//                    bitmap_packing = FieldFormatter.getHexEbcdic();
//                } else {
//                    bitmap_packing = FieldFormatter.getEbcdic();
//                }
//
//                IFieldFormatter ebcdic_formatter = FieldFormatter.getEbcdic();
//                ValidatorSignedNumeric signed_numeric_validator = new ValidatorSignedNumeric();
//                ValidatorAdditionalAmounts validator_additional_amounts = new ValidatorAdditionalAmounts();
//                formatters = new Formatter[this.formatters.length];
//                formatters[0] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getBitmap(bitmap_packing, 8, true), Validator.getNone());
//                formatters[2] = new Formatter(LengthFormatter.getVarEbcdic(2, 19), ebcdic_formatter, Validator.getN(), FieldSensitizer.getPan());
//                formatters[3] = new Formatter(LengthFormatter.getFixed(6), ebcdic_formatter, Validator.getN());
//                formatters[4] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[5] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[7] = new Formatter(LengthFormatter.getFixed(10), ebcdic_formatter, Validator.getN());
//                formatters[9] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 8, (byte)48, false, 8), Validator.getN());
//                formatters[11] = new Formatter(LengthFormatter.getFixed(6), ebcdic_formatter, Validator.getN());
//                formatters[12] = new Formatter(LengthFormatter.getFixed(6), ebcdic_formatter, Validator.getN());
//                formatters[13] = new Formatter(LengthFormatter.getFixed(4), ebcdic_formatter, Validator.getN());
//                formatters[14] = new Formatter(LengthFormatter.getFixed(4), ebcdic_formatter, Validator.getN());
//                formatters[15] = new Formatter(LengthFormatter.getFixed(4), ebcdic_formatter, Validator.getN());
//                formatters[16] = new Formatter(LengthFormatter.getFixed(4), ebcdic_formatter, Validator.getN());
//                formatters[18] = new Formatter(LengthFormatter.getFixed(4), ebcdic_formatter, Validator.getN());
//                formatters[22] = new Formatter(LengthFormatter.getFixed(3), ebcdic_formatter, Validator.getN());
//                formatters[23] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 3, (byte)48, false, 3), Validator.getN());
//                formatters[25] = new Formatter(LengthFormatter.getFixed(2), ebcdic_formatter, Validator.getN());
//                formatters[26] = new Formatter(LengthFormatter.getFixed(2), ebcdic_formatter, Validator.getN());
//                formatters[27] = new Formatter(LengthFormatter.getFixed(1), ebcdic_formatter, Validator.getN());
//                formatters[28] = new Formatter(LengthFormatter.getFixed(9), ebcdic_formatter, signed_numeric_validator);
//                formatters[29] = new Formatter(LengthFormatter.getFixed(9), ebcdic_formatter, signed_numeric_validator);
//                formatters[30] = new Formatter(LengthFormatter.getFixed(9), ebcdic_formatter, signed_numeric_validator);
//                formatters[31] = new Formatter(LengthFormatter.getFixed(9), ebcdic_formatter, signed_numeric_validator);
//                formatters[32] = new Formatter(LengthFormatter.getVarEbcdic(2, 11), ebcdic_formatter, Validator.getN());
//                formatters[33] = new Formatter(LengthFormatter.getVarEbcdic(2, 11), ebcdic_formatter, Validator.getN());
//                formatters[35] = new Formatter(LengthFormatter.getVarEbcdic(2, 37), ebcdic_formatter, Validator.getAns(), FieldSensitizer.getTrack2());
//                formatters[37] = new Formatter(LengthFormatter.getFixed(12), ebcdic_formatter, Validator.getAnp());
//                formatters[38] = new Formatter(LengthFormatter.getFixed(6), ebcdic_formatter, Validator.getAnp());
//                formatters[39] = new Formatter(LengthFormatter.getFixed(2), ebcdic_formatter, Validator.getAn());
//                formatters[40] = new Formatter(LengthFormatter.getFixed(3), ebcdic_formatter, Validator.getN());
//                formatters[41] = new Formatter(LengthFormatter.getFixed(8), ebcdic_formatter, Validator.getAns());
//                formatters[42] = new Formatter(LengthFormatter.getFixed(15), ebcdic_formatter, Validator.getAns());
//                formatters[43] = new Formatter(LengthFormatter.getFixed(40), ebcdic_formatter, Validator.getAns());
//                formatters[44] = new Formatter(LengthFormatter.getVarEbcdic(2, 25), ebcdic_formatter, Validator.getAns());
//                formatters[45] = new Formatter(LengthFormatter.getVarEbcdic(2, 76), ebcdic_formatter, Validator.getAns(), FieldSensitizer.getAll());
//                formatters[48] = new Formatter(LengthFormatter.getVarEbcdic(3, 999), ebcdic_formatter, Validator.getAns());
//                formatters[49] = new Formatter(LengthFormatter.getFixed(3), ebcdic_formatter, Validator.getAOrN());
//                formatters[50] = new Formatter(LengthFormatter.getFixed(3), ebcdic_formatter, Validator.getAOrN());
//                formatters[54] = new Formatter(LengthFormatter.getVarEbcdic(3, 120), ebcdic_formatter, validator_additional_amounts);
//                formatters[56] = new Formatter(LengthFormatter.getVarEbcdic(3, 4), ebcdic_formatter, Validator.getAns());
//                formatters[57] = new Formatter(LengthFormatter.getVarEbcdic(3, 3), ebcdic_formatter, Validator.getAns());
//                formatters[58] = new Formatter(LengthFormatter.getVarEbcdic(3, 11), ebcdic_formatter, Validator.getAns());
//                formatters[59] = new Formatter(LengthFormatter.getVarEbcdic(3, 255), ebcdic_formatter, Validator.getAns());
//                formatters[66] = new Formatter(LengthFormatter.getFixed(1), ebcdic_formatter, Validator.getN());
//                formatters[67] = new Formatter(LengthFormatter.getFixed(2), ebcdic_formatter, Validator.getN());
//                formatters[70] = new Formatter(LengthFormatter.getFixed(3), ebcdic_formatter, Validator.getN());
//                formatters[73] = new Formatter(LengthFormatter.getFixed(6), ebcdic_formatter, Validator.getN());
//                formatters[74] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[75] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[76] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[77] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[78] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[79] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[80] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[81] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 10, (byte)48, false, 10), Validator.getN());
//                formatters[82] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[83] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[84] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[85] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 12, (byte)48, false, 12), Validator.getN());
//                formatters[86] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 16, (byte)48, false, 16), Validator.getN());
//                formatters[87] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 16, (byte)48, false, 16), Validator.getN());
//                formatters[88] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 16, (byte)48, false, 16), Validator.getN());
//                formatters[89] = new Formatter(LengthFormatter.getNone(), FieldFormatter.getPad(ebcdic_formatter, 16, (byte)48, false, 16), Validator.getN());
//                formatters[90] = new Formatter(LengthFormatter.getFixed(42), ebcdic_formatter, Validator.getN());
//                formatters[91] = new Formatter(LengthFormatter.getFixed(1), ebcdic_formatter, Validator.getAn());
//                formatters[95] = new Formatter(LengthFormatter.getFixed(42), ebcdic_formatter, new ValidatorReplacementAmounts());
//                formatters[97] = new Formatter(LengthFormatter.getFixed(17), ebcdic_formatter, signed_numeric_validator);
//                formatters[98] = new Formatter(LengthFormatter.getFixed(25), ebcdic_formatter, Validator.getAns());
//                formatters[100] = new Formatter(LengthFormatter.getVarEbcdic(2, 11), ebcdic_formatter, Validator.getN());
//                formatters[101] = new Formatter(LengthFormatter.getVarEbcdic(2, 17), ebcdic_formatter, Validator.getAns());
//                formatters[102] = new Formatter(LengthFormatter.getVarEbcdic(2, 28), ebcdic_formatter, Validator.getAns());
//                formatters[103] = new Formatter(LengthFormatter.getVarEbcdic(2, 28), ebcdic_formatter, Validator.getAns());
//                formatters[118] = new Formatter(LengthFormatter.getVarEbcdic(3, 10), ebcdic_formatter, Validator.getAns());
//                formatters[119] = new Formatter(LengthFormatter.getVarEbcdic(3, 10), ebcdic_formatter, Validator.getAns());
//                formatters[123] = new Formatter(LengthFormatter.getVarEbcdic(3, 15), ebcdic_formatter, Validator.getAns());
//                formatters[125] = new Formatter(LengthFormatter.getVarEbcdic(3, 40), ebcdic_formatter, Validator.getAns());
//                formatters[127] = new Formatter(LengthFormatter.getVarEbcdic(6, 999999), bitmap_packing, Validator.getNone());
//                if (bp == 3) {
//                    formatters[52] = new Formatter(LengthFormatter.getFixed(8), FieldFormatter.getHexEbcdic(), Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[53] = new Formatter(LengthFormatter.getFixed(48), FieldFormatter.getHexEbcdic(), Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[128] = new Formatter(LengthFormatter.getFixed(8), FieldFormatter.getHexEbcdic(), Validator.getNone());
//                } else {
//                    formatters[52] = new Formatter(LengthFormatter.getFixed(8), ebcdic_formatter, Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[53] = new Formatter(LengthFormatter.getFixed(48), ebcdic_formatter, Validator.getNone(), FieldSensitizer.getAll());
//                    formatters[128] = new Formatter(LengthFormatter.getFixed(8), ebcdic_formatter, Validator.getNone());
//                }
//            }
//
//            ht_formatters.put(key, formatters);
//        }
//
//        return formatters;
//    }
//
//    static {
//        tag_sensitizers.put("Field_002", FieldSensitizer.getAll());
//        tag_sensitizers.put("Field_035", FieldSensitizer.getAll());
//        tag_sensitizers.put("Field_045", FieldSensitizer.getAll());
//        tag_sensitizers.put("Field_052", FieldSensitizer.getAll());
//        tag_sensitizers.put("Field_053", FieldSensitizer.getAll());
//        tag_sensitizers.put("Field_127_010", FieldSensitizer.getAll());
//        if (Boolean.getBoolean("postilion.tracing.desensitize_node_data")) {
//            tag_sensitizers.put("Field_127_008", FieldSensitizer.getAll());
//            tag_sensitizers.put("Field_127_009", FieldSensitizer.getAll());
//            tag_sensitizers.put("Field_127_022", FieldSensitizer.getAll());
//        }
//
//    }
//
//    public static class MerchantCategoryCode {
//        public static final String _5542_AUTO_FUEL_DISPENSE = "5542";
//
//        public MerchantCategoryCode() {
//        }
//    }
//
//    public static class MsgType extends postilion.realtime.sdk.message.bitmap.Iso8583Post.MsgType {
//        public static final int _9320_ACQ_FILE_UPDATE_NOTIFICATION = 37664;
//        public static final int _9321_ACQ_FILE_UPDATE_NOTIFICATION_REP = 37665;
//        public static final int _9330_ACQ_FILE_UPDATE_NOTIFICATION_RSP = 37680;
//
//        public MsgType() {
//        }
//    }
//
//    public static class CharacterEncoding {
//        public static final int ASCII = 0;
//        public static final int EBCDIC = 1;
//        public static final int PURE_EBCDIC = 2;
//
//        public CharacterEncoding() {
//        }
//    }
//
//    public static class BitmapPacking {
//        public static final int _0_NONE_127_NONE = 0;
//        public static final int _0_HEX_127_HEX = 1;
//        public static final int _0_NONE_127_HEX = 2;
//        public static final int ALL_HEX = 3;
//
//        public BitmapPacking() {
//        }
//    }
//}
