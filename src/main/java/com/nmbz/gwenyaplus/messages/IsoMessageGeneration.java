package com.nmbz.gwenyaplus.messages;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:31 AM
 */
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.utils.ByteDataFormatterUtil;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.lang3.RandomStringUtils;
import postilion.realtime.sdk.message.bitmap.Iso8583Post;
import postilion.realtime.sdk.message.bitmap.StructuredData;
import postilion.realtime.sdk.util.DateTime;
import postilion.realtime.sdk.util.convert.Pack;

public class IsoMessageGeneration {
    private static final Logger logger = Logger.getLogger(IsoMessageGeneration.class.getName());

    String cardAccptor = "Mobile Banking Econet  Harare       ZWZW";

    public byte[] cardBlock(NMBZApiRequest nmbzApiRequest) {
        logger.info("Card Management Message 7105 \n" + nmbzApiRequest);
        try {
            Map reqMap = nmbzApiRequest.getRequestBody();
            String cardNumber = reqMap.get("cardNumber").toString().trim().replaceAll(" ", "");
            Iso8583Post msg = new Iso8583Post();
            msg.putMsgType(800);
            msg.putField(2, cardNumber);
            msg.putField(3, "920000");
            msg.putField(4, "000000000000");
            msg.putField(7, (new DateTime()).get("MMddhhmmss"));
            msg.putField(11, RandomStringUtils.randomNumeric(6));
            msg.putField(12, (new DateTime()).get("hhmmss"));
            msg.putField(13, (new SimpleDateFormat("MMdd")).format(new Date()));
            msg.putField(15, (new DateTime()).get("MMdd"));
            msg.putField(18, "6011");
            msg.putField(22, "000");
            msg.putField(25, "00");
            msg.putField(26, "00");
            msg.putField(32, "421158");
            msg.putField(33, "421158");
            msg.putField(37, "0000" + RandomStringUtils.randomNumeric(4) + (new DateTime()).get("mmss"));
            msg.putField(41, "NMB00001");
            msg.putField(42, "007000000000001");
            msg.putField(43, Pack.resize(this.cardAccptor, 40, ' ', true));
            msg.putField(49, "840");
            msg.putField(59, (new DateTime()).get("MMddhhmmss"));
            msg.putField(91, "2");
            msg.putField(100, "421158");
            msg.putField(101, "CARD_MANAGEMENT");
            msg.putField(123, "210401212114017");
            msg.putPrivField(2, RandomStringUtils.randomNumeric(12) + (new DateTime()).get("MMddhhmmss") + RandomStringUtils.randomAlphanumeric(4));

//            StructuredData sd = new StructuredData();
//            sd.put("Fees", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><fees><feeAmount><amount>28000</amount><contra>DEBIT</contra></feeAmount><fee><amount>28000</amount><amountType>TRAN</amountType><contra>DEBIT</contra><description>POS purchase below 1000</description><feeConfigId>22</feeConfigId><feeType>FIXED</feeType><type>FEE</type></fee></fees>");
//            sd.put("Postilion:MetaData", "14Fees111");
//            sd.put("IccData", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><IccData><IccRequest><ApplicationInterchangeProfile>1800</ApplicationInterchangeProfile><ApplicationTransactionCounter>02A2</ApplicationTransactionCounter><Cryptogram>B0D33C12343C962A</Cryptogram><TransactionCurrencyCode>932</TransactionCurrencyCode><TerminalCountryCode>716</TerminalCountryCode><TransactionType>00</TransactionType><AmountAuthorized>000000000423</AmountAuthorized><AmountOther>000000000000</AmountOther><IssuerApplicationData>0FA501A201C0000000000000000000000F010000000000000000000000000000</IssuerApplicationData><UnpredictableNumber>6FB00D0D</UnpredictableNumber><CvmList>0000000000000000020102031F03</CvmList><CvmResults>020300</CvmResults><ApplicationIdentifier>A0000007790000</ApplicationIdentifier><TerminalType>22</TerminalType><TransactionDate>231006</TransactionDate><TerminalVerificationResult>8080040800</TerminalVerificationResult><TransactionSequenceCounter>00000000</TransactionSequenceCounter><TerminalCapabilities>E068C8</TerminalCapabilities><TerminalApplicationVersionNumber>0000</TerminalApplicationVersionNumber><CryptogramInformationData>80</CryptogramInformationData><InterfaceDeviceSerialNumber>00052017</InterfaceDeviceSerialNumber></IccRequest></IccData>");
//            msg.putStructuredData(sd);
            logger.info("Request ISO8583 message\n" + msg.toString());
            byte[] iso8385Message = ByteDataFormatterUtil.byteHeaderPacket(msg.toMsg());
            return iso8385Message;
        } catch (Exception e) {
            e.printStackTrace();
            logger.log(Level.FINE, "Exception            : " + e.getMessage());
            return null;
        }
    }
}

