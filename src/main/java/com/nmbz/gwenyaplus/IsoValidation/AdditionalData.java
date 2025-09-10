package com.nmbz.gwenyaplus.IsoValidation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:23 AM
 */


import com.nmbz.gwenyaplus.IsoValidation.AdditionalDataElement;
import java.util.ArrayList;
import postilion.realtime.sdk.message.LengthFormatter;
import postilion.realtime.sdk.message.Validator;
import postilion.realtime.sdk.message.stream.IStreamFormatter;
import postilion.realtime.sdk.message.stream.StreamFormatterContainer;
import postilion.realtime.sdk.message.stream.StreamFormatterFieldVar;
import postilion.realtime.sdk.message.stream.StreamFormatterRepeat;
import postilion.realtime.sdk.message.stream.StreamMessage;
import postilion.realtime.sdk.message.stream.XStreamBase;
import postilion.realtime.sdk.util.convert.Transform;

public class AdditionalData extends StreamMessage {
    private static final int MAX_LEN = 9999;

    private static IStreamFormatter stream;

    public AdditionalData() {
        super(9999, stream);
    }

    public void addAdditionalDataElement(AdditionalDataElement element) throws XStreamBase {
        if (element != null) {
            int len_existing = 0;
            AdditionalDataElement[] existing_elements = getAdditionalDataElements();
            if (existing_elements != null)
                len_existing = existing_elements.length;
            AdditionalDataElement[] new_elements = new AdditionalDataElement[len_existing + 1];
            if (len_existing > 0)
                System.arraycopy(existing_elements, 0, new_elements, 0, len_existing);
            new_elements[len_existing] = element;
            putAdditionalDataElements(new_elements);
        }
    }

    public AdditionalDataElement[] getAdditionalDataElements() throws XStreamBase {
        StreamMessage[] elements = getRepeatField("additional_data");
        if (elements != null && elements.length != 0) {
            ArrayList<AdditionalDataElement> v = new ArrayList<>();
            int num_elems;
            for (num_elems = 0; num_elems < elements.length; num_elems++) {
                StreamMessage elem = elements[num_elems];
                if (elem == null)
                    break;
                String elem_str = elem.getField("elements");
                AdditionalDataElement add_data_elem = new AdditionalDataElement();
                add_data_elem.fromMsg(elem_str);
                v.add(add_data_elem);
            }
            if (v.isEmpty())
                return null;
            num_elems = v.size();
            AdditionalDataElement[] a = new AdditionalDataElement[num_elems];
            for (int i = 0; i < num_elems; i++)
                a[i] = v.get(i);
            return a;
        }
        return null;
    }

    public AdditionalDataElement getFirstElementWithId(String table_id) throws XStreamBase {
        AdditionalDataElement[] elements = getAdditionalDataElements();
        for (int i = 0; i < elements.length; i++) {
            AdditionalDataElement elem = elements[i];
            String t_id = elem.getField("table_id");
            if (t_id.equals(table_id))
                return elem;
        }
        return null;
    }

    public void putAdditionalDataElements(AdditionalDataElement[] elements) throws XStreamBase {
        if (elements != null && elements.length != 0) {
            StreamMessage[] repeat_fields = new StreamMessage[elements.length];
            for (int i = 0; i < elements.length; i++) {
                StreamMessage new_msg = new StreamMessage(9999, repeat_stream_container);
                byte[] elem = elements[i].toMsg();
                new_msg.putField("elements", Transform.getString(elem));
                repeat_fields[i] = new_msg;
            }
            putRepeatField("additional_data", repeat_fields);
        } else {
            clearRepeatField("additional_data");
        }
    }

    static {
    }

    private static StreamFormatterContainer repeat_stream_container = new StreamFormatterContainer();

    static {
        StreamFormatterFieldVar additional_data_element = new StreamFormatterFieldVar("elements", Validator.getNone(), LengthFormatter.getVarBcd(4, 9999), true);
        repeat_stream_container.add(additional_data_element);
        StreamFormatterContainer container = new StreamFormatterContainer();
        container.add(new StreamFormatterRepeat("additional_data", 100, repeat_stream_container));
        stream = container;
    }
}
