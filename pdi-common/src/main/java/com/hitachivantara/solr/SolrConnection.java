package com.hitachivantara.solr;

/**
 * Interface for Solr client implementation
 * @param <T>
 */
public interface SolrConnection<T> {
    /**
     * method to connect to SOLR
     * @param url
     * @param timeout
     * @param socketTimeout
     */
    void connect(String url, int timeout, int socketTimeout);

    /**
     * Method to return the Solr client
     * @return solr client implementation
     */
    T getClient();
}
