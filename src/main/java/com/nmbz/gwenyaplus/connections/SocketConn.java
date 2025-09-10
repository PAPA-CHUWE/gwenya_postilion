package com.nmbz.gwenyaplus.connections;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:28 AM
 */
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SocketConn {
    private static Socket socket;
    private static Logger logger = Logger.getLogger(SocketConn.class.getName());

    public Socket getConnection() {
        if (socket == null) {
            logger.info("Connecting to Postilion ...");
            createConnection();
        } else {
            logger.info("Connection exists - " + socket.getInetAddress() + ":" + socket.getPort());
            try {
                socket.close();
                createConnection();
            } catch (IOException e) {
                logger.log(Level.FINER, "IO Exception Getting Connection {0}", e);
            }
        }
        return socket;
    }

    public void createConnection() {
        try {
            InetAddress server = InetAddress.getByName(ApiPostilionConfig.serverIpAddress);

            logger.info("Connecting to server address:" + server.getHostAddress() + " server port: "

                    + ApiPostilionConfig.serverPort);
            socket = new Socket(server.getHostAddress(), ApiPostilionConfig.serverPort);

            logger.info("<<<<<<<<<<<<<<<<<<<<<<----CONNECTED TO POSTILION---->>>>>>>>>>>>>>>>>>>> ");
        } catch (UnknownHostException e) {
            e.printStackTrace();
            logger.log(Level.FINER, "<<<<<<<<<<<<<<<FAILED to connect to Postilion on>>>>>>>>>>>>>>>>>>>>  {0}",
                    ApiPostilionConfig.serverIpAddress);
            logger.log(Level.FINER,
                    "<<<<<<<<<<<<<<<Unknown Host Exception When Creating Connection>>>>>>>>>>>>>>>>>>>>>>>{0}", e);
        } catch (IOException e) {
            e.printStackTrace();
            logger.log(Level.FINER,
                    "<<<<<<<<<<<<<<<IO Host Exception When Creating Connection>>>>>>>>>>>>>>>>>>>>>>> {0}", e);
        }
    }

    public void closeSocket(Socket socket) {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
