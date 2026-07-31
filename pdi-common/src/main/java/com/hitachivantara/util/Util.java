package com.hitachivantara.util;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.http.Header;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Util {

    /**
     * To escape the xml char entities
     *
     * @param string
     * @return
     */
    public static String scapeXMLEntities(String string) {
        return StringEscapeUtils.escapeXml11(string);
    }

    /**
     * Method to unescae xml entities
     * @param string
     * @return
     */
    public static String unescapeXMLEntities(String string){ return StringEscapeUtils.unescapeXml(string);}

    /**
     * Checks if the string have Carriage Return, Tab and new lines
     *
     * @param originalString
     * @return
     */
    public static boolean haveCarriageReturn(String originalString) {
        return originalString.contains("\r") || originalString.contains("\n") || originalString.contains("\t");
    }

    /**
     * Removes the Carriage Return, Tab and new lines from String
     *
     * @param originalString
     * @return
     */
    public static String replaceCarriageReturn(String originalString) {
        originalString = originalString.replaceAll("[\r\n\t]", "");
        return originalString;
    }

    /**
     * Returns the value of a Header from a Header Array for a given key
     * For ETag headers, strips the --gzip suffix added by Apache HttpClient during automatic decompression
     *
     * @param responseHeaderArray
     * @param key
     * @return
     */
    public static String getValueFromHeaders(Header[] responseHeaderArray,String key) {
        for (Header objHeader : responseHeaderArray) {
            if (objHeader.getName().equalsIgnoreCase(key)) {
                String value = objHeader.getValue().replaceAll("\"", "").toUpperCase();
                // Remove --gzip suffix added by HttpClient when it decompresses content
                if (value.endsWith("--GZIP")) {
                    value = value.substring(0, value.length() - 6);
                }
                return value;
            }
        }
        return "";
    }

    /**
     * Returns a Map with all the existing annotations in the payloadMetadata
     *
     * @param payloadMetadata
     * @return
     */
    public static Map<String,String> getAnnotationMap(String payloadMetadata){
        Map<String, String> annotMap = new HashMap<>();

        //get the distinct annotation names
        Pattern pattern = Pattern.compile("<(\\w+)([^>]*)annot=\"([^\"]+)\"([^>]*)>(.*?)</\\1>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(payloadMetadata);

        while (matcher.find()) {
            if(matcher.groupCount() > 4) {
                //get the elements
                String tagName = matcher.group(1).trim();
                String annotName = matcher.group(3);
                String content = matcher.group(5);
                // Add to the map
                annotMap.put(annotName, annotMap.getOrDefault(annotName, "<metadata>") + "<" + tagName + ">" + content + "</" + tagName + ">");
            }
        }

        // Close the metadata tags
        for (Map.Entry<String, String> entry : annotMap.entrySet()) {
            annotMap.put(entry.getKey(), entry.getValue() + "</metadata>");
        }
        return annotMap;
    }

    /**
     * Returns a Map with all the existing Hashes in the migrationPlatformAuditTrail
     *
     * @param payloadMetadata
     * @return
     */
    public static Map<String,String> getAuditHashesFromXML(String payloadMetadata){

        payloadMetadata = payloadMetadata.replaceAll("\\sannot=\"[\\w]+[-_]*[\\w]*\"", "");
        Map<String, String> hashMap = new HashMap<>();
        String[] xmlSections = {"legacyArchiveSourceMetadata", "migrationPlatformEnrichedMetadata", "notes"};

        //get all Hashes from payloadMetadata
        for (String xmlSection : xmlSections) {
            String regex = new StringBuilder().append("<").append(xmlSection).append(".*?</").append(xmlSection).append(">").toString();
            Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
            Matcher matcher = pattern.matcher(payloadMetadata);

            if (matcher.find()) {
                String xmlSectionHash = Util.getMD5Hash(matcher.group());
                hashMap.put(xmlSection,xmlSectionHash);
            }
        }
        return hashMap;
    }
    /**
     * Returns a Map with all the existing Hashes in the migrationPlatformAuditTrail
     *
     * @param payloadMetadata
     * @return
     */
    public static Map<String,String> getAuditHashesFromAuditTrail(String payloadMetadata){
        Map<String, String> auditHashesMap = new HashMap<>();

        //get the migrationPlatformAuditTrail from the whole payloadXML
        String regex = "<migrationPlatformAuditTrail.*?</migrationPlatformAuditTrail>";
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(payloadMetadata);
        String auditTrailTag="";

        if (matcher.find()) {
            auditTrailTag = matcher.group();

            //get all the hashes inside
            regex = "<(\\w+)(?:\\s+[^>]*?(?:hash|Hash)=\"([^\"]*)\"[^>]*)?/>";
            pattern = Pattern.compile(regex);
            matcher = pattern.matcher(auditTrailTag);

            while (matcher.find()) {
                if(matcher.groupCount() > 1) {
                    String tagName = matcher.group(1);
                    String hashValue = matcher.group(2);
                    auditHashesMap.put(tagName, hashValue);
                }
            }
        }
        return auditHashesMap;
    }
    public static String addOrReplaceAudit(String payloadMetadata,String auditSection,String hash,String processId,String instanceId, String revision){

        String newAudit = new StringBuilder().append("<").append(auditSection).append(" hash=\"").append(hash).append("\" processId=\"").append(processId).append("\" processInstanceId=\"").append(instanceId).append("\" revision=\"").append(revision).append("\" />").toString();
        String regex = "(<migrationPlatformAuditTrail[^>]*>)(.*?)(</migrationPlatformAuditTrail>)";
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(payloadMetadata);

        if (matcher.find()) {
            String before = payloadMetadata.substring(0, matcher.start(2));
            String content = matcher.group(2);
            String after = payloadMetadata.substring(matcher.end(2));

            // Check if mpUBSAAudit exists
            String auditRegex = new StringBuilder().append("<").append(auditSection).append("[^>]*>").toString();
            Pattern auditPattern = Pattern.compile(auditRegex);
            Matcher auditMatcher = auditPattern.matcher(content);

            if (auditMatcher.find()) {
                // Replace existing auditSection
                content = auditMatcher.replaceAll(newAudit);
            } else {
                // Add new auditSection
                content += newAudit;
            }
            return before + content + after;
        }
        return "";
    }

    /**
     * Method to generate the MD5 hash
     *
     * @param input
     * @return
     */
    public static String getMD5Hash(String input) {
        try {
            // Create MessageDigest instance for MD5
            MessageDigest md = MessageDigest.getInstance("MD5");

            // Add input bytes to digest
            md.update(input.getBytes());

            // Get the hash's bytes
            byte[] bytes = md.digest();

            // Convert bytes to hexadecimal format
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            // Return the complete hash
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * Method to generate the MD5 hash
     *
     * @param input
     * @return
     */
    public static String getMD5Hash(byte[] input) {
        try {
            // Create MessageDigest instance for MD5
            MessageDigest md = MessageDigest.getInstance("MD5");

            // Add input bytes to digest
            md.update(input);

            // Get the hash's bytes
            byte[] bytes = md.digest();

            // Convert bytes to hexadecimal format
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            // Return the complete hash
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method to generate the SHA-256 hash
     *
     * @param input
     * @return
     */
    public static String getSHA256Hash(String input) {
        try {
            // Create MessageDigest instance for MD5
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Add input bytes to digest
            md.update(input.getBytes());

            // Get the hash's bytes
            byte[] bytes = md.digest();

            // Convert bytes to hexadecimal format
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }

            // Return the complete hash
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method that detects the payload mimetype using apache tika
     * @param inputStream
     * @return String
     */
    public static String getMimeType(InputStream inputStream){
        Tika tika = new Tika();
        try {
            String mimeType = tika.detect(inputStream);
            return mimeType;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method that detects the payload mimetype using apache tika
     * @param arrayBytes
     * @return String
     */
    public static String getMimeType(byte[] arrayBytes){
        Tika tika = new Tika();
        String mimeType = tika.detect(arrayBytes);
        return mimeType;
    }

    public static Metadata getfileMetadata(InputStream inputStream) throws TikaException, IOException, SAXException {
        // Create a Tika instance
        Tika tika = new Tika();
        // Create a Metadata object
        Metadata metadata = new Metadata();
        // Create a ContentHandler to handle the content
        ContentHandler handler = new BodyContentHandler();
        // Create a parser
        AutoDetectParser parser = new AutoDetectParser();
        // Create a ParseContext
        ParseContext context = new ParseContext();

        // Parse the file
        parser.parse(inputStream, handler, metadata, context);

        return metadata;
    }
}
