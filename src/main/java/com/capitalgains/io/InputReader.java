package com.capitalgains.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads input lines from stdin.
 * Stops reading when an empty line is encountered.
 */
public class InputReader {

    private final BufferedReader reader;

    public InputReader(InputStream inputStream) {
        this.reader = new BufferedReader(new InputStreamReader(inputStream));
    }

    /**
     * Reads all non-empty lines from the input until an empty line or EOF.
     * 
     * @return list of input lines
     * @throws IOException if an I/O error occurs
     */
    public List<String> readAllLines() throws IOException {
        List<String> lines = new ArrayList<>();
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                break;
            }
            lines.add(line.trim());
        }

        return lines;
    }

    /**
     * Closes the reader.
     * 
     * @throws IOException if an I/O error occurs
     */
    public void close() throws IOException {
        reader.close();
    }
}
