package com.nmbz.gwenyaplus.IsoValidation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:24 AM
 */
import postilion.realtime.sdk.message.Validator;
import postilion.realtime.sdk.message.stream.IStreamFormatter;
import postilion.realtime.sdk.message.stream.StreamFormatterContainer;
import postilion.realtime.sdk.message.stream.StreamFormatterFieldFixed;
import postilion.realtime.sdk.message.stream.StreamFormatterFieldVar;
import postilion.realtime.sdk.message.stream.StreamMessage;

public class AdditionalDataElement extends StreamMessage {
    static final int MAX_ELEM_LEN = 9999;

    private static IStreamFormatter stream;

    public AdditionalDataElement() {
        super(9999, stream);
    }

    static {
        StreamFormatterFieldFixed streamFormatterFieldFixed = new StreamFormatterFieldFixed("table_id", Validator.getAns(), 2);
        StreamFormatterFieldVar streamFormatterFieldVar = new StreamFormatterFieldVar("data", Validator.getNone(), 1000, false);
        StreamFormatterContainer container = new StreamFormatterContainer();
        container.add((IStreamFormatter)streamFormatterFieldFixed);
        container.add((IStreamFormatter)streamFormatterFieldVar);
        stream = (IStreamFormatter)container;
    }
}

