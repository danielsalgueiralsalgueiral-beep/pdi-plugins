package com.hitachivantara.hci.exception;

/**
 * Exception class to handle the initialization of the HCI http client
 *
 * @author <a href="mailto:danielsalgueiral.salgueiral@hitachivantara.com">dsalgueiral</a>
 * @since 1.0
 * @version 1.0
 */
public class HCINotInitializedException extends Exception{

    /**
     * Contructor that returns to super with the error message and the Throwable error to have more detail
     * @param msg
     * @param err
     */
    public HCINotInitializedException(String msg, Throwable err){
        super(msg,err);
    }

    /**
     * Contructor that returns to super with the error message
     * @param msg
     */
    public HCINotInitializedException(String msg){
        super(msg);
    }
}
