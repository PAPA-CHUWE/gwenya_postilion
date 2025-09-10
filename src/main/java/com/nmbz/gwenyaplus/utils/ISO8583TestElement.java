package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/25/23
 * Time: 2:05 PM
 */
import org.apache.jmeter.testbeans.TestBean;

/** Marker interface for GUI classes plus some common constants
 */
public interface ISO8583TestElement extends TestBean {
    int RESPONSE_CODE_FIELD_NO = 39,
            PIN_FIELD_NO = 52,
            KSN_FIELD_NO = 53,
            ICC_FIELD_NO = 55,
            MAC_FIELD_NO = 64;

    // JMeter config properties names:
    String CHANNEL_RECONNECT_DELAY = "jmeter.iso8583.channelReconnectDelay",
            Q2_DEPLOY_DIR = "jmeter.iso8583.q2DeployDir",
            Q2_STARTUP_TIMEOUT = "jmeter.iso8583.q2StartupTimeout",
            Q2_PACKAGER_LOGGING = "jmeter.iso8583.q2PackagerLogging",
            INCOMING_CONNECTION_TIMEOUT = "jmeter.iso8583.incomingConnectionTimeout",
            ARQC_INPUT_TAGS = "jmeter.iso8583.arqcInputTags",
            FULL_IAD_CVNS = "jmeter.iso8583.arqcFromFullIADForCVNs",
            BINARY_FIELD_TAGS = "jmeter.iso8583.binaryFieldTags",
            KSN_DESCRIPTOR = "jmeter.iso8583.ksnDescriptor";

    String DELIMITER_REGEX = "[,;:. ]+";
}