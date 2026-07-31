package com.hitachivantara.hcp;

import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;


public class Hcp {

    private static final Logger LOGGER = LoggerFactory.getLogger(Hcp.class);

    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    private static final int DEFAULT_SOCKET_TIMEOUT = 30000;
    private static final int DEFAULT_REQUEST_TIMEOUT = 5000;
    private static final int MAX_TOTAL_CONNECTIONS = 200;
    private static final int MAX_CONNECTIONS_PER_ROUTE = 50;

    private static final String HTTP_AUTH_HEADER = "Authorization";

    private static transient volatile CloseableHttpClient httpClient;

    private final int connectTimeout;
    private final int socketTimeout;
    private final int requestTimeout;
    private static final String CHARSET_UTF8 = "UTF-8";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_TYPE_XML = "application/xml";

    public Hcp(){
        this(DEFAULT_CONNECT_TIMEOUT, DEFAULT_SOCKET_TIMEOUT, DEFAULT_REQUEST_TIMEOUT);
    }

    public Hcp(int connectTimeout, int socketTimeout, int requestTimeout) {
        this.connectTimeout = connectTimeout;
        this.socketTimeout = socketTimeout;
        this.requestTimeout = requestTimeout;
    }

    public static CloseableHttpClient getHttpClient() {
        return httpClient;
    }

