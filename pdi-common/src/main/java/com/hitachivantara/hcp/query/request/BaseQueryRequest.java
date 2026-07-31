package com.hitachivantara.hcp.query.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.MappingJsonFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
abstract class BaseQueryRequest {

    /**
     * Returns the JSON formatted representation of the object and allows the caller to specify
     * whether "<i>pretty print</i>" formatting should be performed.
     * <p>
     * Formatting the content with "pretty print" provides it in a form that makes reading the representation
     * easier for the human eye.'
     * <p>
     * Without "pretty print"
     * <p>
     * <pre>{"verbose":true,"count":1000,"systemMetadata":{"changeTime":{"start":0,"end":54885918493}}}</pre>
     * <p> With "pretty print"
     * <p>
     * <pre>
     * {
     *     "verbose":true,
     *     "count":1000,
     *     "systemMetadata": {
     *         "changeTime": {
     *             "start":0,
     *             "end":54885918493
     *         }
     *     }
     * }
     * </pre>
     * @param inPrettyPrint <code>true/false</code> value specifying whether "pretty printing" should be performed.
     */
    public String toString(boolean inPrettyPrint) {
        OutputStream mOutput = new ByteArrayOutputStream();

        try {
            /*
             * Setup JSON Generator.
             */
            mOutput = new ByteArrayOutputStream();
            JsonGenerator outGenerator = (new MappingJsonFactory()).createJsonGenerator(mOutput, JsonEncoding.UTF8);

            if (inPrettyPrint) {
                // Make it easy on the eyes.
                outGenerator.useDefaultPrettyPrinter();
            }

            // Be a bit lazy and have the generator make sure all JSON items are closed
            outGenerator.configure(JsonGenerator.Feature.AUTO_CLOSE_JSON_CONTENT, true);

            // Don't display "null" classes
            ((ObjectMapper)(outGenerator.getCodec())).setSerializationInclusion(JsonInclude.Include.NON_NULL);

            outGenerator.writeObject(this);
            outGenerator.close();
        }
        catch (Exception e) {
            e.printStackTrace();

            mOutput = null;
        }

        return (null == mOutput ? null : mOutput.toString());

    }

    public String toString(){
        return toString(false);
    }
}
