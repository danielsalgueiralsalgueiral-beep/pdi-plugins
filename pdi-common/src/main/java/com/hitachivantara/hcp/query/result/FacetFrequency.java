package com.hitachivantara.hcp.query.result;

public class FacetFrequency {
    private String _value;
    private Integer _count;

    String getValue() { return _value; };
    void setValue(String inValue) { _value = inValue; };

    Integer getCount() { return _count; };
    void setCount(Integer inCount) { _count = inCount; };
}
