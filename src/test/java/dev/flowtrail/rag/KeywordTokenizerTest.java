package dev.flowtrail.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class KeywordTokenizerTest {
  @Test
  void keepsIdentifiersAndSplitsAcronymsBeforeTitleCase() {
    assertEquals(
        List.of("httpclient_geturl", "http", "client", "get", "url"),
        KeywordTokenizer.terms("HTTPClient_getURL"));
    assertEquals(
        List.of("parsejsonvalue", "parse", "json", "value"),
        KeywordTokenizer.terms("parseJSONValue"));
  }

  @Test
  void preservesHanBigramsAndDeduplicatesStandaloneAcronyms() {
    assertEquals(
        List.of("http", "订单查询", "订单", "单查", "查询"), KeywordTokenizer.terms("HTTP HTTP 订单查询"));
  }
}
