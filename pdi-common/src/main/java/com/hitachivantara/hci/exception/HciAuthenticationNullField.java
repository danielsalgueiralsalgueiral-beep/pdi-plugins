package com.hitachivantara.hci.exception;

/**
 * Exception class to handle the validation of the HCIAuthentication object builder
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @since 1.0
 * @version 1.0
 */
public class HciAuthenticationNullField extends Exception{
    private static final long serialVersionUID = 1L;

    /**
     * Contructor that returns to super the error message and the Throwable error to have more detail
     * @param errorMessage
     * @param err
     */
    public HciAuthenticationNullField(String errorMessage, Throwable err){
        super(errorMessage, err);
    }

    /**
     * Constructor that returns to super the error message
     * @param errorMessage
     */
    public HciAuthenticationNullField(String errorMessage){
        super(errorMessage);
    }
}
