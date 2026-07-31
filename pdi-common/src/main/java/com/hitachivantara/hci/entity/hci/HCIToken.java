package com.hitachivantara.hci.entity.hci;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "access_token",
        "expires_in"
})
public class HCIToken {
    @JsonProperty("access_token")
    private String access_token;
    @JsonProperty("expires_in")
    private Integer expires_in;

    private Integer statusCode;
    private String hciAddress;

    /**
     * No args constructor for use in serialization
     *
     */
    public HCIToken(){}

    public HCIToken(String accessToken, Integer expiresIn) {
        super();
        this.access_token = accessToken;
        this.expires_in = expiresIn;
    }
    @JsonProperty("access_token")
    public String getAccess_token() {
        return access_token;
    }

    public Integer getStatusCode(){
        return this.statusCode;
    }
    @JsonProperty("access_token")
    public void setAccess_token(String access_token) {
        this.access_token = access_token;
    }
    @JsonProperty("expires_in")
    public Integer getExpires_in() {
        return expires_in;
    }
    @JsonProperty("expires_in")
    public void setExpires_in(Integer expires_in) {
        this.expires_in = expires_in;
    }

    public String getHciAddress() {
        return hciAddress;
    }

    public void setStatusCode(Integer statusCode){
        this.statusCode=statusCode;
    }

    public void setHciAddress(String hciAddress) {
        this.hciAddress = hciAddress;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(HCIToken.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
        sb.append("accessToken");
        sb.append('=');
        sb.append(((this.access_token == null)?"<null>":this.access_token));
        sb.append(',');
        sb.append("expiresIn");
        sb.append('=');
        sb.append(((this.expires_in == null)?"<null>":this.expires_in));
        sb.append(',');
        if (sb.charAt((sb.length()- 1)) == ',') {
            sb.setCharAt((sb.length()- 1), ']');
        } else {
            sb.append(']');
        }
        return sb.toString();
    }
}
