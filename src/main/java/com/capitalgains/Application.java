package com.capitalgains;

import com.capitalgains.io.InputReader;
import com.capitalgains.io.JsonParser;
import com.capitalgains.model.Operation;
import com.capitalgains.model.TaxResult;
import com.capitalgains.service.TaxCalculator;

import java.io.IOException;
import java.util.List;

/**
 * Main entry point for the Capital Gains CLI application.
 * 
 * Reads stock market operations from stdin (JSON format),
 * calculates taxes for each operation, and outputs results to stdout.
 * 
 * Each input line is processed independently (no state carried between lines).
 */
public class Application {

    private final InputReader inputReader;
    private final JsonParser jsonParser;
    private final TaxCalculator taxCalculator;

    public Application() {
        this.inputReader = new InputReader(System.in);
        this.jsonParser = new JsonParser();
        this.taxCalculator = new TaxCalculator();
    }

    // Constructor for testing with custom dependencies
    Application(InputReader inputReader, JsonParser jsonParser, TaxCalculator taxCalculator) {
        this.inputReader = inputReader;
        this.jsonParser = jsonParser;
        this.taxCalculator = taxCalculator;
    }

    /**
     * Main entry point.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        Application app = new Application();
        try {
            app.run();
        } catch (IOException e) {
            System.err.println("Error reading input: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Runs the application.
     * Reads input lines, processes each independently, and outputs results.
     * 
     * @throws IOException if an I/O error occurs
     */
    public void run() throws IOException {
        List<String> inputLines = inputReader.readAllLines();

        for (String line : inputLines) {
            String result = processLine(line);
            System.out.println(result);
        }
    }

    /**
     * Processes a single input line.
     * Parses operations, calculates taxes, and returns JSON result.
     * 
     * @param line JSON string containing operations
     * @return JSON string containing tax results
     */
    public String processLine(String line) {
        List<Operation> operations = jsonParser.parseOperations(line);
        List<TaxResult> taxes = taxCalculator.calculateTaxes(operations);
        return jsonParser.serializeTaxResults(taxes);
    }
}
