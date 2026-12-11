package com.vidayko.tax;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.util.MinimalPrettyPrinter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.vidayko.tax.logic.Calculator;
import com.vidayko.tax.model.Operation;
import com.vidayko.tax.model.TaxRecord;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Application {

  private static final ObjectMapper MAPPER = new ObjectMapper().configure(
      DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true);

  private static final ObjectWriter WRITER = MAPPER.writer(new MinimalPrettyPrinter() {
    @Override
    public void writeObjectFieldValueSeparator(JsonGenerator g) throws IOException {
      g.writeRaw(": ");
    }
  });

  private static final Calculator CALCULATOR = new Calculator(0.20, 20000);

  public static void main(String[] args) throws Exception {
    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
        outputLine(processLine(line));
      }
      System.out.flush();
    }
  }

  private static List<TaxRecord> processLine(String line) {
    try {
      final List<Operation> operations = MAPPER.readValue(line, new TypeReference<>() {
      });
      return CALCULATOR.calculate(operations);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }

  private static void outputLine(List<TaxRecord> taxes) {
    try {
      System.out.print(WRITER.writeValueAsString(taxes));
      System.out.print('\n');
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }

}
