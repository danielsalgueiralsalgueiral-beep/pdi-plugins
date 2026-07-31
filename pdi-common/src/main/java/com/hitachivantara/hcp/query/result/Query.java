package com.hitachivantara.hcp.query.result;

public class Query {
    private Long _start;
    private Long _end;
    private String _expression;

    public Long getStart() { return _start; };
    public Long getEnd() { return _end; };
    public String getExpression() { return _expression; };

    public void setStart(Long inStart) { _start = inStart; };
    public void setEnd(Long inEnd) { _end = inEnd; };
    public void setExpression(String inExpression) { _expression = inExpression; };
}
