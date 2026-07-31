package com.hitachivantara.solr;

import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Zookeeper-backed Solr client wrapper implementing {@link SolrConnection}.
 */
public class ZkClient implements SolrConnection<CloudSolrClient> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ZkClient.class);
    private CloudSolrClient client;

    /**
     * Connects to Solr cluster via Zookeeper
     * @param url zk.url property (comma separated host:port[/chroot])
     * @param timeout zk.timeout property
     * @param socketTimeout zk.socketTimeout property
     */
    @Override
    public void connect(String url, int timeout, int socketTimeout) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("Zookeeper URL cannot be null or empty");
        }
        // CloudSolrClient.Builder expects a list of zk hosts
        List<String> hosts = Arrays.asList(url.split(","));
        client = new CloudSolrClient.Builder(hosts, Optional.empty())
                .withConnectionTimeout(timeout)
                .withSocketTimeout(socketTimeout)
                .build();
        LOGGER.info("Initialized CloudSolrClient with zk hosts: {}", hosts);
    }

    /**
     * Returns the CloudSolrClient
     * @return CloudSolrClient instance
     */
    @Override
    public CloudSolrClient getClient() {
        return client;
    }

    /**
     * Closes the CloudSolrClient and releases resources.
     */
    public void close() {
        if (client != null) {
            try {
                client.close();
                LOGGER.info("CloudSolrClient closed");
            } catch (Exception e) {
                LOGGER.warn("Error closing CloudSolrClient: {}", e.getMessage());
            }
        }
    }
}
