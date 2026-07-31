package com.hitachivantara.solr;

import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrInputDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class Solr {
    /** Logger for this class */
    private static final Logger LOGGER = LoggerFactory.getLogger(Solr.class);
    private SolrConnection<?> solrConnection;
    private Object solrClient; // Can be CloudSolrClient or HttpSolrClient

    private Collection<SolrInputDocument> solrBulkUpdateQueue;
    private final Object bulkUpdateLock = new Object();

    private static final int BULK_UPDATE_BATCH_SIZE = 1000;

    // Store connection parameters for creating collection-specific clients
    private String baseUrl;
    private int connectionTimeout;
    private int socketTimeout;
    private boolean useZK;

    public Solr(){
        this.solrBulkUpdateQueue = new ArrayList<>();
    }

    public void initializeSolrConnection(String zkUse, String timeoutStr, String socketTimeoutStr, String zkUrl, String solrUrl){
        try {
            this.useZK = Boolean.parseBoolean(zkUse != null ? zkUse : "false");
            this.connectionTimeout = parseIntOrDefault(timeoutStr, 300000);
            this.socketTimeout = parseIntOrDefault(socketTimeoutStr, 300000);

            if (this.useZK) {
                if (zkUrl == null || zkUrl.trim().isEmpty()) {
                    throw new IllegalStateException("Property 'zk.url' is required when 'zk.useZK' is true");
                }
                this.baseUrl = zkUrl;
                ZkClient zkClientImpl = new ZkClient();
                zkClientImpl.connect(zkUrl, this.connectionTimeout, this.socketTimeout);
                this.solrConnection = zkClientImpl;
                this.solrClient = zkClientImpl.getClient();
            } else {
                if (solrUrl == null || solrUrl.trim().isEmpty()) {
                    throw new IllegalStateException("Property 'solr.url' is required when 'zk.useZK' is false");
                }
                this.baseUrl = solrUrl;
                SolrClient httpClientImpl = new SolrClient();
                httpClientImpl.connect(solrUrl, this.connectionTimeout, this.socketTimeout);
                this.solrConnection = httpClientImpl;
                this.solrClient = httpClientImpl.getClient();
            }
        } catch (Exception e) {
            LOGGER.error("Failed to initialize Solr connection", e);
            throw new IllegalStateException("Solr connection initialization failed", e);
        }
    }

    public SolrQuery buildSolrQuery(String solrQuery, String nmRows, String defaultFields){

        int pageSize = parseIntOrDefault(nmRows,40000);

        SolrQuery queryParams = new SolrQuery();
        queryParams.setQuery(solrQuery);
        queryParams.setSort("HCI_id", SolrQuery.ORDER.asc);
        queryParams.setRows(pageSize);
        queryParams.setFields(defaultFields);
        queryParams.setRequestHandler("/select");
        return queryParams;
    }

    public QueryResponse executeSolrQuery(SolrQuery query, String indexName) throws IOException, SolrServerException {

        if (solrClient == null) {
            throw new IllegalStateException("Solr client is not initialized. Call initializeSolrConnection() first.");
        }

        if (solrClient instanceof CloudSolrClient) {
            return ((CloudSolrClient) solrClient).query(indexName, query);
        } else if (solrClient instanceof HttpSolrClient) {
            return ((HttpSolrClient) solrClient).query(indexName, query);
        } else {
            throw new IllegalStateException("Unknown Solr client type: " + (solrClient == null ? "null" : solrClient.getClass().getName()));
        }
    }

    public void closeSolrConnection() {
        try {
            if (solrConnection instanceof ZkClient) {
                ((ZkClient) solrConnection).close();
            } else if (solrConnection instanceof SolrClient) {
                ((SolrClient) solrConnection).close();
            }
            LOGGER.info("Solr connection closed successfully");
        } catch (Exception e) {
            LOGGER.warn("Error closing Solr connection", e);
        }
    }

    private int parseIntOrDefault(String value, int defaultVal) {
        if (value == null) return defaultVal;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    public void updateMigrationIndex(SolrInputDocument sdoc, String indexName){
        synchronized (bulkUpdateLock) {
            solrBulkUpdateQueue.add(sdoc);
            LOGGER.debug("Added document to bulk update queue. Queue size: {}", solrBulkUpdateQueue.size());

            // Flush if batch size reached
            if (solrBulkUpdateQueue.size() >= BULK_UPDATE_BATCH_SIZE) {
                flushSolrBulkUpdates(indexName);
            }
        }
    }

    /**
     * Flushes accumulated Solr documents to the index in bulk
     */
    public void flushSolrBulkUpdates(String indexName) {
        if (solrBulkUpdateQueue.isEmpty()) {
            LOGGER.debug("No documents to flush in bulk update queue");
            return;
        }

        try {

            if (solrClient instanceof CloudSolrClient) {
                ((CloudSolrClient) solrClient).add(indexName, solrBulkUpdateQueue);
                ((CloudSolrClient) solrClient).commit(indexName);
            } else if (solrClient instanceof HttpSolrClient) {
                // For HttpSolrClient, create a collection-specific client for updates
                HttpSolrClient collectionClient = getCollectionSpecificClient(indexName);
                try {
                    collectionClient.add(solrBulkUpdateQueue);
                    collectionClient.commit();
                } finally {
                    collectionClient.close();
                }
            } else {
                throw new IllegalStateException("Unknown Solr client type: " + solrClient.getClass().getName());
            }

            int flushedCount = solrBulkUpdateQueue.size();
            solrBulkUpdateQueue.clear();
            LOGGER.info("Successfully flushed {} documents to Solr index '{}'", flushedCount, indexName);
        } catch (SolrServerException | IOException e) {
            LOGGER.error("Error flushing bulk updates to Solr: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to flush bulk Solr updates", e);
        }
    }

    /**
     * Creates a collection-specific HttpSolrClient for operations that require collection in URL
     */
    private HttpSolrClient getCollectionSpecificClient(String collection) {
        if (baseUrl == null) {
            throw new IllegalStateException("Base URL not initialized");
        }

        // Build collection-specific URL
        String collectionUrl = baseUrl.endsWith("/") ? baseUrl + collection : baseUrl + "/" + collection;

        LOGGER.debug("Creating collection-specific HttpSolrClient for URL: {}", collectionUrl);

        return new HttpSolrClient.Builder(collectionUrl)
                .withConnectionTimeout(connectionTimeout)
                .withSocketTimeout(socketTimeout)
                .build();
    }
}
