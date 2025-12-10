package com.capitalgains;

import com.capitalgains.io.JsonParser;
import com.capitalgains.service.TaxCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Capital Gains application.
 * Tests the complete flow from JSON input to JSON output.
 * Each test case corresponds to the examples provided in the challenge
 * specification.
 */
class IntegrationTest {

        private Application application;

        @BeforeEach
        void setUp() {
                application = new Application(null, new JsonParser(), new TaxCalculator());
        }

        @Nested
        @DisplayName("Challenge Test Cases")
        class ChallengeTestCases {

                @Test
                @DisplayName("Case #1: Sales under threshold should not generate tax")
                void case1() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 100}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0);
                }

                @Test
                @DisplayName("Case #2: Standard profit calculation")
                void case2() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 10000.0, 0.0);
                }

                @Test
                @DisplayName("Case #3: Loss deduction from profit")
                void case3() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 3000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 1000.0);
                }

                @Test
                @DisplayName("Case #4: Weighted average with no profit/loss")
                void case4() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"buy\", \"unit-cost\":25.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 10000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0);
                }

                @Test
                @DisplayName("Case #5: Weighted average with profit on second sale")
                void case5() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"buy\", \"unit-cost\":25.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 5000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0, 10000.0);
                }

                @Test
                @DisplayName("Case #6: Progressive loss deduction")
                void case6() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":2.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 1000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0, 0.0, 3000.0);
                }

                @Test
                @DisplayName("Case #7: Complex scenario with reset and new operations")
                void case7() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":2.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 1000}," +
                                        "{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 5000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 4350}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 650}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0, 0.0, 3000.0, 0.0, 0.0, 3700.0, 0.0);
                }

                @Test
                @DisplayName("Case #8: Multiple complete buy-sell cycles")
                void case8() {
                        String input = "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":50.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 10000}," +
                                        "{\"operation\":\"sell\", \"unit-cost\":50.00, \"quantity\": 10000}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 80000.0, 0.0, 60000.0);
                }

                @Test
                @DisplayName("Case #9: Complex weighted average with multiple buys")
                void case9() {
                        String input = "[{\"operation\": \"buy\", \"unit-cost\": 5000.00, \"quantity\": 10}," +
                                        "{\"operation\": \"sell\", \"unit-cost\": 4000.00, \"quantity\": 5}," +
                                        "{\"operation\": \"buy\", \"unit-cost\": 15000.00, \"quantity\": 5}," +
                                        "{\"operation\": \"buy\", \"unit-cost\": 4000.00, \"quantity\": 2}," +
                                        "{\"operation\": \"buy\", \"unit-cost\": 23000.00, \"quantity\": 2}," +
                                        "{\"operation\": \"sell\", \"unit-cost\": 20000.00, \"quantity\": 1}," +
                                        "{\"operation\": \"sell\", \"unit-cost\": 12000.00, \"quantity\": 10}," +
                                        "{\"operation\": \"sell\", \"unit-cost\": 15000.00, \"quantity\": 3}]";

                        String result = application.processLine(input);

                        assertOutputContainsTaxes(result, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1000.0, 2400.0);
                }
        }

        @Nested
        @DisplayName("Parameterized Test Cases")
        class ParameterizedTestCases {

                @ParameterizedTest
                @MethodSource("com.capitalgains.IntegrationTest#provideChallengeTestCases")
                @DisplayName("All challenge cases")
                void allChallengeCases(String caseName, String input, double[] expectedTaxes) {
                        String result = application.processLine(input);
                        assertOutputContainsTaxes(result, expectedTaxes);
                }
        }

        static Stream<Arguments> provideChallengeTestCases() {
                return Stream.of(
                                Arguments.of(
                                                "Case #1",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 100}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 50}]",
                                                new double[] { 0.0, 0.0, 0.0 }),
                                Arguments.of(
                                                "Case #2",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000}]",
                                                new double[] { 0.0, 10000.0, 0.0 }),
                                Arguments.of(
                                                "Case #3",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":5.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 3000}]",
                                                new double[] { 0.0, 0.0, 1000.0 }),
                                Arguments.of(
                                                "Case #4",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"buy\", \"unit-cost\":25.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 10000}]",
                                                new double[] { 0.0, 0.0, 0.0 }),
                                Arguments.of(
                                                "Case #5",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"buy\", \"unit-cost\":25.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 10000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 5000}]",
                                                new double[] { 0.0, 0.0, 0.0, 10000.0 }),
                                Arguments.of(
                                                "Case #6",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":2.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 1000}]",
                                                new double[] { 0.0, 0.0, 0.0, 0.0, 3000.0 }),
                                Arguments.of(
                                                "Case #7",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":2.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":20.00, \"quantity\": 2000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":25.00, \"quantity\": 1000},"
                                                                +
                                                                "{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 10000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":15.00, \"quantity\": 5000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 4350},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":30.00, \"quantity\": 650}]",
                                                new double[] { 0.0, 0.0, 0.0, 0.0, 3000.0, 0.0, 0.0, 3700.0, 0.0 }),
                                Arguments.of(
                                                "Case #8",
                                                "[{\"operation\":\"buy\", \"unit-cost\":10.00, \"quantity\": 10000}," +
                                                                "{\"operation\":\"sell\", \"unit-cost\":50.00, \"quantity\": 10000},"
                                                                +
                                                                "{\"operation\":\"buy\", \"unit-cost\":20.00, \"quantity\": 10000},"
                                                                +
                                                                "{\"operation\":\"sell\", \"unit-cost\":50.00, \"quantity\": 10000}]",
                                                new double[] { 0.0, 80000.0, 0.0, 60000.0 }),
                                Arguments.of(
                                                "Case #9",
                                                "[{\"operation\": \"buy\", \"unit-cost\": 5000.00, \"quantity\": 10}," +
                                                                "{\"operation\": \"sell\", \"unit-cost\": 4000.00, \"quantity\": 5},"
                                                                +
                                                                "{\"operation\": \"buy\", \"unit-cost\": 15000.00, \"quantity\": 5},"
                                                                +
                                                                "{\"operation\": \"buy\", \"unit-cost\": 4000.00, \"quantity\": 2},"
                                                                +
                                                                "{\"operation\": \"buy\", \"unit-cost\": 23000.00, \"quantity\": 2},"
                                                                +
                                                                "{\"operation\": \"sell\", \"unit-cost\": 20000.00, \"quantity\": 1},"
                                                                +
                                                                "{\"operation\": \"sell\", \"unit-cost\": 12000.00, \"quantity\": 10},"
                                                                +
                                                                "{\"operation\": \"sell\", \"unit-cost\": 15000.00, \"quantity\": 3}]",
                                                new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1000.0, 2400.0 }));
        }

        /**
         * Helper method to verify output contains expected tax values.
         */
        private void assertOutputContainsTaxes(String output, double... expectedTaxes) {
                for (double tax : expectedTaxes) {
                        if (tax == 0.0) {
                                // Zero can be represented as 0, 0.0, etc.
                                assertTrue(output.contains("\"tax\":0") || output.contains("\"tax\":0.0"),
                                                "Expected tax 0.0 not found in output: " + output);
                        } else {
                                // For non-zero, check the value (might have or not have decimal places)
                                String taxValue = formatTax(tax);
                                assertTrue(output.contains("\"tax\":" + taxValue) ||
                                                output.contains("\"tax\":" + (long) tax),
                                                "Expected tax " + tax + " not found in output: " + output);
                        }
                }
        }

        private String formatTax(double tax) {
                if (tax == Math.floor(tax)) {
                        return String.valueOf((long) tax);
                }
                return String.valueOf(tax);
        }
}
