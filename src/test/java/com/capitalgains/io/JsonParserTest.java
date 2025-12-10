package com.capitalgains.io;

import com.capitalgains.model.Operation;
import com.capitalgains.model.OperationType;
import com.capitalgains.model.TaxResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the JsonParser class.
 */
class JsonParserTest {

    private JsonParser jsonParser;

    @BeforeEach
    void setUp() {
        jsonParser = new JsonParser();
    }

    @Test
    @DisplayName("Should parse single buy operation")
    void shouldParseSingleBuyOperation() {
        String json = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}]";

        List<Operation> operations = jsonParser.parseOperations(json);

        assertEquals(1, operations.size());
        assertEquals(OperationType.BUY, operations.get(0).getOperationType());
        assertEquals(0, new BigDecimal("10.00").compareTo(operations.get(0).getUnitCost()));
        assertEquals(10000, operations.get(0).getQuantity());
    }

    @Test
    @DisplayName("Should parse single sell operation")
    void shouldParseSingleSellOperation() {
        String json = "[{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 5000}]";

        List<Operation> operations = jsonParser.parseOperations(json);

        assertEquals(1, operations.size());
        assertEquals(OperationType.SELL, operations.get(0).getOperationType());
        assertEquals(0, new BigDecimal("20.00").compareTo(operations.get(0).getUnitCost()));
        assertEquals(5000, operations.get(0).getQuantity());
    }

    @Test
    @DisplayName("Should parse multiple operations")
    void shouldParseMultipleOperations() {
        String json = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 100}," +
                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50}," +
                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50}]";

        List<Operation> operations = jsonParser.parseOperations(json);

        assertEquals(3, operations.size());
        assertTrue(operations.get(0).isBuy());
        assertTrue(operations.get(1).isSell());
        assertTrue(operations.get(2).isSell());
    }

    @Test
    @DisplayName("Should serialize tax results")
    void shouldSerializeTaxResults() {
        List<TaxResult> results = Arrays.asList(
                TaxResult.zero(),
                TaxResult.of(new BigDecimal("10000.0")));

        String json = jsonParser.serializeTaxResults(results);

        assertTrue(json.contains("\"tax\":0"));
        assertTrue(json.contains("\"tax\":10000"));
    }

    @Test
    @DisplayName("Should serialize zero tax as 0.0")
    void shouldSerializeZeroTax() {
        List<TaxResult> results = Arrays.asList(
                TaxResult.zero());

        String json = jsonParser.serializeTaxResults(results);

        assertTrue(json.contains("\"tax\":0"));
    }
}
