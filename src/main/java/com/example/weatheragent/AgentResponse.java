package com.example.weatheragent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AgentResponse(
        @JsonPropertyDescription("Pick WEATHER, PRODUCT, INVOICE, or REFUSED")
        ResponseType type,

        @JsonPropertyDescription("Populate ONLY for weather queries; otherwise null")
        WeatherFormat weather,

        @JsonPropertyDescription("Populate ONLY for product stock/price queries; otherwise null")
        ProductFormat product,

        @JsonPropertyDescription("Populate ONLY for bill/invoice/cart queries; otherwise null")
        InvoiceFormat invoice,

        @JsonPropertyDescription("Populate ONLY when refusing an off-topic query; otherwise null")
        String refusalMessage
) {
    public enum ResponseType { WEATHER, PRODUCT, INVOICE, REFUSED }

    public record WeatherFormat(
            String city,
            double temperatureCelsius,
            double precipitationMm,
            String advice
    ) {}

    public record ProductFormat(
            String productName,
            boolean inStock,
            int stockQuantity,
            double price
    ) {}

    public record InvoiceFormat(
            String invoiceNumber,
            int totalItems,
            double totalPayable,
            List<LineItem> items
    ) {}

    public record LineItem(String productName, int quantity, double lineTotal) {}
}