package com.nmbz.gwenyaplus.connections;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:27 AM
 */

import com.nmbz.gwenyaplus.IsoValidation.HypercomIso;
import org.apache.commons.lang3.exception.ExceptionUtils;
import postilion.realtime.sdk.message.bitmap.Iso8583;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.UUID;
import java.util.logging.Logger;

public class PostilionRequestSender {

    private static Logger logger = Logger.getLogger(PostilionRequestSender.class.getName());

    public Iso8583 postToPostilion(byte[] _msg_to_transmit, String messageType) throws Exception {
        logger.info("messageType : " + messageType);
        HypercomIso iso8583 = new HypercomIso();
        ApiPostilionConfig.init();
        SocketConn sc = new SocketConn();
        Socket socket = sc.getConnection();
        OutputStream outputStream = null;
        InputStream inputStream = null;
        long startTime = System.currentTimeMillis();
        long rspTime = 0L;
        logger.info("1 : ");
        try {
            outputStream = socket.getOutputStream();
            outputStream.write(_msg_to_transmit);
            inputStream = socket.getInputStream();
            byte resultBuff[] = new byte[0];
            byte buff[] = new byte[ApiPostilionConfig.expectedRespLen];
            int k = -1;
            logger.info("A : ");
            socket.setSoTimeout(1000 * ApiPostilionConfig.readTimeOut);
            logger.info("B : ");
            while ((k = inputStream.read(buff, 0, buff.length)) > -1) {
                logger.info("C : ");
                byte tbuff[] = new byte[resultBuff.length + k];
                logger.info("D : ");
                System.arraycopy(resultBuff, 0, tbuff, 0, resultBuff.length);
                logger.info("E : ");
                System.arraycopy(buff, 0, tbuff, resultBuff.length, k);
                logger.info("F : ");
                resultBuff = tbuff;
                logger.info("G : ");
                if (inputStream.available() == 0) {
                    logger.info("H : ");
                    break;
                }
                logger.info("I : ");
            }
            logger.info("2 : ");

            rspTime = System.currentTimeMillis() - startTime;
            if (resultBuff.length > 2) {
                byte tbuff[] = new byte[resultBuff.length - 2];
                System.arraycopy(resultBuff, 2, tbuff, 0, resultBuff.length - 2);
                iso8583.fromMsg(tbuff, 0);
                System.out.println("Response : " + iso8583.toString());
          //     iso8583 = (HypercomIso)iso8583;
                logger.info((new StringBuilder("################Postilion Response####################\n"))
                            .append(iso8583.toString()).toString());
            }
            outputStream.flush();
        } catch (Exception e) {
            logger.info("3 : ");

            logger.severe(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[]{":" + UUID.randomUUID().toString(), ":SYSTEM", ":SYSTEM", ":Postilion Integration Service", ":EXCEPTION", ":PROCESS", ":Postilion Connection...", ":" + ExceptionUtils.getStackTrace(e)}));
        } finally {
            logger.info("4 : ");

            logger.info("################Postilion Connection closing####################");
            try {
                outputStream.close();
                inputStream.close();
                sc.closeSocket(socket);
            } catch (IOException e2) {
                logger.severe(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[]{":" + UUID.randomUUID().toString(), ":SYSTEM", ":SYSTEM", ":Postilion Integration Service", ":EXCEPTION", ":PROCESS", ":Postilion Connection...", ":" + ExceptionUtils.getStackTrace(e2)}));
            }
        }
        return iso8583;
    }
}
