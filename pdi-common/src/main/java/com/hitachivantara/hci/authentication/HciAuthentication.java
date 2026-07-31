package com.hitachivantara.hci.authentication;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hitachivantara.hci.certificate.CustomHttpClient;
import com.hitachivantara.hci.entity.hci.HCIToken;
import com.hitachivantara.hci.exception.HCINotInitializedException;
import com.hitachivantara.hci.exception.HciAuthenticationNullField;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Class to handle the HCI Authentication
 * <p>
 * HCI use OAuth (https://en.wikipedia.org/wiki/OAuth)framework to generate access tokens. The process works as follows:
 * 1. Request an access token
 * Once you have a user account, you need to request an authentication token from the system.
 * To do this, you send an HTTP POST request to the /auth/oauth endpoint on the application you're using.
 * </p>
 *
 * Example with curl command
 * <pre>{@code
 *  curl -ik -X POST https:// (https://)<system-hostname>:8000/auth/oauth/ \ -d grant_type=password \
 * -d username=<your-username> \
 * -d password=<your-password> \
 * -d scope=* \
 * -d client_secret=hci-client \
 * -d client_id=hci-client \
 * -d realm=<security-realm-name-for-an-identity-provider-added-to-HCI>
 *  }</pre>
 *
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @version 1.0
 * @since 1.0
 */
public class HciAuthentication {
    private final String hostname;
    private final String port;
    private final String grantType;
    private final String username;
    private final String password;
    private final String scope;
    private final String clientSecret;
    private final String clientId;
    private final String realm;

    /**
     * HciAutentication contructor
     *
     * @param builder A builder parameter
     */
    private HciAuthentication(Builder builder) {
        this.hostname = builder.hostname;
        this.port = builder.port;
        this.grantType = builder.grantType;
        this.username = builder.username;
        this.password = builder.password;
        this.scope = builder.scope;
        this.clientSecret = builder.clientSecret;
        this.clientId = builder.clientId;
        this.realm = builder.realm;
    }

    public String getHostname() {
        return hostname;
    }

    public String getPort() {
        return port;
    }

    public String getGrantType() {
        return grantType;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getScope() {
        return scope;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getClientId() {
        return clientId;
    }

    public String getRealm() {
        return realm;
    }

    /**
     * Initialize the SSL http client
     * @return ClosebleHttpClient {@link CustomHttpClient#initHttpClient()}
     * @throws HCINotInitializedException
     */
    public CloseableHttpClient initializeHttpClient() throws HCINotInitializedException {
        return CustomHttpClient.initHttpClient();
    }

    /**
     * Gets the Hci Token needed for the backup/restore operations
     * @param httpClient ClosebleHttpClient can be otained as {@link HciAuthentication#initializeHttpClient()}
     * @return {@link HCIToken}
     * @throws IOException
     * @throws HCINotInitializedException
     */
    public HCIToken getHciToken(CloseableHttpClient httpClient) throws IOException, HCINotInitializedException {
        ObjectMapper objectMapper = new ObjectMapper();
        HttpPost httpPost = new HttpPost("https://" + hostname + ":" + port + "/auth/oauth/");
        final List<NameValuePair> params = new ArrayList<NameValuePair>();
        params.add(new BasicNameValuePair("grant_type", grantType));
        params.add(new BasicNameValuePair("username", username));
        params.add(new BasicNameValuePair("password", password));
        params.add(new BasicNameValuePair("scope", scope));
        params.add(new BasicNameValuePair("client_secret", clientSecret));
        params.add(new BasicNameValuePair("client_id", clientId));
        params.add(new BasicNameValuePair("realm", realm));
        httpPost.setEntity(new UrlEncodedFormEntity(params));


        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            HttpEntity entity = response.getEntity();
            HCIToken hciToken = objectMapper.readValue(entity.getContent(), HCIToken.class);
            hciToken.setStatusCode(response.getStatusLine().getStatusCode());
            hciToken.setHciAddress("https://" + hostname + ":" + port);
            EntityUtils.consumeQuietly(entity);
            return hciToken;
        }


    }

    /**
     * Builder class for create the HCI Authentication object
     * Need to have some validations in the creation of the object
     */
    public static class Builder {
        private String hostname;
        private String port;
        private String grantType;
        private String username;
        private String password;
        private String scope;
        private String clientSecret;
        private String clientId;
        private String realm;

        public Builder() {
        }

        public Builder hostname(String hostname) throws HciAuthenticationNullField {
            if (hostname == null) {
                throw new HciAuthenticationNullField("The hostname must not be null");
            }
            this.hostname = hostname;
            return this;
        }

        public Builder port(String port) {
            if (port == null) {
                port = "8000";
            }
            this.port = port;
            return this;
        }

        public Builder grantType(String grantType) {
            if (grantType == null) {
                grantType = "password";
            }
            this.grantType = grantType;
            return this;
        }

        public Builder username(String username) throws HciAuthenticationNullField {
            if (username == null) {
                throw new HciAuthenticationNullField("The Username must not be null");
            }
            this.username = username;
            return this;
        }

        public Builder password(String password) throws HciAuthenticationNullField {
            if (password == null) {
                throw new HciAuthenticationNullField("The Password must not be null");
            }
            this.password = password;
            return this;
        }

        public Builder scope(String scope) {
            if (scope == null) {
                scope = "*";
            }
            this.scope = scope;
            return this;
        }

        public Builder clientSecret(String clientSecret) {
            if (clientSecret == null) {
                clientSecret = "hci-client";
            }
            this.clientSecret = clientSecret;
            return this;
        }

        public Builder clientId(String clientId) {
            if (clientId == null) {
                clientId = "hci-client";
            }
            this.clientId = clientId;
            return this;
        }

        public Builder realm(String realm) {
            if (realm == null) {
                realm = "local";
            }
            this.realm = realm;
            return this;
        }

        public HciAuthentication build() throws IllegalStateException {
            return new HciAuthentication(this);
        }

    }
}