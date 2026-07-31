package com.hitachivantara.hci.entity.hci;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({
        "results"
})

public class RawQueryFields {
    @JsonProperty("results")
    private List<QueryResult> results;

    @JsonProperty("results")
    public List<QueryResult> getResults() {
        return results;
    }

    @JsonProperty("results")
    public void setResults(List<QueryResult> results) {
        this.results = results;
    }
}
