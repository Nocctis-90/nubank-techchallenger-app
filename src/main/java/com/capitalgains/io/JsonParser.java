package com.capitalgains.io;

import com.capitalgains.model.Operation;
import com.capitalgains.model.TaxResult;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Handles JSON parsing and serialization for operations and tax results.
 */
public class JsonParser {

    private final Gson gson;
    private final Type operationListType;
    private final Type taxResultListType;

    public JsonParser() {
        this.gson = new GsonBuilder().create();
        this.operationListType = new TypeToken<List<Operation>>() {
        }.getType();
        this.taxResultListType = new TypeToken<List<TaxResult>>() {
        }.getType();
    }

    /**
     * Parses a JSON string into a list of operations.
     * 
     * @param json JSON string containing an array of operations
     * @return list of Operation objects
     */
    public List<Operation> parseOperations(String json) {
        return gson.fromJson(json, operationListType);
    }

    /**
     * Serializes a list of tax results to JSON string.
     * 
     * @param results list of TaxResult objects
     * @return JSON string representation
     */
    public String serializeTaxResults(List<TaxResult> results) {
        return gson.toJson(results, taxResultListType);
    }
}
