package com.nmbz.gwenyaplus.utils;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import org.apache.jmeter.config.ConfigTestElement;
import org.apache.jmeter.samplers.AbstractSampler;
import org.apache.jmeter.samplers.Entry;
import org.apache.jmeter.samplers.SampleResult;
import org.apache.jmeter.testbeans.TestBean;
import org.apache.jmeter.testbeans.TestBeanHelper;
import org.apache.jmeter.testelement.TestElement;
import org.apache.jmeter.testelement.property.*;
import org.jpos.iso.*;
import org.jpos.q2.iso.QMUX;
import org.jpos.util.NameRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/25/23
 * Time: 1:18 PM
 */
public class ISO8583Sampler extends AbstractSampler implements ISO8583TestElement, TestBean, Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger log = LoggerFactory.getLogger(ISO8583Sampler.class);
    public static final String CONFIGKEY = "configKey";
    public static final String HEADER = "header";
    public static final String TRAILER = "trailer";
    public static final String FIELDS = "fields";
    public static final String TIMEOUT = "timeout";
    public static final String RCFIELD = "responseCodeField";
    public static final String RCSUCCESS = "successResponseCode";
//    protected ISO8583Config config = new ISO8583Config();
    protected ISO8583Component component = new ISO8583Component();
    protected transient MessageBuilder builder = new MessageBuilder();
    protected transient ISOMsg response;
    private transient boolean prepared = false;

    public ISO8583Sampler() {
    }

//    public boolean applies(ConfigTestElement configElement) {
//        if (!(configElement instanceof ISO8583TestElement)) {
//            return false;
//        } else if (!(configElement instanceof ISO8583Config)) {
//            return true;
//        } else {
//            String connectionReference = this.getConfigKey();
//            if (connectionReference != null && !connectionReference.isEmpty()) {
//                boolean keyMatch = connectionReference.equals(((ISO8583Config)configElement).getConfigKey());
//                log.debug((keyMatch ? "Applying" : "Disregarding") + " {} for sampler {}", configElement.getName(), this.getName());
//                return keyMatch;
//            } else {
//                return true;
//            }
//        }
//    }

//    public void addTestElement(TestElement el) {
//        if (el instanceof ISO8583Config) {
//            log.debug("Applying config '{}'", el.getName());
//            this.config.addConfigElement((ISO8583Config)el);
//            this.builder.packager(this.config.createPackager());
//        } else if (el instanceof ISO8583Component) {
//            log.debug("Applying component '{}'", el.getName());
//            this.component.merge((ISO8583Component)el);
//        } else {
//            super.addTestElement(el);
//        }
//
//    }

    public void clearTestElementChildren() {
        TestBeanHelper.prepare(this);
        this.prepared = true;
    }

//    public void setRunningVersion(boolean runningVersion) {
//        super.setRunningVersion(runningVersion);
//        this.config.setRunningVersion(runningVersion);
//        this.component.setRunningVersion(runningVersion);
//    }
//
//    public void recoverRunningVersion() {
//        super.recoverRunningVersion();
//        this.config.recoverRunningVersion();
//        this.component.recoverRunningVersion();
//        this.prepared = false;
//    }