    public void initializeOrGetHttpClient(){
        if (this.httpClient == null) {
            synchronized(this) {
                if (this.httpClient == null) {
                    try {
                        RequestConfig requestConfig = RequestConfig.custom()
                                .setConnectTimeout(this.connectTimeout)
                                .setSocketTimeout(this.socketTimeout)
                                .setConnectionRequestTimeout(this.requestTimeout)
                                .build();

                        // Build SSL context. Behavior depends on the 'trustAllCertificates' config property.
                        SSLContextBuilder sslBuilder = new SSLContextBuilder();
                        boolean trustAll = true;
                        SSLConnectionSocketFactory sslsf;
                        // build SSLContext once
                        if (trustAll) {
                            // WARNING: Trusting all certificates and disabling hostname verification is INSECURE.
                            sslBuilder.loadTrustMaterial(null, (TrustStrategy) (chain, authType) -> true);
                        } else {
                            // Use default trust manager but allow self-signed certs (as before).
                            sslBuilder.loadTrustMaterial(null, new TrustSelfSignedStrategy());
                        }
                        javax.net.ssl.SSLContext sslContext = sslBuilder.build();
                        if (trustAll) {
                            sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);
                        } else {
                            sslsf = new SSLConnectionSocketFactory(sslContext);
                        }

                        // Create a registry that maps the "https" protocol to our SSL factory
                        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                                .register("https", sslsf)
                                .build();

                        PoolingHttpClientConnectionManager connMgr = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
                        connMgr.setMaxTotal(MAX_TOTAL_CONNECTIONS);
                        connMgr.setDefaultMaxPerRoute(MAX_CONNECTIONS_PER_ROUTE);

                        this.httpClient = HttpClients.custom()
                                .setConnectionManager(connMgr)
                                .setDefaultRequestConfig(requestConfig)
                                .setSSLContext(sslContext)
                                .build();
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to create HTTP client: " + e.getMessage());
                    }
                }
            }
        }
    }

    public void closeClient(){
        if (httpClient != null) {
            synchronized(this) {
                if (httpClient != null) {
                    try {
                        httpClient.close();
                        LOGGER.info("HTTP client closed successfully");
                    } catch (IOException e) {
                        LOGGER.warn("Error closing HTTP client: {}", e.getMessage());
                    } finally {
                        httpClient = null;
                    }
                }
            }
        }
    }

    /**
     * Put document into hcp
     * @param hcpUser the hcp username
     * @param hcpPass the hcp password
     * @param hcpURL hcp url
     * @param bytesArray payload in byte array format
     * @return
     * @throws Exception
     */
    public HttpResponse putDocument(String hcpUser, String hcpPass, String hcpURL, byte[] bytesArray) throws Exception {
        if (hcpURL == null || hcpURL.trim().isEmpty()) {
            throw new IllegalArgumentException("HCP URL cannot be null or empty");
        }
        if (bytesArray == null || bytesArray.length == 0) {
            throw new IllegalArgumentException("Document bytes cannot be null or empty");
        }
        if (httpClient == null) {
            throw new IllegalStateException("HTTP client not initialized");
        }

        HttpPut request = new HttpPut(hcpURL);
        try {
            String authHeader = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
            request.setHeader(HTTP_AUTH_HEADER, authHeader);
            request.addHeader("Expect", "100-continue");
            request.addHeader("Accept-Encoding", "identity");

            ByteArrayEntity requestEntity = new ByteArrayEntity(bytesArray);
            request.setEntity(requestEntity);

            return httpClient.execute(request);
        } catch (Exception e) {
            LOGGER.error("Error executing HTTP PUT request to HCP URL '{}': {}", hcpURL, e.getMessage(), e);
            request.abort();
            throw e;
        } finally {
            request.releaseConnection();
        }
    }

    /**
     * Put document into HCP using streaming (for large files)
     * @param hcpUser the hcp username
     * @param hcpPass the hcp password
     * @param hcpURL hcp url
     * @param inputStream payload as input stream
     * @param contentLength the content length (-1 if unknown)
     * @return HttpResponse
     * @throws Exception
     */
    public HttpResponse putDocumentStream(String hcpUser, String hcpPass, String hcpURL,
                                          InputStream inputStream, long contentLength) throws Exception {
        if (hcpURL == null || hcpURL.trim().isEmpty()) {
            throw new IllegalArgumentException("HCP URL cannot be null or empty");
        }
        if (inputStream == null) {
            throw new IllegalArgumentException("Input stream cannot be null");
        }
        if (httpClient == null) {
            throw new IllegalStateException("HTTP client not initialized");
        }

        HttpPut request = new HttpPut(hcpURL);
        try {
            String authHeader = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
            request.setHeader(HTTP_AUTH_HEADER, authHeader);
            request.addHeader("Expect", "100-continue");
            request.addHeader("Accept-Encoding", "identity");

            // Use InputStreamEntity for streaming (no memory buffering)
            // If contentLength is -1, use chunked transfer encoding (for unknown size)
            InputStreamEntity requestEntity = (contentLength > 0)
                    ? new InputStreamEntity(inputStream, contentLength)
                    : new InputStreamEntity(inputStream);
            request.setEntity(requestEntity);

            return httpClient.execute(request);
        } catch (Exception e) {
            LOGGER.error("Error executing HTTP PUT stream request to HCP URL '{}': {}", hcpURL, e.getMessage(), e);
            request.abort();
            throw e;
        } finally {
            request.releaseConnection();
        }
    }

    public CloseableHttpResponse getPayloadAnnotation(String hcpURL, String hcpUser, String hcpPass) throws Exception{
        HttpGet request = new HttpGet(hcpURL);

        if (httpClient == null) {
            throw new IllegalStateException("HTTP client not initialized");
        }
        try {
            String authHeader = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
            request.setHeader(HTTP_AUTH_HEADER, authHeader);
            request.addHeader("Accept-Encoding", "identity");

            return httpClient.execute(request);
        } catch (Exception e) {
            LOGGER.error("Error executing HTTP GET request to HCP URL '{}': {}", hcpURL, e.getMessage(), e);
            request.abort();
            request.releaseConnection();
            throw e;
        }
    }

    /**
     * Perform an HTTP PUT request with XML content.
     *
     * @param url        The URL to PUT to
     * @param xmlContent The XML content to send in the request body
     * @return HTTP status code
     */
    public CloseableHttpResponse putPayloadAnnotation(String url, String xmlContent, String hcpUser, String hcpPass) throws Exception {
        HttpPut request = new HttpPut(url);

        if (httpClient == null) {
            throw new IllegalStateException("HTTP client not initialized");
        }
        try {
            String authHeader = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
            request.setHeader(HTTP_AUTH_HEADER, authHeader);
            request.addHeader(HEADER_CONTENT_TYPE, CONTENT_TYPE_XML);
            request.addHeader("Accept-Encoding", "identity");

            // Set the XML content as the request body
            request.setEntity(new StringEntity(xmlContent, CHARSET_UTF8));

            return httpClient.execute(request);
        } catch (Exception e) {
            LOGGER.error("Error executing HTTP PUT request to HCP URL '{}': {}", url, e.getMessage(), e);
            request.abort();
            request.releaseConnection();
            throw e;
        }
    }


    public InputStream getListDirectory(String dir, String srcHost, String hcpUser, String hcpPass) throws Exception {
        String srcAuth = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
        String url = "https://" + srcHost + "/rest" + dir + "?type=directory"; // list directory [1](https://hitachivantara-my.sharepoint.com/personal/danielsalgueiral_salgueiral_hitachivantara_com/Documents/Microsoft%20Copilot%20Chat%20Files/HCP%20REST%20Developer%20Guide%20v2.1.0.pdf)

        HttpGet req = new HttpGet(url);
        req.addHeader(HTTP_AUTH_HEADER, srcAuth);
        req.addHeader("Accept-Encoding", "identity");
        try (CloseableHttpResponse resp = httpClient.execute(req)) {
            int code = resp.getStatusLine().getStatusCode();
            if (code != 200) throw new IOException("LIST " + url + " -> " + code);
        }
        return null;
    }


    public Map<String, String> head(String url, String auth) throws Exception {
        HttpHead req = new HttpHead(url);
        req.addHeader(HTTP_AUTH_HEADER, auth);
        req.addHeader("Accept-Encoding", "identity");
        try (CloseableHttpResponse resp = httpClient.execute(req)) {
            int code = resp.getStatusLine().getStatusCode();
            if (code != 200) throw new IOException("HEAD " + url + " -> " + code);
            Map<String, String> h = new HashMap<>();
            for (Header hd : resp.getAllHeaders()) h.put(hd.getName(), hd.getValue());
            EntityUtils.consumeQuietly(resp.getEntity());
            return h;
        }
    }

    public CloseableHttpResponse getHeader(String hcpUrl, String hcpUser, String hcpPass) throws Exception {
        String srcAuth = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
        HttpHead httpRequest = new HttpHead(hcpUrl);
        httpRequest.addHeader(HTTP_AUTH_HEADER, srcAuth);
        httpRequest.addHeader("Accept-Encoding", "identity");

        return httpClient.execute(httpRequest);
    }

    /**
     * Check if a custom annotation exists on an HCP object
     * @param objectUrl The full URL of the HCP object
     * @param annotationName The name of the custom annotation to check
     * @param hcpUser HCP username
     * @param hcpPass HCP password
     * @return true if annotation exists (200), false if not (204 or 404)
     * @throws Exception if there's an error communicating with HCP
     */
    public boolean checkAnnotationExists(String objectUrl, String annotationName, String hcpUser, String hcpPass) throws Exception {
        if (objectUrl == null || objectUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Object URL cannot be null or empty");
        }
        if (annotationName == null || annotationName.trim().isEmpty()) {
            throw new IllegalArgumentException("Annotation name cannot be null or empty");
        }
        if (httpClient == null) {
            throw new IllegalStateException("HTTP client not initialized");
        }

        // Build URL with custom metadata query parameters
        String url = objectUrl + "?type=custom-metadata&annotation=" + annotationName;

        HttpHead request = new HttpHead(url);
        try {
            String authHeader = "HCP " + toBase64Encoding(hcpUser) + ":" + toMD5Digest(hcpPass);
            request.setHeader("Authorization", authHeader);
            request.addHeader("Accept-Encoding", "identity");

            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getStatusLine().getStatusCode();

                switch (statusCode) {
                    case 200:
                        // Annotation exists
                        LOGGER.debug("Annotation '{}' exists on object: {}", annotationName, objectUrl);
                        EntityUtils.consumeQuietly(response.getEntity());
                        return true;
                    case 204:
                        // No custom metadata at all on this object
                        LOGGER.debug("No custom metadata on object: {}", objectUrl);
                        EntityUtils.consumeQuietly(response.getEntity());
                        return false;
                    case 404:
                        // Object or annotation not found
                        LOGGER.debug("Object or annotation '{}' not found: {}", annotationName, objectUrl);
                        EntityUtils.consumeQuietly(response.getEntity());
                        return false;
                    default:
                        // Handle other codes (401/403/503, etc.)
                        String errorMsg = String.format("Unexpected status %d checking annotation '%s' on: %s",
                                statusCode, annotationName, objectUrl);
                        LOGGER.warn(errorMsg);
                        EntityUtils.consumeQuietly(response.getEntity());
                        throw new IOException(errorMsg);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error checking annotation '{}' on HCP URL '{}': {}",
                    annotationName, objectUrl, e.getMessage(), e);
            request.abort();
            throw e;
        } finally {
            request.releaseConnection();
        }
    }



    /**
     * Method to encode HCP username to base64
     * @param input
     * @return
     */
    public String toBase64Encoding(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }
        return Base64.getEncoder().encodeToString(input.getBytes());
    }

    /**
     * Method to encrypt MD% hash the hcp password
     * @param input
     * @return
     * @throws Exception
     */
    public String toMD5Digest(String input) throws Exception {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();

            for (byte b : digest) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    hexString.append("0");
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            LOGGER.error("Error computing MD5 digest: {}", e.getMessage(), e);
            throw e;
        }
    }
}
