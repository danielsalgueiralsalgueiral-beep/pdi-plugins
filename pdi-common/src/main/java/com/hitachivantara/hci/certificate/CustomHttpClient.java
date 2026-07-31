package com.hitachivantara.hci.certificate;

import com.hitachivantara.hci.exception.HCINotInitializedException;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.params.ConnManagerParams;
import org.apache.http.conn.params.ConnPerRouteBean;
import org.apache.http.conn.scheme.PlainSocketFactory;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.tsccm.ThreadSafeClientConnManager;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpParams;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

/**
 * Custom HttpClient initialization for HCI to trust certificates
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @since 1.0
 * @version 1.0
 */
public class CustomHttpClient {
    private static CloseableHttpClient httpClient;


    /**
     * Start the HTTP client.
     */
    public static CloseableHttpClient initHttpClient() throws HCINotInitializedException {
        // Register the HTTPS scheme.
        SchemeRegistry schemeRegistry = new SchemeRegistry();

        try{
            // The recommended protocol is TLS.
            SSLContext sslcontext = SSLContext.getInstance("TLS");

            // The trust manager used here was created for use with this sample
            // application. For more information about creating trust managers, see
            // http://java.sun.com/j2se/1.5.0/docs/guide/security/jsse/
            // JSSERefGuide.html#TrustManager
            MyX509TrustManager trustMgr = new MyX509TrustManager();

            sslcontext.init(null, new TrustManager[] {trustMgr}, null);
            SSLSocketFactory sslSocketFactory = new SSLSocketFactory(sslcontext);

            // The hostname verifier verifies that the hostname matches the one
            // stored in the X.509 certificate on the server (that is, the SSL
            // server certificate used by the HCI system). You can use
            // AllowAllHostnameVerifier, BrowserCompatHostnameVerifier, or
            // StrictHostnameVerifier. This sample application allows all hostnames.
            sslSocketFactory.setHostnameVerifier(
                    SSLSocketFactory.ALLOW_ALL_HOSTNAME_VERIFIER);

            /*
             * Setup the HTTP and HTTPS Schemes where HTTP points to the generic SocketFactory,
             *  and HTTPS points to the to the SSLSocketFactory we just created.
             */
            schemeRegistry.register(new Scheme("https", sslSocketFactory, 8000));
            schemeRegistry.register(new Scheme("https", sslSocketFactory, 8888));
            schemeRegistry.register(new Scheme("http", PlainSocketFactory.getSocketFactory(), 80 ));

            // Specify any HTTP parameters you want.
            HttpParams params = new BasicHttpParams();
            params.setIntParameter("http.connection.timeout", 60000);

            // This manages a thread-safe pool of connections that are created on
            // first request, then persisted and leased out to subsequent requests.
            ClientConnectionManager connMgr = new ThreadSafeClientConnManager(
                    params, schemeRegistry);
            ConnPerRouteBean connPerRoute = new ConnPerRouteBean(20);

            // total max connections = 200
            ConnManagerParams.setMaxConnectionsPerRoute(params, connPerRoute);
            ConnManagerParams.setMaxTotalConnections(params, 200);

            // Ensure that the connection manager does not block indefinitely in the
            // connection request operation.
            ConnManagerParams.setTimeout(params, 2000); // milleseconds

            // Create the HTTP client.

            httpClient = new DefaultHttpClient(connMgr, params);

            return httpClient;

        } catch (NoSuchAlgorithmException e) {
            throw new HCINotInitializedException("HCI Http Client not initialized",e);
        } catch (KeyManagementException e) {
            throw new HCINotInitializedException("HCI Http Client not initialized",e);
        }
    }

    /**
     * When done with this adapter, shut it down.
     */
    public static void shutdownHttpClient(CloseableHttpClient closeableHttpClient) {
        closeableHttpClient.getConnectionManager().shutdown();
    }
}
