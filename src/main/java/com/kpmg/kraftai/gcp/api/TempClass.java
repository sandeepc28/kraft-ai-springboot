package com.kpmg.kraftai.gcp.api;

public class TempClass {

    /*import com.google.cloud.bigquery.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;

    public class BigQueryFiltersJson {

        private static final ObjectMapper mapper = new ObjectMapper();

        public static void main(String[] args) throws Exception {
            // 1️⃣ Create BigQuery service using Application Default Credentials
            BigQuery bigquery = BigQueryOptions.getDefaultInstance().getService();

            // 2️⃣ Your combined query
            String sql =
                    "SELECT  " +
                            "  ARRAY(  " +
                            "    SELECT AS STRUCT category AS value, category AS label " +
                            "    FROM ( " +
                            "      SELECT DISTINCT p.category " +
                            "      FROM `kpmg-dp.cdp_havells.purchase_history`, UNNEST(product_list) AS p " +
                            "      WHERE p.category IS NOT NULL " +
                            "    ) " +
                            "    ORDER BY category " +
                            "  ) AS product_categories, " +
                            "  ARRAY( " +
                            "    SELECT channel " +
                            "    FROM ( " +
                            "      SELECT DISTINCT channel " +
                            "      FROM `kpmg-dp.cdp_havells.campaign_summary` " +
                            "      WHERE channel IS NOT NULL " +
                            "    ) " +
                            "    ORDER BY channel " +
                            "  ) AS channels, " +
                            "  ARRAY( " +
                            "    SELECT AS STRUCT start_date, end_date " +
                            "    FROM ( " +
                            "      SELECT DISTINCT start_date, end_date " +
                            "      FROM `kpmg-dp.cdp_havells.campaign_summary` " +
                            "      WHERE start_date IS NOT NULL AND end_date IS NOT NULL " +
                            "    ) " +
                            "    ORDER BY start_date, end_date " +
                            "  ) AS date_ranges, " +
                            "  ARRAY( " +
                            "    SELECT sales_amount_inr " +
                            "    FROM ( " +
                            "      SELECT DISTINCT sales_amount_inr " +
                            "      FROM `kpmg-dp.cdp_havells.campaign_summary` " +
                            "      WHERE sales_amount_inr IS NOT NULL " +
                            "    ) " +
                            "    ORDER BY sales_amount_inr " +
                            "  ) AS sales_amounts";

            QueryJobConfiguration queryConfig =
                    QueryJobConfiguration.newBuilder(sql).setUseLegacySql(false).build();

            // 3️⃣ Execute query
            TableResult result = bigquery.query(queryConfig);

            // 4️⃣ Convert the single-row result to JSON
            ObjectNode jsonResponse = mapper.createObjectNode();
            FieldValueList row = result.iterateAll().iterator().next();

            for (Field field : result.getSchema().getFields()) {
                jsonResponse.set(field.getName(), convertField(row.get(field.getName())));
            }

            // Pretty print JSON
            System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonResponse));
        }

        *//** Recursively convert BigQuery FieldValue to Jackson JsonNode *//*
        private static JsonNode convertField(FieldValue value) {
            if (value.isNull()) return NullNode.getInstance();

            switch (value.getAttribute()) {
                case PRIMITIVE:
                    return mapper.convertValue(value.getValue(), JsonNode.class);

                case REPEATED: // Arrays
                    ArrayNode arr = mapper.createArrayNode();
                    for (FieldValue v : value.getRepeatedValue()) {
                        arr.add(convertField(v));
                    }
                    return arr;

                case RECORD:   // Struct
                    ObjectNode obj = mapper.createObjectNode();
                    FieldValueList record = value.getRecordValue();
                    for (Field f : record.getSchema().getFields()) {
                        obj.set(f.getName(), convertField(record.get(f.getName())));
                    }
                    return obj;

                default:
                    return TextNode.valueOf(value.getValue().toString());
            }
        }
    }*/


}