//    public SampleResult sample(Entry entry) {
//        SampleResult result = new SampleResult();
//        result.setSampleLabel(this.getName());
//        result.setDataType("text");
//        ISOMsg request = this.getRequest();
//        result.setRequestHeaders("Host: " + this.config.getHost() + "\nPort: " + this.config.getPort());
//        result.setSamplerData(MessagePrinter.asString(request, true));
//
//        byte[] bytes;
//        byte[] header;
//        try {
//            byte[] bytes = request.pack();
//            bytes = request.getHeader();
//            header = request.getTrailer();
//            log.debug("Packed request '{}'", ISOUtil.byte2hex(bytes));
//            result.setSentBytes((long)bytes.length + (long)(bytes != null ? bytes.length : 0) + (long)(header != null ? header.length : 0));
//        } catch (ISOException var13) {
//            log.error("Packager error on request '{}'. Check config! {}", this.getName(), var13.toString());
//        }
//
//        log.debug("sampleStart");
//        result.sampleStart();
//
//        label163: {
//            SampleResult var17;
//            try {
//                try {
//                    this.response = this.sendRequest(request);
//                    break label163;
//                } catch (NameRegistrar.NotFoundException | ISOException var14) {
//                }
//
//                log.error(var14 instanceof ISOException ? "Send failed {}" : "Incorrect configuration {}", var14.toString(), var14);
//                result.setResponseMessage(var14.toString());
//                var17 = result;
//            } finally {
//                log.debug("sampleEnd");
//                result.sampleEnd();
//            }
//
//            return var17;
//        }
//
//        if (this.response == null) {
//            if (this.getTimeout() == 0) {
//                result.setResponseMessage("No response");
//                result.setSuccessful(true);
//            } else {
//                result.setResponseMessage("Timeout");
//            }
//
//            return result;
//        } else {
//            result.setSuccessful(true);
//            result.setResponseMessageOK();
//            String rcField = this.getResponseCodeField();
//            if (rcField != null && !rcField.isEmpty()) {
//                String rc = this.response.getString(rcField);
//                result.setResponseCode(rc);
//                String success = this.getSuccessResponseCode();
//                if (success != null && !success.isEmpty() && Arrays.stream(success.split("[,;:. ]+")).noneMatch((s) -> {
//                    return s.equals(rc);
//                })) {
//                    result.setSuccessful(false);
//                    result.setResponseMessage("Unexpected response code");
//                }
//            }
//
//            result.setResponseData(MessagePrinter.asString(this.response, true), (String)null);
//
//            try {
//                bytes = this.response.pack();
//                header = this.response.getHeader();
//                byte[] trailer = this.response.getTrailer();
//                log.debug("Packed response '{}'", ISOUtil.byte2hex(bytes));
//                result.setHeadersSize((header != null ? header.length : 0) + (trailer != null ? trailer.length : 0));
//                result.setBodySize((long)bytes.length);
//            } catch (ISOException var12) {
//                log.error("Packager error on response '{}'. Check config! {}", this.getName(), var12.toString());
//            }
//
//            return result;
//        }
//    }

//    protected ISOMsg sendRequest(ISOMsg request) throws ISOException, NameRegistrar.NotFoundException {
//        MUX mux = this.config.getMux();
//        return mux.request(request, (long)this.getTimeout());
//    }

    protected ISOMsg buildRequest() {
        try {
            this.builder.define(this.getFields());
        } catch (ISOException var2) {
            log.error("Fields incorrect - {}", var2.toString());
        }

        return this.builder.header(this.getHeader()).trailer(this.getTrailer()).getMessage();
    }

    public ISOMsg getRequest() {
        return this.buildRequest();
    }

    public ISOMsg getResponse() {
        return this.response;
    }

    public void addField(String id, String value) {
        this.addField(id, value, "");
    }

    public void addField(String id, String value, String tag) {
        this.component.addField(new MessageField(id, value, tag));
    }

    public void removeField(String id) {
        this.component.removeField(id);
    }

    public String getConfigKey() {
        return this.getPropertyAsString("configKey");
    }

    public void setConfigKey(String configKey) {
        this.setProperty(new StringProperty("configKey", configKey));
    }

    public String getHeader() {
        return this.getPropertyAsString("header");
    }

    public void setHeader(String header) {
        if (!this.prepared) {
            this.setProperty("header", header);
        }

    }

    public String getTrailer() {
        return this.getPropertyAsString("trailer");
    }

    public void setTrailer(String trailer) {
        if (!this.prepared) {
            this.setProperty("trailer", trailer);
        }

    }

    public Collection<MessageField> getFields() {
        return this.component.getFields();
    }

    public void setFields(Collection<MessageField> fields) {
        if (!this.prepared) {
            this.component.setFields(fields);
        }

    }

    public int getTimeout() {
        return this.getPropertyAsInt("timeout");
    }

    public void setTimeout(int timeout) {
        this.setProperty(new IntegerProperty("timeout", timeout));
    }

    public String getResponseCodeField() {
        return this.getPropertyAsString("responseCodeField");
    }

    public void setResponseCodeField(String responseCodeField) {
        this.setProperty("responseCodeField", responseCodeField);
    }

    public String getSuccessResponseCode() {
        return this.getPropertyAsString("successResponseCode");
    }

    public void setSuccessResponseCode(String successResponseCode) {
        this.setProperty("successResponseCode", successResponseCode);
    }

    @Override
    public SampleResult sample(Entry entry) {
        return null;
    }
}
