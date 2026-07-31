package com.hitachivantara.hcp.query.result;

public class Status {
    public enum Code { COMPLETE, INCOMPLETE };

    private String _message;
    private Code _code;
    private Integer _totalResults;
    private Integer _results;

    public void setMessage(String inMessage) { _message = inMessage; };
    public void setCode(Code inCode) { _code = inCode; };
    public void setTotalResults(Integer inTotalResults) { _totalResults = inTotalResults; };
    public void setResults(Integer inResults) { _results = inResults; };

    public String getMessage() { return _message; };
    public Code getCode() { return _code; };
    public Integer getTotalResults() { return _totalResults; };
    public Integer getResults() { return _results; };
}
