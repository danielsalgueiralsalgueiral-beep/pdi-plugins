package com.hitachivantara.util;

import java.math.BigInteger;

/**
 * Class to decrypt the pdi passwords
 */
public class Decry {

    /**
     * Method to decrypt the password
     * @param str string to decrypt without the Encrypt prefix
     * @return String with the password in plain text
     */
    public static String decryptPassword(String str) {
        if (str == null) {
            return null;
        }
        if (str.length() == 0) {
            return null;
        }
        BigInteger bigInteger = new BigInteger("0933910847463829827159347601486730416058");
        try {
            BigInteger bigInteger1 = new BigInteger(str, 16);
            BigInteger bigInteger2 = bigInteger1.xor(bigInteger);
            return new String(bigInteger2.toByteArray());
        } catch (Exception exception) {
            return null;
        }
    }

    /**
     * Method to encrypt string
     * @param pass The string to be encryptes
     * @return the string encrypted
     */
    public static String encryptedPass(String pass) {
        String str2 = "";
        byte b = 16;
        BigInteger bigInteger = new BigInteger("0933910847463829827159347601486730416058");
        try {
            BigInteger bigInteger1 = new BigInteger(pass.getBytes());
            BigInteger bigInteger2 = bigInteger.xor(bigInteger1);
            return str2 + bigInteger2.toString(b);
        } catch (Exception exception) {
            return null;
        }
    }
}
