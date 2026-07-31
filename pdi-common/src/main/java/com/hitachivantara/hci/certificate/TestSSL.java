package com.hitachivantara.hci.certificate;

import com.hitachivantara.hci.exception.CertificateSSLException;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.UnknownHostException;

/**
 * Class to test if the certificate is in place to connect successfully with the host
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @version 1.0
 * @since 1.0
 */
public class TestSSL {

    /**
     * Test the connection through ssl
     * @param host the host name to validate the connection ex: hci1-st.ngadev.local
     * @param port The host port to test the connection example:8888
     * @return String with the connection status
     * @throws CertificateSSLException
     */
    public static String testCertificate(String host, Integer port) throws CertificateSSLException {
        try {
            SSLSocketFactory sslSocketFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket(host,port);
            SSLParameters sslParameters = new SSLParameters();
            sslParameters.setEndpointIdentificationAlgorithm("HTTPS");
            sslSocket.setSSLParameters(sslParameters);

            InputStream in = sslSocket.getInputStream();
            OutputStream out = sslSocket.getOutputStream();

            // Write a test byte to get a reaction :)
            out.write(1);

            while (in.available() > 0) {
                System.out.print(in.read());
            }
            return "Successfully connected";

        } catch (UnknownHostException e) {
            throw new CertificateSSLException("Connection failed ",e);
        } catch (IOException e) {
            throw new CertificateSSLException("Connection failed ",e);
        }
    }
}
