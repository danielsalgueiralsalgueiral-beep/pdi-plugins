package com.hitachivantara.hcp.query.request;

public class QueryRequest extends BaseQueryRequest{
    private Operation _operation;
    private java.lang.Object _object;

    // Constructors
    public QueryRequest() {}; // Uninitialized request

    public QueryRequest(java.lang.Object inObjectRequest) { _object = inObjectRequest; };
    public QueryRequest(Operation inOperationRequest) { _operation = inOperationRequest; };

    public java.lang.Object getObject() { return _object; }
    public void setObject(java.lang.Object inObject) { _object = inObject; };

    public Operation getOperation() { return _operation; }
    public void setObject(Operation inOperation) { _operation = inOperation; };
}
