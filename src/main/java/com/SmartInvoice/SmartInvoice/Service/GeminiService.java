package com.SmartInvoice.SmartInvoice.Service;
import com.SmartInvoice.SmartInvoice.DTO.InvoiceDTO;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.client.HttpServerErrorException;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private final RestClient restClient;
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public GeminiService(
            RestClient.Builder builder) {

        this.restClient = builder.build();

    }

    public InvoiceDTO extractInvoiceDetails(String invoiceText) {

        String prompt = """
                Extract invoice information from the text below.

                Return only valid JSON with these fields:
                {
                  "vendor": "string or null",
                  "invoiceNumber": "string or null",
                  "invoiceDate": "YYYY-MM-DD or null",
                  "dueDate": "YYYY-MM-DD or null",
                  "lineItems": [
                    {
                      "description": "string",
                      "quantity": 0,
                      "unitPrice": 0,
                      "amount": 0
                    }
                  ],
                  "subtotal": 0,
                  "tax": 0,
                  "total": 0
                }

                Rules:
                - Do not invent missing information.
                - Use null when a field is missing.
                - Preserve invoice numbers as strings.
                - Return numbers for monetary values.
                - Do not calculate missing amounts.
                - Return only JSON, without Markdown.

                Invoice text:
                """ + invoiceText;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json"
                )
        );

        String requestUrl = UriComponentsBuilder
                .fromUriString(apiUrl)
                .queryParam("key", apiKey)
                .build()
                .encode()
                .toUriString();

        try {
            String responseBody = restClient.post()
                    .uri(requestUrl)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode response = objectMapper.readTree(responseBody);

            JsonNode textNode = response.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.isNull()) {
                throw new RuntimeException(
                        "Gemini returned an empty response"
                );
            }

            return objectMapper.readValue(
                    textNode.asText(),
                    InvoiceDTO.class
            );

        }  catch (Exception e) {

            throw new RuntimeException(
                    "Failed to extract invoice details: " + e.getMessage(), e
            );
        }

    }
}