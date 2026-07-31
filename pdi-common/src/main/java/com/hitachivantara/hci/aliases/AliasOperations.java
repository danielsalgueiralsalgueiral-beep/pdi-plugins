package com.hitachivantara.hci.aliases;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hitachivantara.hci.entity.hci.Aliases;
import com.hitachivantara.hci.entity.hci.HCIToken;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
public class AliasOperations {

    private static CloseableHttpClient closeableHttpClient;

    /**
     * Method to get all the index aliases from the HCI
     *
     * <p>
     *     Status Code:
     *     200 - successful operation
     *
     * </p>
     *
     * @param httpClient the httpclient
     * @param hciToken the hci token
     * @return CloseableHttpResponse
     * @throws URISyntaxException
     * @throws IOException
     */
    public static CloseableHttpResponse getListHciAliases(CloseableHttpClient httpClient, HCIToken hciToken) throws URISyntaxException, IOException {
        URI uri = new URI(hciToken.getHciAddress()+"/api/workflow/aliases");
        HttpGet httpGet = new HttpGet(uri);
        httpGet.setHeader(HttpHeaders.ACCEPT,"application/json");
        httpGet.setHeader(HttpHeaders.AUTHORIZATION, "Bearer "+hciToken.getAccess_token());

        return httpClient.execute(httpGet);
    }

    /**
     * Because of the PDI Java class was needed to do the json parser here
     * @param httpClient
     * @param hciToken
     * @return
     * @throws URISyntaxException
     * @throws IOException
     */
    public static List<Aliases> getAliasesIndexObj(CloseableHttpClient httpClient, HCIToken hciToken) throws URISyntaxException, IOException {
        List<Aliases> aliasesList = new ArrayList<>();
        try(CloseableHttpResponse response = AliasOperations.getListHciAliases(httpClient,hciToken)) {

            if (200 == (int) (response.getStatusLine().getStatusCode())) {
                ObjectMapper objectMapper = new ObjectMapper();
                HttpEntity entity = response.getEntity();
                aliasesList = objectMapper.readValue(entity.getContent(), new TypeReference<List<Aliases>>() {});
                EntityUtils.consumeQuietly(entity);
                return aliasesList;
            }
        }
        return aliasesList;
    }
}
