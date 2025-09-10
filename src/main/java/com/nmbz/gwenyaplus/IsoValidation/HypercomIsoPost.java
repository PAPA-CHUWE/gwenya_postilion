package com.nmbz.gwenyaplus.IsoValidation;

import postilion.realtime.sdk.eventrecorder.EventRecorder;
import postilion.realtime.sdk.message.FieldFormatter;
import postilion.realtime.sdk.message.FieldSensitizer;
import postilion.realtime.sdk.message.LengthFormatter;
import postilion.realtime.sdk.message.Validator;
import postilion.realtime.sdk.message.bitmap.Formatter;
import postilion.realtime.sdk.message.bitmap.Iso8583Post;
import postilion.realtime.sdk.util.DateTime;
import postilion.realtime.sdk.util.XPostilion;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/20/23
 * Time: 2:41 PM
 */
public class HypercomIsoPost extends Iso8583Post {

    TPDU tpdu;
    static int tpdu_len = 0;
    public DateTime date_time;
    protected static Template template = null;

    public HypercomIsoPost() {
        this.date_time = new DateTime();
    }

    public HypercomIsoPost(Template t) {
        super(true);
        this.tpdu = null;
        if (tpdu_len >= 5) {
            this.tpdu = new TPDU();
        }
    }

    public TPDU getTPDU() {
        return this.tpdu;
    }


    public void setTPDU(String tpdu_str) throws Exception {
        this.tpdu.fromMsg(tpdu_str);
    }

    public void setTPDU(TPDU p_tpdu) throws Exception {
        this.tpdu = p_tpdu;
    }

    public static void setTPDULength(int p_tpdu_len) {
        if (p_tpdu_len >= 5)
            tpdu_len = p_tpdu_len;
    }

    public final byte[] toMsg() throws XPostilion {
        if (this.tpdu != null) {
            byte[] tpdu_data = this.tpdu.toMsg();
            byte[] iso_data = super.toMsg();
            byte[] data = new byte[tpdu_data.length + iso_data.length];
            System.arraycopy(tpdu_data, 0, data, 0, tpdu_data.length);
            System.arraycopy(iso_data, 0, data, tpdu_data.length, iso_data.length);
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

}
