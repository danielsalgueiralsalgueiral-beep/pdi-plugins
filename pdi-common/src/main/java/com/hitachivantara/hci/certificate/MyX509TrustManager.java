package com.hitachivantara.hci.certificate;

import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

/**
 * Class that implements our X509TrustManager
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @since 1.0
 * @version 1.0
 */
public class MyX509TrustManager implements X509TrustManager {

    /*
     * The default X509TrustManager returned by SunX509.  We'll delegate
     * decisions to it, and fall back to the logic in this class if the
     * default X509TrustManager doesn't trust it.
     */
    private X509TrustManager standardTrustManager = null;

    public MyX509TrustManager() {
    }

    public MyX509TrustManager(KeyStore keystore)
            throws NoSuchAlgorithmException, KeyStoreException {
        super();
        TrustManagerFactory factory =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init(keystore);
        TrustManager[] trustmanagers = factory.getTrustManagers();
        if (trustmanagers.length == 0) {
            throw new NoSuchAlgorithmException("no trust manager found");
        }
        this.standardTrustManager = (X509TrustManager)trustmanagers[0];
    }

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        standardTrustManager.checkClientTrusted(chain,authType);
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        if ((chain != null) && (chain.length == 1)) {
            chain[0].checkValidity();
        } else {
            standardTrustManager.checkServerTrusted(chain,authType);
        }
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        if (this.standardTrustManager == null){
            return null;
        }
        return this.standardTrustManager.getAcceptedIssuers();
    }
}
