package com.hitachivantara.hci.certificate;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Need more aditional work the idea is to add the cert to the default keystore
 */
public class KeyStoreUtils {

    public static void extractPublicCert(String host, Integer port) throws NoSuchAlgorithmException, KeyManagementException, IOException, CertificateException, KeyStoreException, InvalidAlgorithmParameterException {
        char[] password = "changeit".toCharArray();
        // Create a trust manager that does not validate certificate chains
        TrustManager[] allTrustManagers = buildAllTrustManagers();
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, allTrustManagers, new SecureRandom());

        // Open socket, handshake, get certs
        SSLSocket socket = (SSLSocket) sc.getSocketFactory().createSocket(host, port);
        socket.startHandshake();
        Certificate[] certs = socket.getSession().getPeerCertificates();
        KeyStore keyStore = loadKeyStore();
        keyStore.setCertificateEntry(host,certs[0]);
        PKIXParameters params = new PKIXParameters(keyStore);
        Set<TrustAnchor> trustAnchors = params.getTrustAnchors();
        List<Certificate> certificates = trustAnchors.stream()
                .map(TrustAnchor::getTrustedCert)
                .collect(Collectors.toList());

    }

    private static KeyStore loadKeyStore() throws IOException, KeyStoreException, CertificateException, NoSuchAlgorithmException {
        String relativeCacertsPath = "/lib/security/cacerts".replace("/", File.separator);
        String filename = System.getProperty("java.home") + relativeCacertsPath;
        FileInputStream is = new FileInputStream(filename);

        KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
        String password = "changeit";
        keystore.load(is, password.toCharArray());

        return keystore;
    }

    private static TrustManager[] buildAllTrustManagers() {

        return new TrustManager[] {
                new X509TrustManager() {

                    @Override
                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }

                    @Override
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {
                    }

                    @Override
                    public void checkServerTrusted(X509Certificate[] certs, String authType) throws CertificateEncodingException {
                    }

                }
        };
    }

}
