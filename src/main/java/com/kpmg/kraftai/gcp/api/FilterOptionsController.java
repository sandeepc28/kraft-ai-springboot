package com.kpmg.kraftai.gcp.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.bigquery.Bigquery;
import com.google.api.services.bigquery.model.QueryRequest;
import com.google.api.services.bigquery.model.QueryResponse;
import com.google.cloud.bigquery.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.*;

@Controller
public class FilterOptionsController {

    /*String query = "SELECT " +
            "            STRUCT( " +
            "                ARRAY( " +
            "                    SELECT AS STRUCT  " +
            "                        category AS value, " +
            "                        category AS label " +
            "                    FROM ( " +
            "                        SELECT DISTINCT p.category " +
            "                        FROM `kpmg-dp.cdp_havells.purchase_history`, " +
            "                        UNNEST(product_list) AS p " +
            "                        WHERE p.category IS NOT NULL " +
            "                    ) " +
            "                    ORDER BY category " +
            "                ) AS product_options, " +
            "                ARRAY( " +
            "                    SELECT AS STRUCT " +
            "                        channel AS value, " +
            "                        channel AS label " +
            "                    FROM ( " +
            "                        SELECT DISTINCT channel " +
            "                        FROM `kpmg-dp.cdp_havells.campaign_summary` " +
            "                        WHERE channel IS NOT NULL " +
            "                    ) " +
            "                    ORDER BY channel " +
            "                ) AS channel_options, " +
            "                ARRAY( " +
            "                    SELECT sales_amount_inr " +
            "                    FROM ( " +
            "                        SELECT DISTINCT sales_amount_inr " +
            "                        FROM `kpmg-dp.cdp_havells.campaign_summary` " +
            "                        WHERE sales_amount_inr IS NOT NULL " +
            "                    ) " +
            "                    ORDER BY sales_amount_inr " +
            "                ) AS spend_range_options " +
            "            ) AS filters " +
            "        ;";*/
    
    String query = "SELECT  " +
            "              ARRAY(  " +
            "                SELECT AS STRUCT " +
            "                   category AS VALUE," +
        "                       category AS LABEL " +
            "                FROM (  " +
            "                  SELECT DISTINCT p.category  " +
            "                  FROM `kpmg-dp.cdp_havells.purchase_history`,  " +
            "                       UNNEST(product_list) AS p  " +
            "                  WHERE p.category IS NOT NULL  " +
            "                )  " +
            "                ORDER BY category  " +
            "              ) AS product_categories,  " +
            "  " +
            "              ARRAY(  " +
            "                SELECT channel  " +
            "                FROM (  " +
            "                  SELECT DISTINCT channel  " +
            "                  FROM `kpmg-dp.cdp_havells.campaign_summary`  " +
            "                  WHERE channel IS NOT NULL  " +
            "                )  " +
            "                ORDER BY channel  " +
            "              ) AS channels,  " +
            "  " +
            "              ARRAY(  " +
            "                SELECT AS STRUCT start_date, end_date  " +
            "                FROM (  " +
            "                  SELECT DISTINCT start_date, end_date  " +
            "                  FROM `kpmg-dp.cdp_havells.campaign_summary`  " +
            "                  WHERE start_date IS NOT NULL AND end_date IS NOT NULL  " +
            "                )  " +
            "                ORDER BY start_date, end_date  " +
            "              ) AS date_ranges,  " +
            "  " +
            "              ARRAY(  " +
            "                SELECT sales_amount_inr  " +
            "                FROM (  " +
            "                  SELECT DISTINCT sales_amount_inr  " +
            "                  FROM `kpmg-dp.cdp_havells.campaign_summary`  " +
            "                  WHERE sales_amount_inr IS NOT NULL  " +
            "                )  " +
            "                ORDER BY sales_amount_inr  " +
            "              ) AS sales_amounts;";

    /*String query = "SELECT DISTINCT p.category  " +
            "FROM `kpmg-dp.cdp_havells.purchase_history`,  " +
            "UNNEST(product_list) AS p  " +
            "WHERE p.category IS NOT NULL  " +
            "ORDER BY p.category;";*/

    /*String query = "SELECT DISTINCT channel " +
            "FROM `kpmg-dp.cdp_havells.campaign_summary` " +
            "WHERE channel IS NOT NULL;";*/

    QueryJobConfiguration queryJobConfiguration = QueryJobConfiguration.newBuilder(query).build();

    //BigQuery bigQuery = BigQueryOptions.getDefaultInstance().getService();
    BigQuery bigQuery = BigQueryOptions.newBuilder().setProjectId("kpmg-dp").build().getService();

    private static final ObjectMapper mapper = new ObjectMapper();


    @GetMapping("/api/v1/filters/options")
    public ResponseEntity<String> getFilterOptions() throws InterruptedException, JsonProcessingException {

        TableResult tableResult = bigQuery.query(queryJobConfiguration);

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode json = mapper.createObjectNode();

        for (FieldValueList row : tableResult.iterateAll()) {
            ArrayNode categoriesNode = mapper.createArrayNode();
            for (FieldValue cat : row.get("product_categories").getRepeatedValue()) {
                categoriesNode.add(cat.getStringValue());
            }
            json.set("product_options", categoriesNode);

            ArrayNode channelsNode = mapper.createArrayNode();
            for (FieldValue ch : row.get("channels").getRepeatedValue()) {
                channelsNode.add(ch.getStringValue());
            }
            json.set("channels", channelsNode);

            ArrayNode salesNode = mapper.createArrayNode();
            for (FieldValue sa : row.get("sales_amounts").getRepeatedValue()) {
                // handle numbers safely (could be INT64/NUMERIC)
                if (!sa.isNull()) {
                    salesNode.add(sa.getValue().toString());
                }
            }
            json.set("sales_amounts", salesNode);
        }

        String output = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);

        /*List<Map<String, Object>> rows = new ArrayList<>();
        for (FieldValueList row : tableResult.iterateAll()) {
            Map<String, Object> jsonRow = new LinkedHashMap<>();
            for (Field field : tableResult.getSchema().getFields()) {
                FieldValue value = row.get(field.getName());
                jsonRow.put(field.getName(), getValue(value));
            }
            rows.add(jsonRow);
        }

        // Convert to JSON String
        ObjectMapper mapper = new ObjectMapper();
        String jsonOutput = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(rows);*/


        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(output);
    }

    private static Object getValue(FieldValue value) {
        if (value.isNull()) return null;
        switch (value.getAttribute()) {
            case PRIMITIVE:
                return value.getStringValue();
            case REPEATED:
                List<Object> arr = new ArrayList<>();
                for (FieldValue v : value.getRepeatedValue()) {
                    arr.add(getValue(v));
                }
                return arr;
            case RECORD:
                Map<String, Object> record = new LinkedHashMap<>();
                for (FieldValue v : value.getRecordValue()) {
                    // For nested records you need schema info; simplified here
                    record.put(v.getAttribute().name(), getValue(v));
                }
                return record;
            default:
                return value.getStringValue();
        }
    }

    @GetMapping("/api/v2/filters/options")
    public ResponseEntity<String> getV2FilterOptions() throws GeneralSecurityException, IOException {
        Bigquery bigquery = new Bigquery.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance(),
                GoogleCredential.getApplicationDefault()
        ).build();

        QueryRequest request = new QueryRequest().setQuery(query).setUseLegacySql(false);
        QueryResponse response = bigquery.jobs().query("kpmg-dp", request).execute();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response.toPrettyString());

    }

}
