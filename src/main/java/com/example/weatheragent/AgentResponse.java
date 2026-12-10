package com.example.weatheragent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentResponse(
        // @JsonPropertyDescription("Pick WEATHER, PRODUCT, INVOICE, or REFUSED")
        // ResponseType type,

        // @JsonPropertyDescription("Populate ONLY for weather queries; otherwise null")
        // WeatherFormat weather,

        // @JsonPropertyDescription("Populate ONLY for product stock/price queries; otherwise null")
        // ProductFormat product,

        // @JsonPropertyDescription("Populate ONLY for bill/invoice/cart queries; otherwise null")
        // InvoiceFormat invoice,
        @JsonProperty(required= true)
        @JsonPropertyDescription("REQUIRED. Set to WEATHER, DATABASE, or REFUSED")
        String type,

        @JsonPropertyDescription("List of result objects using exact column names from the database schema (or weather fields). Each entry MUST have 'item' and 'properties', plus 'context' when items belong to a parent like an invoice.")
        List<ResultItem> data,

        @JsonPropertyDescription("Populate ONLY when refusing an off-topic query; otherwise null")
        String refusalMessage
) {
    // public enum ResponseType { WEATHER, PRODUCT, INVOICE, REFUSED }

    // public record WeatherFormat(
    //         String city,
    //         double temperatureCelsius,
    //         double precipitationMm,
    //         String advice
    // ) {}

    // public record ProductFormat(
    //         String productName,
    //         boolean inStock,
    //         int stockQuantity,
    //         double price
    // ) {}

    // public record InvoiceFormat(
    //         String invoiceNumber,
    //         int totalItems,
    //         double totalPayable,
    //         List<LineItem> items
    // ) {}

    // public record LineItem(String productName, int quantity, double lineTotal) {}
        public record ResultItem(
            @JsonPropertyDescription("Optional parent identifier when querying items inside a container (e.g., 'INV-101' when listing products in an invoice). Leave null for standalone product, weather, or invoice-total queries.")
            String context,

            @JsonProperty(required = true)
            @JsonPropertyDescription("REQUIRED. The exact subject asked about (e.g., 'Cheddar Cheese', 'Whole Milk', 'INV-101', 'London'). Never null or empty.")
            String item,

            @JsonProperty(required = true)
            @JsonPropertyDescription("REQUIRED. Map containing ONLY the requested property/column and value (e.g., {'quantity': 2} or {'price': 6.4}).")
            Map<String, Object> properties
    ) {}
}
