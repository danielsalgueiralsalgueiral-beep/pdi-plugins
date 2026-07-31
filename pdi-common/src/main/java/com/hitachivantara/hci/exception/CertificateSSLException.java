package com.hitachivantara.hci.exception;

public class CertificateSSLException extends Exception{
    private static final long serialVersionUID = 1L;

    public CertificateSSLException(String msg, Throwable err){
        super(msg,err);
    }
}
