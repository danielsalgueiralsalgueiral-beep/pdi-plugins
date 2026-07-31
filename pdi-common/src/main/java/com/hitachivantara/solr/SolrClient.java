package com.hitachivantara.solr;

import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * HTTP Solr client wrapper implementing {@link SolrConnection}.
 */
public class SolrClient implements SolrConnection<HttpSolrClient> {

    private static final Logger LOGGER = LoggerFactory.getLogger(SolrClient.class);
    private HttpSolrClient httpSolrClient;

    @Override
    public void connect(String url, int timeout, int socketTimeout) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        httpSolrClient = new HttpSolrClient.Builder(url)
                .withConnectionTimeout(timeout)
                .withSocketTimeout(socketTimeout)
                .build();
        LOGGER.info("Initialized HttpSolrClient for URL: {}", url);
    }

    @Override
    public HttpSolrClient getClient() {
        return httpSolrClient;
    }

    /**
     * Closes the HTTP Solr client and releases resources.
     */
    public void close() {
        if (httpSolrClient != null) {
            try {
                httpSolrClient.close();
                LOGGER.info("HttpSolrClient closed");
            } catch (Exception e) {
                LOGGER.warn("Error closing HttpSolrClient: {}", e.getMessage());
            }
        }
    }
}
