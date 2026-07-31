package com.hitachivantara.hci;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hitachivantara.hci.entity.hci.Aliases;
import com.hitachivantara.hci.entity.hci.HCIToken;
import com.hitachivantara.hci.entity.hci.RawQueryFields;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

public class IndexOperations {

    /**
     * Method to execute rawQuery on the HCI Indexes aliases
     *
     * Status Code
     * 200 successful operation
     * 400 Invalid index or alias uuid supplied
     * 404 Index or Alias not found
     *
     *
     * @param httpClient the apache CloseableHttpClient
     * @param hciToken The hci token
     * @param indexUUID The index UUID
     * @param indexName The index Name
     * @param indexQuery The index query
     * @return CloseableHttpResponse
     * @throws IOException
     */
    public static CloseableHttpResponse rawQuery(CloseableHttpClient httpClient, HCIToken hciToken, String indexUUID, String indexName, String indexQuery) throws IOException {
        HttpPost httpPost = new HttpPost(hciToken.getHciAddress() + "/api/workflow/indexes/" + indexUUID + "/rawQuery");
        httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Bearer "+hciToken.getAccess_token());
        httpPost.setHeader(HttpHeaders.ACCEPT,"application/json");
        httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");
        String json = "{\n" +
                "  \"indexName\": \""+ indexName +"\",\n" +
                "  \"queryString\": \""+ indexQuery +"\",\n" +
                "  \"itemsToReturn\": 10,\n" +
                "  \"offset\": 0,\n" +
                "  \"facetRequests\": [],\n" +
                "  \"querySettings\": {\n" +
                "    \"modelVersion\": \"1.5.0\",\n" +
                "    \"name\": \"Public\",\n" +
                "    \"description\": \"Default query settings for public access\",\n" +
                "    \"uuid\": \"11111111-1111-1111-1111-111111111111\",\n" +
                "    \"fields\": [\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"HCI_id\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Data_Source_Id\",\n" +
                "        \"type\": \"uuid\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Query_Id\",\n" +
                "        \"type\": \"uuid\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Metadata_Complete\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Metadata_Enriched\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Moved\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Annotated\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Archived\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Pointer\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Record_GUID\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Record_Time\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Metadata\",\n" +
                "        \"type\": \"text_general\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Error_Backlog\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Doc_Name\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Doc_Offset\",\n" +
                "        \"type\": \"long\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Comp_Offset\",\n" +
                "        \"type\": \"long\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Comp_Length\",\n" +
                "        \"type\": \"long\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Row_Id\",\n" +
                "        \"type\": \"long\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Archived_Payload_Pointer\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Status_Id\",\n" +
                "        \"type\": \"int\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Archive_Id\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_AG_Name\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Migration_Job_Id\",\n" +
                "        \"type\": \"int\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Migration_Package_Id\",\n" +
                "        \"type\": \"int\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Classic_Archive_Id\",\n" +
                "        \"type\": \"int\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Indexed\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Table_Name\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Substitute_Empty_Payload\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": true,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Archive_Operation\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Metadata_Exception\",\n" +
                "        \"type\": \"boolean\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Com_Name\",\n" +
                "        \"type\": \"text_general\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Odname\",\n" +
                "        \"type\": \"string\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": -1,\n" +
                "        \"facetMaxCount\": -1\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Doc_Length\",\n" +
                "        \"type\": \"long\",\n" +
                "        \"sortable\": false,\n" +
                "        \"filterable\": false,\n" +
                "        \"defaultFilter\": false,\n" +
                "        \"facetable\": false,\n" +
                "        \"facetMinCount\": 1,\n" +
                "        \"facetMaxCount\": 10\n" +
                "      }\n" +
                "    ],\n" +
                "    \"displayFields\": [\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"HCI_displayName\",\n" +
                "        \"type\": \"TITLE\",\n" +
                "        \"options\": [\n" +
                "          {\n" +
                "            \"modelVersion\": \"1.1.0\",\n" +
                "            \"name\": \"HIGHLIGHT\",\n" +
                "            \"value\": \"false\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"modelVersion\": \"1.1.0\",\n" +
                "            \"name\": \"HIDE_FIELD_IF_NO_HIGHLIGHT\",\n" +
                "            \"value\": \"false\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"modelVersion\": \"1.1.0\",\n" +
                "            \"name\": \"FULL_TEXT_HIGHLIGHT\",\n" +
                "            \"value\": \"false\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"modelVersion\": \"1.1.0\",\n" +
                "            \"name\": \"EXPANDABLE\",\n" +
                "            \"value\": \"false\"\n" +
                "          }\n" +
                "        ]\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"NGA_Payload_Pointer\",\n" +
                "        \"type\": \"LINK\"\n" +
                "      },\n" +
                "      {\n" +
                "        \"modelVersion\": \"1.1.0\",\n" +
                "        \"name\": \"Fields\",\n" +
                "        \"type\": \"DOCUMENT_METADATA\"\n" +
                "      }\n" +
                "    ],\n" +
                "    \"boostedFields\": [],\n" +
                "    \"enabled\": false,\n" +
                "    \"aclSettings\": {\n" +
                "      \"modelVersion\": \"1.1.0\",\n" +
                "      \"enforceAcls\": false,\n" +
                "      \"isPublic\": false,\n" +
                "      \"allowAcl\": false,\n" +
                "      \"denyAcl\": false\n" +
                "    },\n" +
                "    \"autocomplete\": true,\n" +
                "    \"visualizations\": false,\n" +
                "    \"downloadResults\": false,\n" +
                "    \"queryParameters\": false,\n" +
                "    \"fieldSelection\": false,\n" +
                "    \"bulkActions\": false,\n" +
                "    \"showHciID\": true,\n" +
                "    \"filterQueries\": [],\n" +
                "    \"customParameters\": []\n" +
                "  },\n" +
                "  \"customParameters\": [\n" +
                "    {\n" +
                "      \"name\": \"debugQuery\",\n" +
                "      \"value\": \"true\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        httpPost.setEntity(new StringEntity(json));

        return httpClient.execute(httpPost);
    }

    /**
     * Because of issues during the jackson json parser on the PDI java class was implemented this method that parses the response and returns the POJO object
     * @param httpClient
     * @param hciToken
     * @param alias
     * @param query
     * @return RawQueryFields
     * @throws IOException
     */
    public static RawQueryFields getQueryFieldsObj(CloseableHttpClient httpClient, HCIToken hciToken, Aliases alias, String query) throws IOException {
        RawQueryFields rawQueryFields = null;
        try (CloseableHttpResponse response = IndexOperations.rawQuery(httpClient,hciToken,alias.getUuid(),alias.getName(),query)){
            if (200 == (int)(response.getStatusLine().getStatusCode())){
                ObjectMapper objectMapper = new ObjectMapper();
                HttpEntity entity = response.getEntity();
                rawQueryFields = objectMapper.readValue(entity.getContent(),RawQueryFields.class);
                EntityUtils.consumeQuietly(entity);
                return rawQueryFields;
            }
        }
        return rawQueryFields;
    }

}
