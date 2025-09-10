package com.nmbz.gwenyaplus.IsoValidation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:25 AM
 */
import postilion.realtime.sdk.message.Validator;
import postilion.realtime.sdk.message.stream.IStreamFormatter;
import postilion.realtime.sdk.message.stream.StreamFormatterContainer;
import postilion.realtime.sdk.message.stream.StreamFormatterFieldFixed;
import postilion.realtime.sdk.message.stream.StreamMessage;

public class TPDU extends StreamMessage {
    public static IStreamFormatter stream;

    public static final int MIN_REQ_SIZE = 5;

    public static int MAX_REQ_SIZE = 5;

    public TPDU() {
        super(MAX_REQ_SIZE, stream);
    }

    static {
        StreamFormatterFieldFixed streamFormatterFieldFixed1 = new StreamFormatterFieldFixed("Packet type", Validator.getNone(), 1);
        StreamFormatterFieldFixed streamFormatterFieldFixed2 = new StreamFormatterFieldFixed("Src address", Validator.getNone(), 2);
        StreamFormatterFieldFixed streamFormatterFieldFixed3 = new StreamFormatterFieldFixed("Dest address", Validator.getNone(), 2);
        StreamFormatterContainer tpdu_fields = new StreamFormatterContainer();
        tpdu_fields.add((IStreamFormatter)streamFormatterFieldFixed1);
        tpdu_fields.add((IStreamFormatter)streamFormatterFieldFixed2);
        tpdu_fields.add((IStreamFormatter)streamFormatterFieldFixed3);
        stream = (IStreamFormatter)tpdu_fields;
    }
}

