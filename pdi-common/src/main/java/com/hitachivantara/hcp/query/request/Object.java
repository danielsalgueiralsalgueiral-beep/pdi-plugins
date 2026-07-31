package com.hitachivantara.hcp.query.request;

public class Object extends BaseQueryRequest{

    private String _query;
    private Integer _count;
    private Integer _offset;
    private Boolean _verbose;
    private String _objectProperties;
    private String _sort;
    private String _facets;

    public Object() {};

    /**
     * Alternate constructor that allows to set the object member values.
     * @param inQuery The Lucene query request string to perform
     * @param inCount Number of records to return
     * @param inOffset Start index for returned result subset
     * @param inVerbose Indicate whether the verbose form of object metadata should be returned
     * @param inObjectProperties Comma separated object properties to include in the result set
     * @param inSort Comma separated sort fields for the object records to be returned.
     * @param inFacets Comma separated list of facet names used to filter results
     */
    public Object(String inQuery, Integer inCount, Integer inOffset,
                  Boolean inVerbose, String inObjectProperties,
                  String inSort, String inFacets) {
        _query = inQuery;
        _count = inCount;
        _offset = inOffset;
        _verbose = inVerbose;
        _objectProperties = inObjectProperties;
        _sort = inSort;
        _facets = inFacets;
    }

    /**
     * Getter function for the <code>query</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>String</code> object containing the value.
     */
    public String getQuery() {
        return _query;
    }

    /**
     * Getter function for the <code>count</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>Integer</code> object containing the value.
     */
    public Integer getCount() {
        return _count;
    }

    /**
     * Getter function for the <code>offset</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>Integer</code> object containing the value.
     */
    public Integer getOffset() {
        return _offset;
    }


    /**
     * Getter function for the <code>verbose</code> value set in this object.
     * @return <code>null</code>, if value is not set.  Otherwise, <code>Boolean</code> object containing the value.
     */
    public Boolean getVerbose() {
        return _verbose;
    }

    /**
     * Getter function for the <code>objectProperties</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>String</code> object containing the value.
     */
    public String getObjectProperties() {
        return _objectProperties;
    }

    /**
     * Getter function for the <code>sort</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>String</code> object containing the value.
     */
    public String getSort() {
        return _sort;
    }

    /**
     * Getter function for the <code>facets</code> value set in this object.
     * @return <code>null</code>, if value not set.  Otherwise, <code>String</code> object containing the value.
     */
    public String getFacets() {
        return _facets;
    }

    /**
     * Setter function for the <code>query</code> value for this object.
     * @param inQuery <code>String</code> containing the Lucene query specification.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setQuery(String inQuery)
    {
        _query = inQuery;
    }

    /**
     * Setter function for the <code>count</code> value for this object.
     * @param inCount <code>Integer</code> for the number of records to return for query.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setCount(Integer inCount)
    {
        _count = inCount;
    }

    /**
     * Setter function for the <code>offset</code> value for this object.
     * @param inOffset <code>Integer</code> for the starting record index to return for query.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setOffset(Integer inOffset)
    {
        _offset = inOffset;
    }

    /**
     * Setter function for the <code>verbose</code> member value for this object.
     * @param inVerbose <code>Boolean</code> value for this object.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setVerbose(Boolean inVerbose)
    {
        _verbose = inVerbose;
    }

    /**
     * Setter function for the <code>objectProperties</code> value for this object.
     * @param inObjectProperties <code>String</code> comma separated list of object properties to return in result.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setObjectProperties(String inObjectProperties)
    {
        _objectProperties = inObjectProperties;
    }

    /**
     * Setter function for the <code>sort</code> value for this object.
     * @param inSort <code>String</code> comma separated list of object fields for result sort order.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setSort(String inSort)
    {
        _sort = inSort;
    }

    /**
     * Setter function for the <code>facets</code> value for this object.
     * @param inFacets <code>String</code> comma separated list of facet names used to filter results.
     * <p>If parameter passed in is <code>null</code>, the value is considered <b><i>not</i></b> set.
     */
    public void setFacets(String inFacets)
    {
        _facets = inFacets;
    }
}
