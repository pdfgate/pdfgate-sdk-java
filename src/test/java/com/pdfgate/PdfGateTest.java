package com.pdfgate;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PdfGateTest {
  private Map<String, Object> mapOf(Object... keyValues) {
    Map<String, Object> values = new LinkedHashMap<String, Object>();
    for (int i = 0; i < keyValues.length; i += 2) {
      values.put((String) keyValues[i], keyValues[i + 1]);
    }
    return values;
  }

  private PdfGate buildClient(String url) {
    PdfGateConfig config = PdfGateConfig.of(
        "https://invalid-production-host",
        url,
        Duration.ofSeconds(2),
        Duration.ofSeconds(2)
    );
    return new PdfGate("test_mock_key", config);
  }

  @Test
  public void generatePdfCallWithJsonResponseWithError() throws Exception {
    String errorMessage = "Required field 'pdf' is missing";
    Map<String, Object> payload = mapOf(
        "statusCode", 400,
        "error", "Bad Request",
        "message", errorMessage
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(400)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      CountDownLatch latch = new CountDownLatch(1);
      AtomicReference<PdfGateDocument> success = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.enqueue(pdfGateClient.generatePdfCall(params),
          new PdfGateCallback<PdfGateDocument>() {
        @Override
        public void onSuccess(okhttp3.Call call, PdfGateDocument value) {
          success.set(value);
          latch.countDown();
        }

        @Override
        public void onFailure(okhttp3.Call call, Throwable t) {
          failure.set(t);
          latch.countDown();
        }
          });

      Assertions.assertTrue(latch.await(2, TimeUnit.SECONDS), "callback should be invoked");
      Assertions.assertNull(success.get(), "success callback should not be invoked");
      Assertions.assertNotNull(failure.get(), "failure callback should be invoked");
      Assertions.assertInstanceOf(PdfGateException.class, failure.get(),
          "failure should be PdfGateException");
      Assertions.assertEquals(
          String.format("PdfGate API request failed with status 400: %s", errorMessage),
          failure.get().getMessage(),
          "error message should include JSON message"
      );
    }
  }

  @Test
  public void generatePdfErrorResponseBodyIsTruncated() throws Exception {
    StringBuilder bodyBuilder = new StringBuilder();
    for (int i = 0; i < 5000; i++) {
      bodyBuilder.append('x');
    }
    String body = bodyBuilder.toString();

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(400)
          .setHeader("Content-Type", "text/plain")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateException exception = Assertions.assertThrows(
          PdfGateException.class,
          () -> pdfGateClient.generatePdf(params)
      );

      Assertions.assertEquals(400, exception.getStatusCode(),
          "status code should be preserved");
      Assertions.assertTrue(exception.getResponseBody().length() <= 4096,
          "stored response body should be truncated");
      Assertions.assertTrue(exception.getResponseBody().endsWith("...(truncated)"),
          "stored response body should indicate truncation");
      Assertions.assertTrue(exception.getMessage().endsWith("...(truncated)"),
          "error message should indicate truncation");
    }
  }

  @Test
  public void generatePdfRequestAlwaysIncludesJsonResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_123",
        "status", "completed"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.generatePdf(params);

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertTrue(requestJson.get("jsonResponse").getAsBoolean(),
          "jsonResponse should be true");
    }
  }

  @Test
  public void multipartRequestsIncludeJsonResponseExceptExtractAndUpload() throws Exception {
    String documentBody = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_123",
        "status", "completed"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(documentBody));
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(documentBody));
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(documentBody));
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(documentBody));
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody("{\"field\":\"value\"}"));
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(documentBody));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());

      FlattenPdfParams flattenParams = FlattenPdfParams.builder()
          .documentId("doc_123")
          .build();
      pdfGateClient.flattenPdf(flattenParams);

      ProtectPdfParams protectParams = ProtectPdfParams.builder()
          .documentId("doc_123")
          .build();
      pdfGateClient.protectPdf(protectParams);

      CompressPdfParams compressParams = CompressPdfParams.builder()
          .documentId("doc_123")
          .build();
      pdfGateClient.compressPdf(compressParams);

      WatermarkPdfParams watermarkParams = WatermarkPdfParams.builder()
          .documentId("doc_123")
          .type(WatermarkPdfParams.WatermarkType.TEXT)
          .text("CONFIDENTIAL")
          .build();
      pdfGateClient.watermarkPdf(watermarkParams);

      ExtractPdfFormDataParams extractParams = ExtractPdfFormDataParams.builder()
          .documentId("doc_123")
          .build();
      pdfGateClient.extractPdfFormData(extractParams);

      UploadFileParams uploadParams = UploadFileParams.builder()
          .file(new FileParam("upload.pdf", "file".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
          .build();
      pdfGateClient.uploadFile(uploadParams);

      // flatten, protect, compress, watermark support jsonResponse and must send it.
      for (int i = 0; i < 4; i++) {
        String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
        Assertions.assertTrue(requestBody.contains("name=\"jsonResponse\""),
            "jsonResponse should be included in multipart body");
        Assertions.assertTrue(requestBody.contains("true"),
            "jsonResponse should be true");
      }

      // extract-data and upload always return JSON and have no jsonResponse param.
      String extractBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      Assertions.assertFalse(extractBody.contains("name=\"jsonResponse\""),
          "extract-data must not send jsonResponse");
      String uploadBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      Assertions.assertFalse(uploadBody.contains("name=\"jsonResponse\""),
          "upload must not send jsonResponse");
    }
  }

  @Test
  public void uploadFilePrefersMultipartWhenFileProvided() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_123",
        "status", "completed"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      UploadFileParams params = UploadFileParams.builder()
          .file(new FileParam("upload.pdf", "file".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
          .url("https://example.com/sample.pdf")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.uploadFile(params);

      okhttp3.mockwebserver.RecordedRequest request =
          server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertNotNull(request, "request should be recorded");
      String requestBody = request.getBody().readUtf8();
      String contentType = request.getHeader("Content-Type");
      Assertions.assertNotNull(contentType, "content type should be present");
      Assertions.assertTrue(contentType.startsWith("multipart/form-data"),
          "content type should be multipart when file is present");
      Assertions.assertTrue(requestBody.contains("name=\"file\"; filename=\"upload.pdf\""),
          "file part should be present");
      Assertions.assertFalse(requestBody.contains("name=\"url\""),
          "url should not be included when file is present");
    }
  }

  @Test
  public void uploadFileUsesJsonWhenNoFileProvided() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_123",
        "status", "completed"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      UploadFileParams params = UploadFileParams.builder()
          .url("https://example.com/sample.pdf")
          .metadata(mapOf("source", "test"))
          .preSignedUrlExpiresIn(120L)
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.uploadFile(params);

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertEquals("https://example.com/sample.pdf",
          requestJson.get("url").getAsString(), "url should be included");
      Assertions.assertFalse(requestJson.has("jsonResponse"),
          "upload has no jsonResponse param");
      Assertions.assertEquals(120L, requestJson.get("preSignedUrlExpiresIn").getAsLong(),
          "preSignedUrlExpiresIn should be included");
      Assertions.assertEquals("test",
          requestJson.getAsJsonObject("metadata").get("source").getAsString(),
          "metadata should be included");
    }
  }

  @Test
  public void generatePdfCallWithJsonResponse() throws Exception {
    Random random = new Random();
    Instant now = Instant.now();
    String createdAt = DateTimeFormatter.ISO_INSTANT.format(now);
    Map<String, Object> payload = mapOf(
        "id", "6642381c5c61",
        "status", "completed",
        "type", "from_html",
        "size", random.nextInt(99999),
        "createdAt", createdAt
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      CountDownLatch latch = new CountDownLatch(1);
      AtomicReference<PdfGateDocument> success = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.enqueue(pdfGateClient.generatePdfCall(params),
          new PdfGateCallback<PdfGateDocument>() {
        @Override
        public void onSuccess(okhttp3.Call call, PdfGateDocument value) {
          success.set(value);
          latch.countDown();
        }

        @Override
        public void onFailure(okhttp3.Call call, Throwable t) {
          failure.set(t);
          latch.countDown();
        }
          });

      Assertions.assertTrue(latch.await(2, TimeUnit.SECONDS), "callback should be invoked");
      Assertions.assertNull(failure.get(), "failure callback should not be invoked");
      Assertions.assertNotNull(success.get(), "success callback should be invoked");
      Assertions.assertInstanceOf(PdfGateDocument.class, success.get(),
          "success should be PdfGateDocument");

      PdfGateDocument expected = PdfGateJson.gson().fromJson(body, PdfGateDocument.class);
      Assertions.assertEquals(
          expected,
          success.get(),
          "document should match JSON response"
      );
    }
  }

  @Test
  public void generatePdfCallWithIoFailureWrapsException() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.start();
      String baseUrl = server.url("/").toString();
      server.shutdown();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      CountDownLatch latch = new CountDownLatch(1);
      AtomicReference<PdfGateDocument> success = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      PdfGate pdfGateClient = buildClient(baseUrl);
      pdfGateClient.enqueue(pdfGateClient.generatePdfCall(params),
          new PdfGateCallback<PdfGateDocument>() {
        @Override
        public void onSuccess(okhttp3.Call call, PdfGateDocument value) {
          success.set(value);
          latch.countDown();
        }

        @Override
        public void onFailure(okhttp3.Call call, Throwable t) {
          failure.set(t);
          latch.countDown();
        }
          });

      Assertions.assertTrue(latch.await(3, TimeUnit.SECONDS), "callback should be invoked");
      Assertions.assertNull(success.get(), "success callback should not be invoked");
      Assertions.assertNotNull(failure.get(), "failure callback should be invoked");
      Assertions.assertInstanceOf(PdfGateException.class, failure.get(),
          "failure should be PdfGateException");
      Assertions.assertNotNull(failure.get().getCause(),
          "failure should preserve the original cause");
      Assertions.assertInstanceOf(IOException.class, failure.get().getCause(),
          "failure cause should be IOException");
    }
  }

  @Test
  public void generatePdfWithJsonResponse() throws Exception {
    Random random = new Random();
    Instant now = Instant.now();
    String createdAt = DateTimeFormatter.ISO_INSTANT.format(now);
    Map<String, Object> payload = mapOf(
        "id", "6642381c5c61",
        "status", "completed",
        "type", "from_html",
        "size", random.nextInt(99999),
        "createdAt", createdAt
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateDocument result = pdfGateClient.generatePdf(params);

      PdfGateDocument expected = PdfGateJson.gson().fromJson(body, PdfGateDocument.class);
      Assertions.assertEquals(
          expected,
          result,
          "document should match JSON response"
      );
    }
  }

  @Test
  public void generatePdfWithMalformedSuccessPayloadWrapsException() throws Exception {
    String body = "{\"id\":\"doc_123\",\"createdAt\":\"not-an-instant\"}";

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateException exception = Assertions.assertThrows(
          PdfGateException.class,
          () -> pdfGateClient.generatePdf(params)
      );

      Assertions.assertEquals(200, exception.getStatusCode(),
          "status code should be preserved on parse failure");
      Assertions.assertEquals(body, exception.getResponseBody(),
          "raw response body should be preserved on parse failure");
      Assertions.assertNotNull(exception.getCause(),
          "parse failure should preserve the original cause");
      Assertions.assertTrue(
          exception.getMessage().startsWith(
              "PdfGate API request failed while parsing successful response with status 200:"),
          "error message should describe a parse failure"
      );
    }
  }

  @Test
  public void generatePdfAsyncWithJsonResponseWithError() throws Exception {
    String errorMessage = "Required field 'pdf' is missing";
    Map<String, Object> payload = mapOf(
        "statusCode", 400,
        "error", "Bad Request",
        "message", errorMessage
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(400)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      ExecutionException exception = Assertions.assertThrows(
          ExecutionException.class,
          () -> pdfGateClient.generatePdfAsync(params).get(2, TimeUnit.SECONDS),
          "future should complete exceptionally"
      );
      Assertions.assertInstanceOf(PdfGateException.class, exception.getCause(),
          "failure should be PdfGateException");
      Assertions.assertEquals(
          String.format("PdfGate API request failed with status 400: %s", errorMessage),
          exception.getCause().getMessage(),
          "error message should include JSON message"
      );
    }
  }

  @Test
  public void generatePdfAsyncWithJsonResponse() throws Exception {
    Random random = new Random();
    Instant now = Instant.now();
    String createdAt = DateTimeFormatter.ISO_INSTANT.format(now);
    Map<String, Object> payload = mapOf(
        "id", "6642381c5c61",
        "status", "completed",
        "type", "from_html",
        "size", random.nextInt(99999),
        "createdAt", createdAt
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateDocument result = pdfGateClient.generatePdfAsync(params).get(2, TimeUnit.SECONDS);
      Assertions.assertNotNull(result, "success should be PdfGateDocument");

      PdfGateDocument expected = PdfGateJson.gson().fromJson(body, PdfGateDocument.class);
      Assertions.assertEquals(
          expected,
          result,
          "document should match JSON response"
      );
    }
  }

  @Test
  public void generatePdfAsyncWithMalformedSuccessPayloadWrapsException() throws Exception {
    String body = "{\"id\":\"doc_123\",\"createdAt\":\"not-an-instant\"}";

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      ExecutionException exception = Assertions.assertThrows(
          ExecutionException.class,
          () -> pdfGateClient.generatePdfAsync(params).get(2, TimeUnit.SECONDS),
          "future should complete exceptionally"
      );

      Assertions.assertInstanceOf(PdfGateException.class, exception.getCause(),
          "failure should be PdfGateException");
      PdfGateException pdfGateException = (PdfGateException) exception.getCause();
      Assertions.assertEquals(200, pdfGateException.getStatusCode(),
          "status code should be preserved on parse failure");
      Assertions.assertEquals(body, pdfGateException.getResponseBody(),
          "raw response body should be preserved on parse failure");
      Assertions.assertNotNull(pdfGateException.getCause(),
          "parse failure should preserve the original cause");
    }
  }

  @Test
  public void getEnvelopeParsesSignedAndAuditLogDocumentIds() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "completed",
        "createdAt", "2024-02-13T15:56:12.607Z",
        "completedAt", "2024-02-14T10:00:00.000Z",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "signedDocumentId", "doc_signed",
            "auditLogDocumentId", "doc_audit",
            "status", "completed",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "signed",
                "fields", java.util.Collections.emptyList()
            ))
        ))
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.getEnvelope(
          GetEnvelopeParams.builder().id("env_123").build());

      EnvelopeDocumentResponse document = result.getDocuments().get(0);
      Assertions.assertEquals(Optional.of("doc_signed"), document.getSignedDocumentId());
      Assertions.assertEquals(Optional.of("doc_audit"), document.getAuditLogDocumentId());
    }
  }

  @Test
  public void getEnvelopeLeavesAuditLogDocumentIdEmptyWhenAbsent() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "in_progress",
        "createdAt", "2024-02-13T15:56:12.607Z",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "status", "pending",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            ))
        ))
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.getEnvelope(
          GetEnvelopeParams.builder().id("env_123").build());

      EnvelopeDocumentResponse document = result.getDocuments().get(0);
      Assertions.assertEquals(Optional.empty(), document.getSignedDocumentId());
      Assertions.assertEquals(Optional.empty(), document.getAuditLogDocumentId());
    }
  }

  @Test
  public void createEnvelopeSerializesNestedCamelCaseKeysAndParsesResponse() throws Exception {
    String createdAt = "2024-02-13T15:56:12.607Z";
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.singletonList(mapOf(
                    "name", "signature",
                    "type", "signature"
                ))
            )),
            "status", "pending"
        )),
        "createdAt", createdAt,
        "metadata", mapOf(
            "customerId", "cus_123",
            "department", "sales"
        )
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      CreateEnvelopeParams params = CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("src_123")
                  .name("Employment Agreement")
                  .recipients(java.util.Collections.singletonList(
                      EnvelopeRecipient.builder()
                          .email("anna@example.com")
                          .name("Anna Smith")
                          .role("signer")
                          .build()
                  ))
                  .build()
          ))
          .metadata(mapOf(
              "customerId", "cus_123",
              "department", "sales"
          ))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createEnvelope(params);

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertEquals("John Doe", requestJson.get("requesterName").getAsString());
      Assertions.assertFalse(requestJson.has("requester_name"),
          "requesterName should remain camelCase");
      JsonObject requestDocument = requestJson.getAsJsonArray("documents").get(0).getAsJsonObject();
      Assertions.assertEquals("src_123", requestDocument.get("sourceDocumentId").getAsString());
      Assertions.assertFalse(requestDocument.has("source_document_id"),
          "sourceDocumentId should remain camelCase");
      JsonObject requestRecipient = requestDocument.getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertEquals("anna@example.com", requestRecipient.get("email").getAsString());
      Assertions.assertEquals("Anna Smith", requestRecipient.get("name").getAsString());
      Assertions.assertEquals("signer", requestRecipient.get("role").getAsString());

      Assertions.assertEquals("env_123", result.getId(), "envelope id should be present");
      Assertions.assertEquals(EnvelopeStatus.CREATED, result.getStatus(),
          "envelope status should use enum values");
      Assertions.assertEquals(EnvelopeDocumentStatus.PENDING,
          result.getDocuments().get(0).getStatus(),
          "document status should use enum values");
      Assertions.assertEquals(DocumentRecipientStatus.PENDING,
          result.getDocuments().get(0).getRecipients().get(0).getStatus(),
          "recipient status should use enum values");
      Assertions.assertEquals(DocumentFieldType.SIGNATURE,
          result.getDocuments().get(0).getRecipients().get(0).getFields().get(0).getType(),
          "field type should use enum values");
      Assertions.assertEquals(Instant.parse(createdAt), result.getCreatedAt(),
          "createdAt should parse as an instant");
      Assertions.assertEquals("cus_123",
          result.getMetadata().orElseThrow(AssertionError::new).get("customerId"),
          "metadata should round-trip");
    }
  }

  @Test
  public void createEnvelopeOmitsOptionalFieldsRecursively() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      CreateEnvelopeParams params = CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("src_123")
                  .name("Employment Agreement")
                  .recipients(java.util.Collections.singletonList(
                      EnvelopeRecipient.builder()
                          .email("anna@example.com")
                          .name("Anna Smith")
                          .build()
                  ))
                  .build()
          ))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.createEnvelope(params);

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertFalse(requestJson.has("metadata"), "metadata should be omitted");
      JsonObject requestRecipient = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertFalse(requestRecipient.has("role"), "role should be omitted");
    }
  }

  @Test
  public void createEnvelopeAsyncReturnsEnvelopeResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      CreateEnvelopeParams params = CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("src_123")
                  .name("Employment Agreement")
                  .recipients(java.util.Collections.singletonList(
                      EnvelopeRecipient.builder()
                          .email("anna@example.com")
                          .name("Anna Smith")
                          .build()
                  ))
                  .build()
          ))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createEnvelopeAsync(params).get(2, TimeUnit.SECONDS);

      Assertions.assertEquals("env_123", result.getId(), "envelope id should be present");
      Assertions.assertEquals(EnvelopeStatus.CREATED, result.getStatus(),
          "status should parse correctly");
    }
  }

  @Test
  public void extractPdfFormDataCallWithJsonResponseWithError() throws Exception {
    String errorMessage = "Invalid document id";
    Map<String, Object> payload = mapOf(
        "statusCode", 404,
        "error", "Not Found",
        "message", errorMessage
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(404)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      ExtractPdfFormDataParams params = ExtractPdfFormDataParams.builder()
          .documentId("doc_123")
          .build();

      CountDownLatch latch = new CountDownLatch(1);
      AtomicReference<JsonObject> success = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.enqueue(pdfGateClient.extractPdfFormDataCall(params),
          new PdfGateCallback<JsonObject>() {
        @Override
        public void onSuccess(okhttp3.Call call, JsonObject value) {
          success.set(value);
          latch.countDown();
        }

        @Override
        public void onFailure(okhttp3.Call call, Throwable t) {
          failure.set(t);
          latch.countDown();
        }
          });

      Assertions.assertTrue(latch.await(2, TimeUnit.SECONDS), "callback should be invoked");
      Assertions.assertNull(success.get(), "success callback should not be invoked");
      Assertions.assertNotNull(failure.get(), "failure callback should be invoked");
      Assertions.assertInstanceOf(PdfGateException.class, failure.get(),
          "failure should be PdfGateException");
      Assertions.assertEquals(
          String.format("PdfGate API request failed with status 404: %s", errorMessage),
          failure.get().getMessage(),
          "error message should include JSON message"
      );
    }
  }

  @Test
  public void extractPdfFormDataCallWithIoFailureWrapsException() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.start();
      String baseUrl = server.url("/").toString();
      server.shutdown();

      ExtractPdfFormDataParams params = ExtractPdfFormDataParams.builder()
          .documentId("doc_123")
          .build();

      CountDownLatch latch = new CountDownLatch(1);
      AtomicReference<JsonObject> success = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      PdfGate pdfGateClient = buildClient(baseUrl);
      pdfGateClient.enqueue(pdfGateClient.extractPdfFormDataCall(params),
          new PdfGateCallback<JsonObject>() {
        @Override
        public void onSuccess(okhttp3.Call call, JsonObject value) {
          success.set(value);
          latch.countDown();
        }

        @Override
        public void onFailure(okhttp3.Call call, Throwable t) {
          failure.set(t);
          latch.countDown();
        }
          });

      Assertions.assertTrue(latch.await(3, TimeUnit.SECONDS), "callback should be invoked");
      Assertions.assertNull(success.get(), "success callback should not be invoked");
      Assertions.assertNotNull(failure.get(), "failure callback should be invoked");
      Assertions.assertInstanceOf(PdfGateException.class, failure.get(),
          "failure should be PdfGateException");
      Assertions.assertNotNull(failure.get().getCause(),
          "failure should preserve the original cause");
      Assertions.assertInstanceOf(IOException.class, failure.get().getCause(),
          "failure cause should be IOException");
    }
  }

  @Test
  public void extractPdfFormDataAsyncWithJsonResponseWithError() throws Exception {
    String errorMessage = "Invalid document id";
    Map<String, Object> payload = mapOf(
        "statusCode", 404,
        "error", "Not Found",
        "message", errorMessage
    );
    String body = PdfGateJson.gson().toJson(payload);

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(404)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      ExtractPdfFormDataParams params = ExtractPdfFormDataParams.builder()
          .documentId("doc_123")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      ExecutionException exception = Assertions.assertThrows(
          ExecutionException.class,
          () -> pdfGateClient.extractPdfFormDataAsync(params).get(2, TimeUnit.SECONDS),
          "future should complete exceptionally"
      );
      Assertions.assertInstanceOf(PdfGateException.class, exception.getCause(),
          "failure should be PdfGateException");
      Assertions.assertEquals(
          String.format("PdfGate API request failed with status 404: %s", errorMessage),
          exception.getCause().getMessage(),
          "error message should include JSON message"
      );
    }
  }

  @Test
  public void extractPdfFormDataAsyncWithIoFailureWrapsException() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.start();
      String baseUrl = server.url("/").toString();
      server.shutdown();

      ExtractPdfFormDataParams params = ExtractPdfFormDataParams.builder()
          .documentId("doc_123")
          .build();

      PdfGate pdfGateClient = buildClient(baseUrl);
      ExecutionException exception = Assertions.assertThrows(
          ExecutionException.class,
          () -> pdfGateClient.extractPdfFormDataAsync(params).get(2, TimeUnit.SECONDS),
          "future should complete exceptionally"
      );
      Assertions.assertInstanceOf(PdfGateException.class, exception.getCause(),
          "failure should be PdfGateException");
      Assertions.assertTrue(
          exception.getCause().getMessage()
              .startsWith("PdfGate API request failed: Failed to connect"),
          "error message should include JSON message"
      );
    }
  }

  @Test
  public void watermarkPdfSendsFontFile() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_wm",
        "status", "completed",
        "type", "watermarked",
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      WatermarkPdfParams params = WatermarkPdfParams.builder()
          .documentId("doc_123")
          .type(WatermarkPdfParams.WatermarkType.TEXT)
          .text("Confidential")
          .fontFile(new FileParam("custom.ttf", "fake-font-bytes".getBytes(), "font/ttf"))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateDocument result = pdfGateClient.watermarkPdf(params);

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      String requestBody = request.getBody().readUtf8();
      Assertions.assertEquals("/watermark/pdf", request.getPath(), "path should be watermark/pdf");
      Assertions.assertTrue(requestBody.contains("name=\"fontFile\""),
          "multipart body should include the fontFile part");
      Assertions.assertTrue(requestBody.contains("filename=\"custom.ttf\""),
          "multipart body should include the font file name");
      Assertions.assertEquals("doc_wm", result.getId(), "document id should be parsed");
    }
  }

  @Test
  public void flattenPdfSendsFieldNames() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_flat",
        "status", "completed",
        "type", "flattened",
        "derivedFrom", "doc_123",
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      FlattenPdfParams params = FlattenPdfParams.builder()
          .documentId("doc_123")
          .fieldNames(java.util.Arrays.asList("name", "email"))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateDocument result = pdfGateClient.flattenPdf(params);

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      String requestBody = request.getBody().readUtf8();
      Assertions.assertEquals("/forms/flatten", request.getPath(), "path should be forms/flatten");
      Assertions.assertTrue(requestBody.contains("name=\"fieldNames\""),
          "multipart body should include fieldNames part");
      Assertions.assertTrue(requestBody.contains("[\"name\",\"email\"]"),
          "fieldNames should be sent as a JSON array");
      Assertions.assertTrue(requestBody.contains("name=\"jsonResponse\""),
          "multipart body should request a JSON response");
      Assertions.assertEquals("doc_flat", result.getId(), "document id should be parsed");
    }
  }

  @Test
  public void addFormFieldsSendsOverridesAndFields() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "doc_fields",
        "status", "completed",
        "type", "document_fields_added",
        "derivedFrom", "doc_123",
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      AddFormFieldsParams params = AddFormFieldsParams.builder()
          .documentId("doc_123")
          .fieldOverrides(java.util.Collections.singletonMap(
              "full_name",
              FieldOverride.builder().role("signer").fontSize(12).build()
          ))
          .fields(java.util.Collections.singletonList(
              ManualFormField.builder()
                  .name("signed_on")
                  .type(DocumentFieldType.DATE)
                  .page(1)
                  .x(10.0)
                  .y(20.0)
                  .width(100)
                  .height(24)
                  .fontSize(10)
                  .build()
          ))
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateDocument result = pdfGateClient.addFormFields(params);

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("/forms/fields", request.getPath(), "path should be forms/fields");
      JsonObject requestJson = PdfGateJson.gson()
          .fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("doc_123", requestJson.get("documentId").getAsString());
      Assertions.assertTrue(requestJson.get("jsonResponse").getAsBoolean(),
          "jsonResponse should be true");
      JsonObject overrides = requestJson.getAsJsonObject("fieldOverrides");
      Assertions.assertTrue(overrides.has("full_name"),
          "field-override keys must be preserved verbatim");
      Assertions.assertEquals("signer",
          overrides.getAsJsonObject("full_name").get("role").getAsString());
      Assertions.assertEquals(12,
          overrides.getAsJsonObject("full_name").get("fontSize").getAsInt(),
          "override option keys should be camelCase");
      JsonObject manualField = requestJson.getAsJsonArray("fields").get(0).getAsJsonObject();
      Assertions.assertEquals("signed_on", manualField.get("name").getAsString());
      Assertions.assertEquals("date", manualField.get("type").getAsString());
      Assertions.assertEquals(10, manualField.get("fontSize").getAsInt());
      Assertions.assertEquals("doc_fields", result.getId(), "document id should be parsed");
      Assertions.assertEquals(PdfGateDocument.DocumentType.DOCUMENT_FIELDS_ADDED, result.getType(),
          "document type should parse the new enum value");
    }
  }

  @Test
  public void deleteDocumentSendsDeleteRequest() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteDocument(DeleteDocumentParams.builder().documentId("doc_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/document/doc_123", request.getPath(),
          "path should target the document");
    }
  }

  @Test
  public void createWebhookSendsConfigAndParsesResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "wh_123",
        "url", "https://example.com/hook",
        "eventTypes", java.util.Collections.singletonList("envelope.completed"),
        "status", "active",
        "secret", "whsec_abc",
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      CreateWebhookParams params = CreateWebhookParams.builder()
          .url("https://example.com/hook")
          .eventTypes(java.util.Arrays.asList(
              WebhookEventType.ENVELOPE_COMPLETED,
              WebhookEventType.ENVELOPE_SENT
          ))
          .description("my hook")
          .build();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateWebhookResponse result = pdfGateClient.createWebhook(params);

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("/webhook", request.getPath(), "path should be webhook");
      JsonObject requestJson = PdfGateJson.gson()
          .fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("https://example.com/hook", requestJson.get("url").getAsString());
      Assertions.assertEquals("envelope.completed",
          requestJson.getAsJsonArray("eventTypes").get(0).getAsString(),
          "event types should serialize to their wire values");
      Assertions.assertEquals("my hook", requestJson.get("description").getAsString());

      Assertions.assertEquals("wh_123", result.getId(), "webhook id should be parsed");
      Assertions.assertEquals(WebhookStatus.ACTIVE, result.getStatus());
      Assertions.assertEquals(WebhookEventType.ENVELOPE_COMPLETED, result.getEventTypes().get(0));
      Assertions.assertEquals("whsec_abc",
          result.getSecret().orElseThrow(AssertionError::new),
          "secret should be present at creation");
    }
  }

  @Test
  public void getWebhookReturnsResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "wh_123",
        "url", "https://example.com/hook",
        "eventTypes", java.util.Collections.singletonList("envelope.sent"),
        "status", "active",
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateWebhookResponse result =
          pdfGateClient.getWebhook(GetWebhookParams.builder().id("wh_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/webhook/wh_123", request.getPath(), "path should target the webhook");
      Assertions.assertEquals("wh_123", result.getId(), "webhook id should be parsed");
      Assertions.assertFalse(result.getSecret().isPresent(),
          "secret should not be returned outside of creation");
    }
  }

  @Test
  public void voidEnvelopeSendsReasonAndParsesVoidedResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "voided",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z",
        "voidedAt", "2024-02-20T09:12:45.101Z",
        "voidReason", "Contract terms changed"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.voidEnvelope(VoidEnvelopeParams.builder()
          .id("env_123")
          .reason("Contract terms changed")
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/envelope/env_123/void", request.getPath(),
          "path should target the envelope void endpoint");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("Contract terms changed",
          requestJson.get("reason").getAsString(), "reason should be forwarded");
      Assertions.assertEquals(EnvelopeStatus.VOIDED, result.getStatus(),
          "status should parse as voided");
      Assertions.assertEquals(Optional.of("Contract terms changed"), result.getVoidReason(),
          "void reason should be parsed");
      Assertions.assertTrue(result.getVoidedAt().isPresent(),
          "voidedAt should be parsed");
    }
  }

  @Test
  public void voidEnvelopeSendsEmptyBodyWithoutReason() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "voided",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.voidEnvelope(VoidEnvelopeParams.builder().id("env_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("{}", request.getBody().readUtf8(),
          "body should be empty JSON without a reason");
    }
  }

  @Test
  public void deleteEnvelopeSendsDeleteRequest() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(200));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteEnvelope(DeleteEnvelopeParams.builder().id("env_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/envelope/env_123", request.getPath(),
          "path should target the envelope");
    }
  }

  @Test
  public void deleteWebhookSendsDeleteRequest() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteWebhook(DeleteWebhookParams.builder().id("wh_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/webhook/wh_123", request.getPath(),
          "path should target the webhook");
    }
  }

  @Test
  public void createEnvelopeSerializesStoredAndEmbeddedRecipients() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("doc_123")
                  .recipients(java.util.Collections.singletonList(
                      EnvelopeRecipient.builder()
                          .recipientId("rec_123")
                          .embedded(true)
                          .build()))
                  .build()))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      JsonObject requestRecipient = requestJson.getAsJsonArray("documents").get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertEquals("rec_123", requestRecipient.get("recipientId").getAsString(),
          "recipientId should be forwarded");
      Assertions.assertTrue(requestRecipient.get("embedded").getAsBoolean(),
          "embedded should be forwarded");
      Assertions.assertFalse(requestRecipient.has("email"),
          "unset email should be omitted from the request");
      Assertions.assertFalse(requestRecipient.has("name"),
          "unset name should be omitted from the request");
    }
  }

  @Test
  public void createEnvelopeSerializesSigningOrderAndOmitsItWhenUnset() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("doc_123")
                  .recipients(java.util.Arrays.asList(
                      EnvelopeRecipient.builder()
                          .email("anna@example.com")
                          .name("Anna Smith")
                          .signingOrder(1)
                          .build(),
                      EnvelopeRecipient.builder()
                          .email("bob@example.com")
                          .name("Bob Jones")
                          .build()))
                  .build()))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      com.google.gson.JsonArray requestRecipients = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients");
      Assertions.assertEquals(1,
          requestRecipients.get(0).getAsJsonObject().get("signingOrder").getAsInt(),
          "signingOrder should be forwarded");
      Assertions.assertFalse(requestRecipients.get(1).getAsJsonObject().has("signingOrder"),
          "unset signingOrder should be omitted from the request");
    }
  }

  @Test
  public void getEnvelopeParsesSigningOrderAndActivatedAt() throws Exception {
    String activatedAt = "2024-02-13T15:56:12.607Z";
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "in_progress",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "src_123",
            "recipients", java.util.Arrays.asList(
                mapOf(
                    "email", "anna@example.com",
                    "status", "pending",
                    "signingOrder", 1,
                    "activatedAt", activatedAt,
                    "fields", java.util.Collections.emptyList()
                ),
                mapOf(
                    "email", "bob@example.com",
                    "status", "pending",
                    "fields", java.util.Collections.emptyList()
                )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.getEnvelope(GetEnvelopeParams.builder()
          .id("env_123")
          .build());

      EnvelopeRecipientResponse activated = result.getDocuments().get(0).getRecipients().get(0);
      Assertions.assertEquals(Optional.of(1), activated.getSigningOrder(),
          "signingOrder should be parsed");
      Assertions.assertEquals(Optional.of(Instant.parse(activatedAt)),
          activated.getActivatedAt(), "activatedAt should parse as an instant");

      EnvelopeRecipientResponse pending = result.getDocuments().get(0).getRecipients().get(1);
      Assertions.assertFalse(pending.getSigningOrder().isPresent(),
          "absent signingOrder should be an empty optional");
      Assertions.assertFalse(pending.getActivatedAt().isPresent(),
          "absent activatedAt should be an empty optional");
    }
  }

  @Test
  public void createEmbedLinkSendsBodyAndParsesResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "url", "https://sign.pdfgate.com/embed/abc",
        "expiresAt", "2024-02-13T16:06:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateEmbedLinkResponse result = pdfGateClient.createEmbedLink(
          CreateEmbedLinkParams.builder()
              .id("env_123")
              .documentId("doc_123")
              .recipientId("rec_123")
              .returnUrl("https://example.com/done?session=abc")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/envelope/env_123/embed-link", request.getPath(),
          "path should target the envelope embed link endpoint");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("doc_123", requestJson.get("documentId").getAsString(),
          "documentId should be forwarded");
      Assertions.assertEquals("rec_123", requestJson.get("recipientId").getAsString(),
          "recipientId should be forwarded");
      Assertions.assertEquals("https://example.com/done?session=abc",
          requestJson.get("returnUrl").getAsString(), "returnUrl should be forwarded");
      Assertions.assertEquals("https://sign.pdfgate.com/embed/abc", result.getUrl(),
          "embed link url should be parsed");
      Assertions.assertEquals(Instant.parse("2024-02-13T16:06:12.607Z"), result.getExpiresAt(),
          "expiresAt should be parsed");
    }
  }

  @Test
  public void changeEnvelopeRecipientSendsBodyAndParsesEnvelopeResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "in_progress",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "doc_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "recipientId", "rec_new",
                "email", "maria@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.changeEnvelopeRecipient(
          ChangeEnvelopeRecipientParams.builder()
              .id("env_123")
              .recipientId("rec_old")
              .documentIds(java.util.Collections.singletonList("doc_123"))
              .newRecipientId("rec_new")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/envelope/env_123/change-recipient", request.getPath(),
          "path should target the envelope change recipient endpoint");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals(3, requestJson.size(),
          "body should only contain the recipient ids and the document ids");
      Assertions.assertEquals("rec_old", requestJson.get("recipientId").getAsString(),
          "recipientId should be forwarded");
      Assertions.assertEquals(1, requestJson.getAsJsonArray("documentIds").size(),
          "documentIds should be forwarded");
      Assertions.assertEquals("doc_123",
          requestJson.getAsJsonArray("documentIds").get(0).getAsString(),
          "documentIds should be forwarded");
      Assertions.assertEquals("rec_new", requestJson.get("newRecipientId").getAsString(),
          "newRecipientId should be forwarded");
      Assertions.assertEquals("env_123", result.getId(), "envelope id should be parsed");
      Assertions.assertEquals(EnvelopeStatus.IN_PROGRESS, result.getStatus(),
          "status should parse as in progress");
      Assertions.assertEquals(Optional.of("rec_new"),
          result.getDocuments().get(0).getRecipients().get(0).getRecipientId(),
          "new recipient id should be parsed");
    }
  }

  @Test
  public void changeEnvelopeRecipientOmitsDocumentIdsWhenUnset() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.changeEnvelopeRecipient(ChangeEnvelopeRecipientParams.builder()
          .id("env_123")
          .recipientId("rec_old")
          .newRecipientId("rec_new")
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("/envelope/env_123/change-recipient", request.getPath(),
          "path should target the envelope change recipient endpoint");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertFalse(requestJson.has("documentIds"),
          "unset documentIds should be omitted from the request");
      Assertions.assertEquals(2, requestJson.size(),
          "body should only contain the recipient ids");
      Assertions.assertEquals("rec_old", requestJson.get("recipientId").getAsString(),
          "recipientId should be forwarded");
      Assertions.assertEquals("rec_new", requestJson.get("newRecipientId").getAsString(),
          "newRecipientId should be forwarded");
    }
  }

  @Test
  public void changeEnvelopeRecipientAsyncReturnsEnvelopeResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.changeEnvelopeRecipientAsync(
          ChangeEnvelopeRecipientParams.builder()
              .id("env_123")
              .recipientId("rec_old")
              .newRecipientId("rec_new")
              .build()).get(2, TimeUnit.SECONDS);

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/envelope/env_123/change-recipient", request.getPath(),
          "path should target the envelope change recipient endpoint");
      Assertions.assertEquals("env_123", result.getId(), "envelope id should be parsed");
      Assertions.assertEquals(EnvelopeStatus.CREATED, result.getStatus(),
          "status should parse as created");
    }
  }

  @Test
  public void changeEnvelopeRecipientRequiresTheEnvelopeAndRecipientIds() {
    PdfGate pdfGateClient = buildClient("http://localhost");

    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.changeEnvelopeRecipientCall(ChangeEnvelopeRecipientParams.builder()
            .recipientId("rec_old")
            .newRecipientId("rec_new")
            .build()),
        "a missing envelope id should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.changeEnvelopeRecipientCall(ChangeEnvelopeRecipientParams.builder()
            .id("env_123")
            .newRecipientId("rec_new")
            .build()),
        "a missing recipientId should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.changeEnvelopeRecipientCall(ChangeEnvelopeRecipientParams.builder()
            .id("env_123")
            .recipientId("rec_old")
            .build()),
        "a missing newRecipientId should be rejected");
  }

  @Test
  public void webhookEventTypeSerializesTheEnvelopeRecipientChangedEvent() {
    Assertions.assertEquals("\"envelope.recipient.changed\"",
        PdfGateJson.gson().toJson(WebhookEventType.ENVELOPE_RECIPIENT_CHANGED),
        "event type should serialize to its wire value");
    Assertions.assertEquals(WebhookEventType.ENVELOPE_RECIPIENT_CHANGED,
        PdfGateJson.gson().fromJson("\"envelope.recipient.changed\"", WebhookEventType.class),
        "event type should parse from its wire value");
  }

  @Test
  public void createRecipientSendsBodyAndParsesResponse() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com",
        "name", "Anna Smith",
        "metadata", mapOf("customerId", "cus_123"),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.createRecipient(
          CreateRecipientParams.builder()
              .email("Anna@Example.com")
              .name("Anna Smith")
              .metadata(mapOf("customerId", "cus_123"))
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/recipient", request.getPath(),
          "path should target the recipient endpoint");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("Anna@Example.com", requestJson.get("email").getAsString(),
          "email should be forwarded");
      Assertions.assertEquals("Anna Smith", requestJson.get("name").getAsString(),
          "name should be forwarded");
      Assertions.assertEquals("rec_123", result.getId(), "recipient id should be parsed");
      Assertions.assertEquals("anna@example.com", result.getEmail(),
          "email should be parsed lowercased as stored");
      Assertions.assertEquals(Optional.of("Anna Smith"), result.getName(),
          "name should be parsed");
      Assertions.assertTrue(result.getCreatedAt().isPresent(), "createdAt should be parsed");
      Assertions.assertFalse(result.getLastUsedAt().isPresent(),
          "lastUsedAt should be absent for a new recipient");
    }
  }

  @Test
  public void listRecipientsEncodesEmailAndParsesWrapper() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "recipients", java.util.Collections.singletonList(mapOf(
            "id", "rec_123",
            "email", "anna+test@example.com",
            "createdAt", "2024-02-13T15:56:12.607Z"
        ))
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientListResponse result = pdfGateClient.listRecipients(
          ListRecipientsParams.builder()
              .email("Anna+Test@Example.com")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/recipients", request.getRequestUrl().encodedPath(),
          "path should target the recipients endpoint");
      Assertions.assertEquals("Anna+Test@Example.com",
          request.getRequestUrl().queryParameter("email"),
          "email should be sent URL-encoded as a query parameter");
      Assertions.assertEquals(1, result.getRecipients().size(),
          "recipients wrapper should be parsed");
      Assertions.assertEquals("rec_123", result.getRecipients().get(0).getId(),
          "recipient id should be parsed");
    }
  }

  @Test
  public void getRecipientSendsGetRequest() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.getRecipient(GetRecipientParams.builder()
          .id("rec_123")
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/recipient/rec_123", request.getPath(),
          "path should target the recipient");
      Assertions.assertEquals("rec_123", result.getId(), "recipient id should be parsed");
    }
  }

  @Test
  public void updateRecipientSendsPatchRequest() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com",
        "name", "Anna Smith-Jones",
        "updatedAt", "2024-02-20T09:12:45.101Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.updateRecipient(
          UpdateRecipientParams.builder()
              .id("rec_123")
              .name("Anna Smith-Jones")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("PATCH", request.getMethod(), "method should be PATCH");
      Assertions.assertEquals("/recipient/rec_123", request.getPath(),
          "path should target the recipient");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("Anna Smith-Jones", requestJson.get("name").getAsString(),
          "name should be forwarded");
      Assertions.assertFalse(requestJson.has("id"),
          "id should not be sent in the request body");
      Assertions.assertFalse(requestJson.has("email"),
          "email should not be sent in the request body");
      Assertions.assertEquals(Optional.of("Anna Smith-Jones"), result.getName(),
          "updated name should be parsed");
      Assertions.assertTrue(result.getUpdatedAt().isPresent(), "updatedAt should be parsed");
    }
  }

  @Test
  public void deleteRecipientSendsDeleteRequestWithoutBody() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteRecipient(DeleteRecipientParams.builder().id("rec_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/recipient/rec_123", request.getPath(),
          "path should target the recipient");
      Assertions.assertEquals(0, request.getBodySize(), "delete should send no body");
    }
  }

  @Test
  public void requestRecipientSignatureSendsPostWithoutBodyAndParsesPendingSignature()
      throws Exception {
    String requestedAt = "2024-02-13T15:56:12.607Z";
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com",
        "signature", mapOf(
            "status", "pending",
            "requestedAt", requestedAt,
            "useCount", 0
        )
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.requestRecipientSignature(
          RequestRecipientSignatureParams.builder()
              .id("rec_123")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/recipient/rec_123/signature/request", request.getPath(),
          "path should target the recipient signature request");
      Assertions.assertEquals(0, request.getBodySize(), "request should send no body");

      Assertions.assertTrue(result.getSignature().isPresent(), "signature should be parsed");
      PdfGateRecipientStoredSignature signature = result.getSignature().get();
      Assertions.assertEquals(StoredSignatureStatus.PENDING, signature.getStatus(),
          "status should be pending");
      Assertions.assertEquals(Optional.of(Instant.parse(requestedAt)),
          signature.getRequestedAt(), "requestedAt should parse as an instant");
      Assertions.assertEquals(0, signature.getUseCount(), "useCount should be parsed");
      Assertions.assertFalse(signature.getAdoptionMethod().isPresent(),
          "absent adoptionMethod should be an empty optional");
      Assertions.assertFalse(signature.getEnrolledAt().isPresent(),
          "absent enrolledAt should be an empty optional");
      Assertions.assertFalse(signature.getImage().isPresent(),
          "absent image should be an empty optional");
    }
  }

  @Test
  public void getRecipientParsesActiveStoredSignature() throws Exception {
    String requestedAt = "2024-02-13T15:56:12.607Z";
    String enrolledAt = "2024-02-14T10:02:33.000Z";
    String lastUsedAt = "2024-02-20T09:12:45.101Z";
    String image = "data:image/png;base64,iVBORw0KGgo=";
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com",
        "signature", mapOf(
            "status", "active",
            "requestedAt", requestedAt,
            "adoptionMethod", "draw_signature",
            "enrolledAt", enrolledAt,
            "lastUsedAt", lastUsedAt,
            "useCount", 3,
            "image", image
        )
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.getRecipient(GetRecipientParams.builder()
          .id("rec_123")
          .build());

      Assertions.assertTrue(result.getSignature().isPresent(), "signature should be parsed");
      PdfGateRecipientStoredSignature signature = result.getSignature().get();
      Assertions.assertEquals(StoredSignatureStatus.ACTIVE, signature.getStatus(),
          "status should be active");
      Assertions.assertEquals(Optional.of(SignatureAdoptionMethod.DRAW_SIGNATURE),
          signature.getAdoptionMethod(), "adoptionMethod should be parsed");
      Assertions.assertEquals(Optional.of(Instant.parse(requestedAt)),
          signature.getRequestedAt(), "requestedAt should parse as an instant");
      Assertions.assertEquals(Optional.of(Instant.parse(enrolledAt)),
          signature.getEnrolledAt(), "enrolledAt should parse as an instant");
      Assertions.assertEquals(Optional.of(Instant.parse(lastUsedAt)),
          signature.getLastUsedAt(), "lastUsedAt should parse as an instant");
      Assertions.assertEquals(3, signature.getUseCount(), "useCount should be parsed");
      Assertions.assertEquals(Optional.of(image), signature.getImage(),
          "image should be parsed");
      Assertions.assertFalse(signature.getRevokedAt().isPresent(),
          "absent revokedAt should be an empty optional");
    }
  }

  @Test
  public void getRecipientWithoutSignatureHasEmptyOptional() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.getRecipient(GetRecipientParams.builder()
          .id("rec_123")
          .build());

      Assertions.assertFalse(result.getSignature().isPresent(),
          "absent signature should be an empty optional");
    }
  }

  @Test
  public void removeRecipientSignatureSendsDeleteAndParsesRevokedSignature() throws Exception {
    String revokedAt = "2024-03-01T08:00:00.000Z";
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "rec_123",
        "email", "anna@example.com",
        "signature", mapOf(
            "status", "revoked",
            "adoptionMethod", "type_signature",
            "revokedAt", revokedAt,
            "useCount", 2
        )
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(200)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateRecipientResponse result = pdfGateClient.removeRecipientSignature(
          RemoveRecipientSignatureParams.builder()
              .id("rec_123")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/recipient/rec_123/signature", request.getPath(),
          "path should target the recipient signature");

      Assertions.assertTrue(result.getSignature().isPresent(), "signature should be parsed");
      PdfGateRecipientStoredSignature signature = result.getSignature().get();
      Assertions.assertEquals(StoredSignatureStatus.REVOKED, signature.getStatus(),
          "status should be revoked");
      Assertions.assertEquals(Optional.of(Instant.parse(revokedAt)),
          signature.getRevokedAt(), "revokedAt should parse as an instant");
      Assertions.assertEquals(Optional.of(SignatureAdoptionMethod.TYPE_SIGNATURE),
          signature.getAdoptionMethod(), "adoptionMethod should be parsed");
      Assertions.assertEquals(2, signature.getUseCount(), "useCount should be parsed");
    }
  }

  @Test
  public void createEnvelopeSerializesAutoSignAndSendSignedCopyAndParsesThemBack()
      throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "doc_123",
            "recipients", java.util.Arrays.asList(
                mapOf(
                    "email", "anna@example.com",
                    "status", "pending",
                    "signingOrder", 1,
                    "autoSign", false,
                    "sendSignedCopy", true,
                    "fields", java.util.Collections.emptyList()
                ),
                mapOf(
                    "email", "ceo@example.com",
                    "recipientId", "rec_123",
                    "status", "pending",
                    "signingOrder", 2,
                    "autoSign", true,
                    "sendSignedCopy", false,
                    "fields", java.util.Collections.emptyList()
                )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse()
          .setResponseCode(201)
          .setHeader("Content-Type", "application/json")
          .setBody(body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .documents(java.util.Collections.singletonList(
              EnvelopeDocument.builder()
                  .sourceDocumentId("doc_123")
                  .recipients(java.util.Arrays.asList(
                      EnvelopeRecipient.builder()
                          .email("anna@example.com")
                          .name("Anna Smith")
                          .signingOrder(1)
                          .build(),
                      EnvelopeRecipient.builder()
                          .recipientId("rec_123")
                          .signingOrder(2)
                          .autoSign(true)
                          .sendSignedCopy(false)
                          .build()))
                  .build()))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      com.google.gson.JsonArray requestRecipients = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients");
      JsonObject emailed = requestRecipients.get(0).getAsJsonObject();
      Assertions.assertFalse(emailed.has("autoSign"),
          "unset autoSign should be omitted from the request");
      Assertions.assertFalse(emailed.has("sendSignedCopy"),
          "unset sendSignedCopy should be omitted from the request");
      JsonObject automatic = requestRecipients.get(1).getAsJsonObject();
      Assertions.assertTrue(automatic.get("autoSign").getAsBoolean(),
          "autoSign should be forwarded");
      Assertions.assertFalse(automatic.get("sendSignedCopy").getAsBoolean(),
          "sendSignedCopy should be forwarded");

      EnvelopeRecipientResponse emailedResponse =
          result.getDocuments().get(0).getRecipients().get(0);
      Assertions.assertFalse(emailedResponse.isAutoSign(), "autoSign should be parsed");
      Assertions.assertTrue(emailedResponse.isSendSignedCopy(),
          "sendSignedCopy should be parsed");
      EnvelopeRecipientResponse automaticResponse =
          result.getDocuments().get(0).getRecipients().get(1);
      Assertions.assertTrue(automaticResponse.isAutoSign(), "autoSign should be parsed");
      Assertions.assertFalse(automaticResponse.isSendSignedCopy(),
          "sendSignedCopy should be parsed");
    }
  }

  private String brandingJson(Object... extra) {
    Map<String, Object> branding = mapOf(
        "id", "brd_123",
        "name", "Acme",
        "isDefault", false,
        "logoUrl", "https://api.pdfgate.com/branding/logo/abc.png",
        "logoWidth", 240,
        "logoHeight", 60,
        "createdAt", "2026-12-24T10:00:00.000Z"
    );
    branding.putAll(mapOf(extra));
    return PdfGateJson.gson().toJson(branding);
  }

  private MockResponse jsonResponse(int status, String body) {
    return new MockResponse()
        .setResponseCode(status)
        .setHeader("Content-Type", "application/json")
        .setBody(body);
  }

  private FileParam logoFile() {
    return new FileParam("logo.png",
        "logo-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  @Test
  public void createEnvelopeSendsBrandingRequestTextAndViewersAndParsesThemBack()
      throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "brandingId", "brd_123",
        "requestSubject", "Please sign {{documentName}}",
        "requestNote", "Hi {{recipientName}},\nplease sign.",
        "viewers", java.util.Arrays.asList(
            mapOf("email", "viewer@example.com", "name", "Vera Viewer"),
            mapOf("email", "second@example.com", "name", "Sam Second",
                "previewLink", "https://sign.pdfgate.com/preview/abc")
        ),
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "doc_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "requestSubject", "For you only",
                "requestNote", "A message for one recipient.",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .brandingId("brd_123")
          .requestSubject("Please sign {{documentName}}")
          .requestNote("Hi {{recipientName}},\nplease sign.")
          .viewers(java.util.Collections.singletonList(EnvelopeViewer.builder()
              .email("viewer@example.com")
              .name("Vera Viewer")
              .build()))
          .documents(java.util.Collections.singletonList(EnvelopeDocument.builder()
              .sourceDocumentId("doc_123")
              .name("Agreement")
              .recipients(java.util.Collections.singletonList(EnvelopeRecipient.builder()
                  .email("anna@example.com")
                  .name("Anna Smith")
                  .requestSubject("For you only")
                  .requestNote("A message for one recipient.")
                  .build()))
              .build()))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/envelope", request.getPath(), "path should be /envelope");
      JsonObject requestJson =
          PdfGateJson.gson().fromJson(request.getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals("brd_123", requestJson.get("brandingId").getAsString(),
          "brandingId should be forwarded");
      Assertions.assertFalse(requestJson.has("noBranding"),
          "noBranding should never be part of the request");
      Assertions.assertEquals("Please sign {{documentName}}",
          requestJson.get("requestSubject").getAsString(), "requestSubject should be forwarded");
      Assertions.assertEquals("Hi {{recipientName}},\nplease sign.",
          requestJson.get("requestNote").getAsString(),
          "requestNote should be forwarded with its line break");
      Assertions.assertEquals(1, requestJson.getAsJsonArray("viewers").size(),
          "viewers should be forwarded");
      JsonObject requestViewer = requestJson.getAsJsonArray("viewers").get(0).getAsJsonObject();
      Assertions.assertEquals(2, requestViewer.size(),
          "a viewer should only carry its email and name");
      Assertions.assertEquals("viewer@example.com", requestViewer.get("email").getAsString(),
          "viewer email should be forwarded");
      Assertions.assertEquals("Vera Viewer", requestViewer.get("name").getAsString(),
          "viewer name should be forwarded");
      JsonObject requestRecipient = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertEquals("For you only",
          requestRecipient.get("requestSubject").getAsString(),
          "recipient requestSubject should be forwarded");
      Assertions.assertEquals("A message for one recipient.",
          requestRecipient.get("requestNote").getAsString(),
          "recipient requestNote should be forwarded");

      Assertions.assertEquals(Optional.of("brd_123"), result.getBrandingId(),
          "brandingId should be parsed");
      Assertions.assertEquals(Optional.of("Please sign {{documentName}}"),
          result.getRequestSubject(), "requestSubject should be parsed");
      Assertions.assertEquals(Optional.of("Hi {{recipientName}},\nplease sign."),
          result.getRequestNote(), "requestNote should be parsed");
      Assertions.assertTrue(result.getViewers().isPresent(), "viewers should be parsed");
      Assertions.assertEquals(2, result.getViewers().get().size(), "both viewers should be parsed");
      EnvelopeViewerResponse firstViewer = result.getViewers().get().get(0);
      Assertions.assertEquals("viewer@example.com", firstViewer.getEmail(),
          "viewer email should be parsed");
      Assertions.assertEquals("Vera Viewer", firstViewer.getName(),
          "viewer name should be parsed");
      Assertions.assertFalse(firstViewer.getPreviewLink().isPresent(),
          "previewLink should be empty until a document is completed");
      Assertions.assertEquals(Optional.of("https://sign.pdfgate.com/preview/abc"),
          result.getViewers().get().get(1).getPreviewLink(), "previewLink should be parsed");
      EnvelopeRecipientResponse recipient =
          result.getDocuments().get(0).getRecipients().get(0);
      Assertions.assertEquals(Optional.of("For you only"), recipient.getRequestSubject(),
          "recipient requestSubject should be parsed");
      Assertions.assertEquals(Optional.of("A message for one recipient."),
          recipient.getRequestNote(), "recipient requestNote should be parsed");
    }
  }

  @Test
  public void createEnvelopeOmitsBrandingRequestTextAndViewersWhenUnset() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "doc_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(java.util.Collections.singletonList(EnvelopeDocument.builder()
              .sourceDocumentId("doc_123")
              .name("Agreement")
              .recipients(java.util.Collections.singletonList(EnvelopeRecipient.builder()
                  .email("anna@example.com")
                  .name("Anna Smith")
                  .build()))
              .build()))
          .build());

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertFalse(requestJson.has("brandingId"),
          "unset brandingId should be omitted so the account default applies");
      Assertions.assertFalse(requestJson.has("noBranding"),
          "noBranding should never be part of the request");
      Assertions.assertFalse(requestJson.has("requestSubject"),
          "unset requestSubject should be omitted");
      Assertions.assertFalse(requestJson.has("requestNote"),
          "unset requestNote should be omitted");
      Assertions.assertFalse(requestJson.has("viewers"), "unset viewers should be omitted");
      Assertions.assertFalse(requestBody.contains("null"),
          "the request should carry no null values");
      JsonObject requestRecipient = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertFalse(requestRecipient.has("requestSubject"),
          "unset recipient requestSubject should be omitted");
      Assertions.assertFalse(requestRecipient.has("requestNote"),
          "unset recipient requestNote should be omitted");

      Assertions.assertFalse(result.getBrandingId().isPresent(),
          "brandingId should be empty when absent");
      Assertions.assertFalse(result.getRequestSubject().isPresent(),
          "requestSubject should be empty when absent");
      Assertions.assertFalse(result.getRequestNote().isPresent(),
          "requestNote should be empty when absent");
      Assertions.assertFalse(result.getViewers().isPresent(),
          "viewers should be empty when absent");
      EnvelopeRecipientResponse recipient =
          result.getDocuments().get(0).getRecipients().get(0);
      Assertions.assertFalse(recipient.getRequestSubject().isPresent(),
          "recipient requestSubject should be empty when absent");
      Assertions.assertFalse(recipient.getRequestNote().isPresent(),
          "recipient requestNote should be empty when absent");
    }
  }

  @Test
  public void createEnvelopeSendsNullBrandingIdForNoBranding() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.emptyList(),
        "createdAt", "2024-02-13T15:56:12.607Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, body));
      server.enqueue(jsonResponse(201, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      java.util.List<EnvelopeDocument> documents =
          java.util.Collections.singletonList(EnvelopeDocument.builder()
              .sourceDocumentId("doc_123")
              .name("Agreement")
              .recipients(java.util.Collections.singletonList(EnvelopeRecipient.builder()
                  .email("anna@example.com")
                  .name("Anna Smith")
                  .build()))
              .build());
      pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(documents)
          .metadata(java.util.Collections.singletonMap("customerId", "cus_123"))
          .noBranding(true)
          .build());
      pdfGateClient.createEnvelope(CreateEnvelopeParams.builder()
          .requesterName("John Doe")
          .documents(documents)
          .brandingId("brd_123")
          .noBranding(true)
          .build());

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      Assertions.assertTrue(requestBody.contains("\"brandingId\":null"),
          "the request should carry an explicit null brandingId");
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertTrue(requestJson.get("brandingId").isJsonNull(),
          "brandingId should be a JSON null");
      Assertions.assertFalse(requestJson.has("noBranding"),
          "noBranding should never be part of the request");
      Assertions.assertEquals(4, requestJson.size(),
          "body should hold documents, requesterName, metadata and the null brandingId");
      Assertions.assertEquals("John Doe", requestJson.get("requesterName").getAsString(),
          "requesterName should be forwarded");
      Assertions.assertEquals("cus_123",
          requestJson.getAsJsonObject("metadata").get("customerId").getAsString(),
          "metadata should be forwarded");
      JsonObject requestRecipient = requestJson.getAsJsonArray("documents")
          .get(0)
          .getAsJsonObject()
          .getAsJsonArray("recipients")
          .get(0)
          .getAsJsonObject();
      Assertions.assertEquals(2, requestRecipient.size(),
          "unset recipient values should still be omitted, not sent as null");

      String secondBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      JsonObject secondJson = PdfGateJson.gson().fromJson(secondBody, JsonObject.class);
      Assertions.assertTrue(secondJson.get("brandingId").isJsonNull(),
          "noBranding should win over a brandingId");
    }
  }

  @Test
  public void createBrandingSendsMultipartAndParsesResponse() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, brandingJson(
          "isDefault", true,
          "primaryColor", "#0055d4",
          "metadata", mapOf("source", "test"),
          "updatedAt", "2026-12-24T11:00:00.000Z")));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.createBranding(CreateBrandingParams.builder()
          .name("Acme")
          .logo(logoFile())
          .primaryColor("#0055d4")
          .isDefault(true)
          .metadata(mapOf("source", "test"))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/branding", request.getPath(), "path should be /branding");
      Assertions.assertEquals("Bearer test_mock_key", request.getHeader("Authorization"),
          "the API key should be sent");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("multipart/form-data"),
          "content type should be multipart");
      String requestBody = request.getBody().readUtf8();
      Assertions.assertTrue(requestBody.contains("name=\"logo\"; filename=\"logo.png\""),
          "logo part should be present");
      Assertions.assertTrue(requestBody.contains("Content-Type: image/png"),
          "logo part should carry the image content type");
      Assertions.assertTrue(requestBody.contains("logo-bytes"), "logo bytes should be sent");
      Assertions.assertEquals("Acme", multipartValue(requestBody, "name"),
          "name part should be present");
      Assertions.assertEquals("#0055d4", multipartValue(requestBody, "primaryColor"),
          "primaryColor part should be present");
      Assertions.assertEquals("true", multipartValue(requestBody, "isDefault"),
          "isDefault part should be sent as text");
      Assertions.assertEquals("{\"source\":\"test\"}", multipartValue(requestBody, "metadata"),
          "metadata part should be sent as JSON text");

      Assertions.assertEquals("brd_123", result.getId(), "id should be parsed");
      Assertions.assertEquals("Acme", result.getName(), "name should be parsed");
      Assertions.assertTrue(result.isDefault(), "isDefault should be parsed");
      Assertions.assertEquals("https://api.pdfgate.com/branding/logo/abc.png",
          result.getLogoUrl(), "logoUrl should be parsed");
      Assertions.assertEquals(240, result.getLogoWidth(), "logoWidth should be parsed");
      Assertions.assertEquals(60, result.getLogoHeight(), "logoHeight should be parsed");
      Assertions.assertEquals(Optional.of("#0055d4"), result.getPrimaryColor(),
          "primaryColor should be parsed");
      Assertions.assertEquals("test", result.getMetadata().get().get("source"),
          "metadata should be parsed");
      Assertions.assertEquals(Instant.parse("2026-12-24T10:00:00.000Z"), result.getCreatedAt(),
          "createdAt should be parsed");
      Assertions.assertEquals(Optional.of(Instant.parse("2026-12-24T11:00:00.000Z")),
          result.getUpdatedAt(), "updatedAt should be parsed");
    }
  }

  private String multipartValue(String multipartBody, String partName) {
    java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(
        "name=\"" + partName + "\"\r\n(?:Content-Length: \\d+\r\n)?\r\n(.*?)\r\n--",
        java.util.regex.Pattern.DOTALL).matcher(multipartBody);
    return matcher.find() ? matcher.group(1) : null;
  }

  @Test
  public void createBrandingOmitsUnsetPartsAndParsesAbsentValues() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, brandingJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.createBranding(CreateBrandingParams.builder()
          .name("Acme")
          .logo(new FileParam("logo.jpg", new byte[] {1, 2, 3}, "image/jpeg"))
          .build());

      String requestBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      Assertions.assertTrue(requestBody.contains("name=\"logo\"; filename=\"logo.jpg\""),
          "logo part should be present");
      Assertions.assertTrue(requestBody.contains("Content-Type: image/jpeg"),
          "an explicit logo content type should be used");
      Assertions.assertEquals("Acme", multipartValue(requestBody, "name"),
          "name part should be present");
      Assertions.assertFalse(requestBody.contains("name=\"primaryColor\""),
          "unset primaryColor should be omitted");
      Assertions.assertFalse(requestBody.contains("name=\"isDefault\""),
          "unset isDefault should be omitted");
      Assertions.assertFalse(requestBody.contains("name=\"metadata\""),
          "unset metadata should be omitted");

      Assertions.assertFalse(result.isDefault(), "isDefault should be parsed");
      Assertions.assertFalse(result.getPrimaryColor().isPresent(),
          "primaryColor should be empty when absent");
      Assertions.assertFalse(result.getMetadata().isPresent(),
          "metadata should be empty when absent");
      Assertions.assertFalse(result.getUpdatedAt().isPresent(),
          "updatedAt should be empty when absent");
    }
  }

  @Test
  public void createBrandingRequiresNameAndLogo() {
    PdfGate pdfGateClient = buildClient("http://localhost");

    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createBrandingCall(null), "missing params should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createBrandingCall(CreateBrandingParams.builder()
            .logo(logoFile())
            .build()),
        "a missing name should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createBrandingCall(CreateBrandingParams.builder()
            .name("Acme")
            .build()),
        "a missing logo should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createBrandingCall(CreateBrandingParams.builder()
            .name("Acme")
            .logo(new FileParam("logo.png", new byte[0]))
            .build()),
        "an empty logo should be rejected");
  }

  @Test
  public void listBrandingsSendsGetRequestAndParsesWrapper() throws Exception {
    String body = "{\"brandings\":[" + brandingJson("id", "brd_new", "isDefault", true) + ","
        + brandingJson("id", "brd_old") + "]}";

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingListResponse result = pdfGateClient.listBrandings();

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/brandings", request.getPath(), "path should be /brandings");
      Assertions.assertEquals("Bearer test_mock_key", request.getHeader("Authorization"),
          "the API key should be sent");
      Assertions.assertEquals(2, result.getBrandings().size(), "both brandings should be parsed");
      Assertions.assertEquals("brd_new", result.getBrandings().get(0).getId(),
          "the order of the response should be kept");
      Assertions.assertTrue(result.getBrandings().get(0).isDefault(),
          "isDefault should be parsed");
      Assertions.assertEquals("brd_old", result.getBrandings().get(1).getId(),
          "the order of the response should be kept");
    }
  }

  @Test
  public void getBrandingSendsGetRequestAndParsesResponse() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, brandingJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.getBranding(
          GetBrandingParams.builder().id("brd_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/branding/brd_123", request.getPath(),
          "path should target the branding");
      Assertions.assertEquals("brd_123", result.getId(), "id should be parsed");
      Assertions.assertEquals(240, result.getLogoWidth(), "logoWidth should be parsed");
    }
  }

  @Test
  public void updateBrandingSendsOnlyTheSetValuesAsJson() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, brandingJson("name", "Renamed")));
      server.enqueue(jsonResponse(200, brandingJson("name", "Renamed")));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.updateBranding(
          UpdateBrandingParams.builder()
              .id("brd_123")
              .name("Renamed")
              .build());
      pdfGateClient.updateBranding(UpdateBrandingParams.builder()
          .id("brd_123")
          .primaryColor("#1a1a1a")
          .isDefault(false)
          .metadata(mapOf("team", "sales"))
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("PATCH", request.getMethod(), "method should be PATCH");
      Assertions.assertEquals("/branding/brd_123", request.getPath(),
          "path should target the branding");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("application/json"),
          "content type should be JSON when no logo is given");
      Assertions.assertEquals("{\"name\":\"Renamed\"}", request.getBody().readUtf8(),
          "body should only contain the name");
      Assertions.assertEquals("Renamed", result.getName(), "name should be parsed");

      JsonObject secondJson = PdfGateJson.gson().fromJson(
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals(3, secondJson.size(), "body should only contain the set values");
      Assertions.assertEquals("#1a1a1a", secondJson.get("primaryColor").getAsString(),
          "primaryColor should be forwarded");
      Assertions.assertFalse(secondJson.get("isDefault").getAsBoolean(),
          "a false isDefault should be forwarded");
      Assertions.assertEquals("sales",
          secondJson.getAsJsonObject("metadata").get("team").getAsString(),
          "metadata should be forwarded");
    }
  }

  @Test
  public void updateBrandingSendsAnEmptyColourToRemoveIt() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, brandingJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.updateBranding(
          UpdateBrandingParams.builder()
              .id("brd_123")
              .primaryColor("")
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("{\"primaryColor\":\"\"}", request.getBody().readUtf8(),
          "an empty colour should be sent as an empty string");
      Assertions.assertFalse(result.getPrimaryColor().isPresent(),
          "primaryColor should be empty after it was removed");
    }
  }

  @Test
  public void updateBrandingSendsMultipartWhenALogoIsGiven() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, brandingJson("logoWidth", 120, "logoHeight", 120)));
      server.enqueue(jsonResponse(200, brandingJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse result = pdfGateClient.updateBranding(
          UpdateBrandingParams.builder()
              .id("brd_123")
              .logo(logoFile())
              .primaryColor("")
              .isDefault(false)
              .metadata(mapOf("team", "sales"))
              .build());
      pdfGateClient.updateBranding(UpdateBrandingParams.builder()
          .id("brd_123")
          .logo(logoFile())
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("PATCH", request.getMethod(), "method should be PATCH");
      Assertions.assertEquals("/branding/brd_123", request.getPath(),
          "path should target the branding");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("multipart/form-data"),
          "content type should be multipart when a logo is given");
      String requestBody = request.getBody().readUtf8();
      Assertions.assertTrue(requestBody.contains("name=\"logo\"; filename=\"logo.png\""),
          "logo part should be present");
      Assertions.assertEquals("", multipartValue(requestBody, "primaryColor"),
          "an empty colour should be sent as an empty part");
      Assertions.assertEquals("false", multipartValue(requestBody, "isDefault"),
          "isDefault part should be sent as text");
      Assertions.assertEquals("{\"team\":\"sales\"}", multipartValue(requestBody, "metadata"),
          "metadata part should be sent as JSON text");
      Assertions.assertFalse(requestBody.contains("name=\"name\""),
          "unset name should be omitted");
      Assertions.assertEquals(120, result.getLogoWidth(), "logoWidth should be parsed");

      String secondBody = server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8();
      Assertions.assertTrue(secondBody.contains("name=\"logo\"; filename=\"logo.png\""),
          "logo part should be present");
      Assertions.assertFalse(secondBody.contains("name=\"primaryColor\""),
          "unset primaryColor should be omitted so the colour stays");
      Assertions.assertFalse(secondBody.contains("name=\"isDefault\""),
          "unset isDefault should be omitted");
      Assertions.assertFalse(secondBody.contains("name=\"metadata\""),
          "unset metadata should be omitted");
    }
  }

  @Test
  public void deleteBrandingSendsDeleteRequestWithoutBody() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteBranding(DeleteBrandingParams.builder().id("brd_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/branding/brd_123", request.getPath(),
          "path should target the branding");
      Assertions.assertEquals(0, request.getBodySize(), "delete should send no body");
    }
  }

  @Test
  public void brandingMethodsRequireAnId() {
    PdfGate pdfGateClient = buildClient("http://localhost");

    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.getBrandingCall(GetBrandingParams.builder().build()),
        "a missing id should be rejected on get");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.updateBrandingCall(UpdateBrandingParams.builder().name("Acme").build()),
        "a missing id should be rejected on update");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.updateBrandingCall(UpdateBrandingParams.builder()
            .id("brd_123")
            .logo(new FileParam("logo.png", new byte[0]))
            .build()),
        "an empty logo should be rejected on update");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.deleteBrandingCall(DeleteBrandingParams.builder().build()),
        "a missing id should be rejected on delete");
  }

  @Test
  public void brandingAsyncMethodsReturnParsedResponses() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, brandingJson()));
      server.enqueue(jsonResponse(200, "{\"brandings\":[" + brandingJson() + "]}"));
      server.enqueue(jsonResponse(200, brandingJson()));
      server.enqueue(jsonResponse(200, brandingJson("name", "Renamed")));
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateBrandingResponse created = pdfGateClient.createBrandingAsync(
          CreateBrandingParams.builder().name("Acme").logo(logoFile()).build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("brd_123", created.getId(), "created branding should be parsed");
      Assertions.assertEquals("POST /branding", methodAndPath(server),
          "create should post to /branding");

      PdfGateBrandingListResponse listed =
          pdfGateClient.listBrandingsAsync().get(2, TimeUnit.SECONDS);
      Assertions.assertEquals(1, listed.getBrandings().size(), "the list should be parsed");
      Assertions.assertEquals("GET /brandings", methodAndPath(server),
          "list should get /brandings");

      PdfGateBrandingResponse fetched = pdfGateClient.getBrandingAsync(
          GetBrandingParams.builder().id("brd_123").build()).get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("brd_123", fetched.getId(), "fetched branding should be parsed");
      Assertions.assertEquals("GET /branding/brd_123", methodAndPath(server),
          "get should target the branding");

      PdfGateBrandingResponse updated = pdfGateClient.updateBrandingAsync(
          UpdateBrandingParams.builder().id("brd_123").name("Renamed").build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("Renamed", updated.getName(), "updated branding should be parsed");
      Assertions.assertEquals("PATCH /branding/brd_123", methodAndPath(server),
          "update should patch the branding");

      pdfGateClient.deleteBrandingAsync(DeleteBrandingParams.builder().id("brd_123").build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE /branding/brd_123", methodAndPath(server),
          "delete should target the branding");
    }
  }

  private String methodAndPath(MockWebServer server) throws InterruptedException {
    okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
    return request.getMethod() + " " + request.getPath();
  }

  @Test
  public void brandingCallsCanBeEnqueuedWithCallbacks() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, brandingJson()));
      server.enqueue(jsonResponse(200, "{\"brandings\":[" + brandingJson() + "]}"));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      CountDownLatch latch = new CountDownLatch(2);
      AtomicReference<PdfGateBrandingResponse> branding = new AtomicReference<>();
      AtomicReference<PdfGateBrandingListResponse> brandingList = new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      pdfGateClient.enqueue(
          pdfGateClient.getBrandingCall(GetBrandingParams.builder().id("brd_123").build()),
          new PdfGateCallback<PdfGateBrandingResponse>() {
            @Override
            public void onSuccess(okhttp3.Call call, PdfGateBrandingResponse value) {
              branding.set(value);
              latch.countDown();
            }

            @Override
            public void onFailure(okhttp3.Call call, Throwable t) {
              failure.set(t);
              latch.countDown();
            }
          });
      Assertions.assertEquals("GET /branding/brd_123", methodAndPath(server),
          "the first call should get the branding");
      pdfGateClient.enqueue(pdfGateClient.listBrandingsCall(),
          new PdfGateCallback<PdfGateBrandingListResponse>() {
            @Override
            public void onSuccess(okhttp3.Call call, PdfGateBrandingListResponse value) {
              brandingList.set(value);
              latch.countDown();
            }

            @Override
            public void onFailure(okhttp3.Call call, Throwable t) {
              failure.set(t);
              latch.countDown();
            }
          });

      Assertions.assertTrue(latch.await(2, TimeUnit.SECONDS), "both callbacks should be called");
      Assertions.assertNull(failure.get(), "no call should fail");
      Assertions.assertEquals("brd_123", branding.get().getId(), "branding should be parsed");
      Assertions.assertEquals(1, brandingList.get().getBrandings().size(),
          "branding list should be parsed");
    }
  }

  @Test
  public void brandingErrorsSurfaceAsPdfGateException() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "statusCode", 400,
        "error", "Bad Request",
        "message", "primaryColor is too light for white text"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(400, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateException error = Assertions.assertThrows(PdfGateException.class, () ->
          pdfGateClient.createBranding(CreateBrandingParams.builder()
              .name("Acme")
              .logo(logoFile())
              .primaryColor("#ffffff")
              .build()),
          "a refused branding should throw");
      Assertions.assertEquals(400, error.getStatusCode(), "status code should be exposed");
      Assertions.assertTrue(error.getResponseBody().contains("too light"),
          "the API message should be exposed");
    }
  }

  private String signingTemplateJson(Object... extra) {
    Map<String, Object> template = mapOf(
        "id", "tpl_123",
        "name", "Employment contract",
        "documents", java.util.Collections.singletonList(mapOf(
            "documentId", "tdoc_123",
            "name", "Contract",
            "roles", java.util.Arrays.asList(
                mapOf(
                    "name", "employee",
                    "fields", java.util.Arrays.asList(
                        mapOf("name", "employee_name", "type", "text", "required", true,
                            "page", 1, "disabled", false),
                        mapOf("name", "start_date", "type", "date", "required", true,
                            "page", 1, "format", "dd/mm/yyyy", "disabled", false)
                    )),
                mapOf(
                    "name", "manager",
                    "fields", java.util.Collections.singletonList(
                        mapOf("name", "manager_signature", "type", "signature",
                            "required", true, "page", 2)
                    ))
            )
        )),
        "createdAt", "2026-01-01T00:00:00.000Z"
    );
    template.putAll(mapOf(extra));
    return PdfGateJson.gson().toJson(template);
  }

  private String signingTemplateListJson(String... templates) {
    return "{\"signingTemplates\":[" + String.join(",", templates) + "],"
        + "\"pagination\":{\"page\":1,\"limit\":20,\"totalRecords\":" + templates.length
        + ",\"totalPages\":" + (templates.length == 0 ? 0 : 1) + "}}";
  }

  private String templateEnvelopeJson(Object... extra) {
    Map<String, Object> envelope = mapOf(
        "id", "env_123",
        "status", "created",
        "documents", java.util.Collections.singletonList(mapOf(
            "sourceDocumentId", "doc_copy_123",
            "recipients", java.util.Collections.singletonList(mapOf(
                "email", "anna@example.com",
                "status", "pending",
                "fields", java.util.Collections.emptyList()
            )),
            "status", "pending"
        )),
        "createdAt", "2024-02-13T15:56:12.607Z"
    );
    envelope.putAll(mapOf(extra));
    return PdfGateJson.gson().toJson(envelope);
  }

  @Test
  public void createSigningTemplateSendsBodyAndParsesResponse() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, signingTemplateJson(
          "version", 2,
          "metadata", mapOf("department", "hr"),
          "updatedAt", "2026-01-02T00:00:00.000Z")));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplate result = pdfGateClient.createSigningTemplate(
          CreateSigningTemplateParams.builder()
              .name("Employment contract")
              .documents(java.util.Collections.singletonList(SigningTemplateDocument.builder()
                  .sourceDocumentId("doc_123")
                  .name("Contract")
                  .build()))
              .metadata(mapOf("department", "hr"))
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/signing-template", request.getPath(),
          "path should be /signing-template");
      Assertions.assertEquals("Bearer test_mock_key", request.getHeader("Authorization"),
          "the API key should be sent");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("application/json"),
          "content type should be JSON");
      Assertions.assertEquals(
          "{\"name\":\"Employment contract\","
              + "\"documents\":[{\"sourceDocumentId\":\"doc_123\",\"name\":\"Contract\"}],"
              + "\"metadata\":{\"department\":\"hr\"}}",
          request.getBody().readUtf8(),
          "body should hold the name, the documents and the metadata");

      Assertions.assertEquals("tpl_123", result.getId(), "id should be parsed");
      Assertions.assertEquals("Employment contract", result.getName(), "name should be parsed");
      Assertions.assertEquals(Optional.of(2), result.getVersion(), "version should be parsed");
      Assertions.assertEquals("hr", result.getMetadata().get().get("department"),
          "metadata should be parsed");
      Assertions.assertEquals(Instant.parse("2026-01-01T00:00:00.000Z"), result.getCreatedAt(),
          "createdAt should be parsed");
      Assertions.assertEquals(Optional.of(Instant.parse("2026-01-02T00:00:00.000Z")),
          result.getUpdatedAt(), "updatedAt should be parsed");
      Assertions.assertEquals(1, result.getDocuments().size(), "the document should be parsed");
      SigningTemplateDocumentResponse document = result.getDocuments().get(0);
      Assertions.assertEquals("tdoc_123", document.getDocumentId(),
          "documentId should be parsed");
      Assertions.assertEquals("Contract", document.getName(), "document name should be parsed");
      Assertions.assertEquals(2, document.getRoles().size(), "both roles should be parsed");
      SigningTemplateRoleResponse employee = document.getRoles().get(0);
      Assertions.assertEquals("employee", employee.getName(), "role name should be parsed");
      Assertions.assertEquals(2, employee.getFields().size(), "the fields should be parsed");
      SigningTemplateFieldResponse nameField = employee.getFields().get(0);
      Assertions.assertEquals("employee_name", nameField.getName(),
          "field name should be parsed");
      Assertions.assertEquals(DocumentFieldType.TEXT, nameField.getType(),
          "field type should be parsed");
      Assertions.assertTrue(nameField.isRequired(), "required should be parsed");
      Assertions.assertEquals(Optional.of(1), nameField.getPage(), "page should be parsed");
      Assertions.assertEquals(Optional.of(false), nameField.getDisabled(),
          "disabled should be parsed");
      Assertions.assertFalse(nameField.getFormat().isPresent(),
          "format should be empty when absent");
      Assertions.assertEquals(Optional.of("dd/mm/yyyy"), employee.getFields().get(1).getFormat(),
          "format should be parsed");
      SigningTemplateRoleResponse manager = document.getRoles().get(1);
      Assertions.assertEquals("manager", manager.getName(), "role name should be parsed");
      SigningTemplateFieldResponse signatureField = manager.getFields().get(0);
      Assertions.assertEquals(DocumentFieldType.SIGNATURE, signatureField.getType(),
          "field type should be parsed");
      Assertions.assertEquals(Optional.of(2), signatureField.getPage(), "page should be parsed");
      Assertions.assertFalse(signatureField.getDisabled().isPresent(),
          "disabled should be empty when absent");
    }
  }

  @Test
  public void createSigningTemplateOmitsUnsetMetadata() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, signingTemplateJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.createSigningTemplate(CreateSigningTemplateParams.builder()
          .name("Employment contract")
          .documents(java.util.Arrays.asList(
              SigningTemplateDocument.builder()
                  .sourceDocumentId("doc_123")
                  .name("Contract")
                  .build(),
              SigningTemplateDocument.builder()
                  .sourceDocumentId("doc_456")
                  .name("Annex")
                  .build()))
          .build());

      JsonObject requestJson = PdfGateJson.gson().fromJson(
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(), JsonObject.class);
      Assertions.assertEquals(2, requestJson.size(),
          "body should only hold the name and the documents");
      Assertions.assertFalse(requestJson.has("metadata"), "unset metadata should be omitted");
      Assertions.assertEquals(2, requestJson.getAsJsonArray("documents").size(),
          "both documents should be forwarded");
      Assertions.assertEquals("doc_456",
          requestJson.getAsJsonArray("documents").get(1).getAsJsonObject()
              .get("sourceDocumentId").getAsString(),
          "the order of the documents should be kept");
    }
  }

  @Test
  public void createSigningTemplateRequiresNameAndDocuments() {
    PdfGate pdfGateClient = buildClient("http://localhost");
    java.util.List<SigningTemplateDocument> documents =
        java.util.Collections.singletonList(SigningTemplateDocument.builder()
            .sourceDocumentId("doc_123")
            .name("Contract")
            .build());

    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateCall(null), "missing params should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateCall(CreateSigningTemplateParams.builder()
            .documents(documents)
            .build()),
        "a missing name should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateCall(CreateSigningTemplateParams.builder()
            .name("Employment contract")
            .build()),
        "missing documents should be rejected");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateCall(CreateSigningTemplateParams.builder()
            .name("Employment contract")
            .documents(java.util.Collections.<SigningTemplateDocument>emptyList())
            .build()),
        "an empty list of documents should be rejected");
  }

  @Test
  public void signingTemplateParsesAbsentValuesAndEveryFieldValue() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "id", "tpl_123",
        "name", "Order form",
        "documents", java.util.Collections.singletonList(mapOf(
            "documentId", "tdoc_123",
            "name", "Form",
            "roles", java.util.Collections.singletonList(mapOf(
                "name", "Recipient 1",
                "fields", java.util.Arrays.asList(
                    mapOf("name", "plan", "type", "select", "required", false,
                        "description", "Plan of the customer", "value", "pro",
                        "options", java.util.Arrays.asList(
                            mapOf("label", "Starter", "value", "starter"),
                            mapOf("label", "Pro"))),
                    mapOf("name", "seats", "type", "number", "required", true,
                        "maxLength", 3, "value", 5),
                    mapOf("name", "terms", "type", "checkbox", "required", true,
                        "checked", true, "value", true),
                    mapOf("name", "signed_at", "type", "datetime", "required", true,
                        "autoFill", true, "disabled", true),
                    mapOf("name", "payment", "type", "radio", "required", false,
                        "options", java.util.Collections.singletonList(
                            mapOf("label", "Card", "value", "card", "page", 2,
                                "buttonValue", "card_button"))),
                    mapOf("name", "extra", "type", "text", "required", false,
                        "value", mapOf("nested", "object"))
                )
            ))
        )),
        "createdAt", "2026-01-01T00:00:00.000Z"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplate result = pdfGateClient.getSigningTemplate(
          GetSigningTemplateParams.builder().id("tpl_123").build());

      Assertions.assertFalse(result.getVersion().isPresent(),
          "version should be empty until the first envelope");
      Assertions.assertFalse(result.getUpdatedAt().isPresent(),
          "updatedAt should be empty when absent");
      Assertions.assertFalse(result.getMetadata().isPresent(),
          "metadata should be empty when absent");

      SigningTemplateRoleResponse role = result.getDocuments().get(0).getRoles().get(0);
      Assertions.assertEquals("Recipient 1", role.getName(), "role name should be parsed");
      java.util.List<SigningTemplateFieldResponse> fields = role.getFields();

      SigningTemplateFieldResponse plan = fields.get(0);
      Assertions.assertEquals(DocumentFieldType.SELECT, plan.getType(), "type should be parsed");
      Assertions.assertFalse(plan.isRequired(), "required should be parsed");
      Assertions.assertEquals(Optional.of("Plan of the customer"), plan.getDescription(),
          "description should be parsed");
      Assertions.assertEquals(Optional.of("pro"), plan.getValue(),
          "a text value should be parsed");
      Assertions.assertFalse(plan.getPage().isPresent(), "page should be empty when absent");
      Assertions.assertEquals(2, plan.getOptions().get().size(), "options should be parsed");
      SigningTemplateFieldOptionResponse starter = plan.getOptions().get().get(0);
      Assertions.assertEquals("Starter", starter.getLabel(), "option label should be parsed");
      Assertions.assertEquals(Optional.of("starter"), starter.getValue(),
          "option value should be parsed");
      Assertions.assertFalse(starter.getPage().isPresent(),
          "option page should be empty when absent");
      Assertions.assertFalse(starter.getButtonValue().isPresent(),
          "option buttonValue should be empty when absent");
      Assertions.assertFalse(plan.getOptions().get().get(1).getValue().isPresent(),
          "option value should be empty when absent");

      SigningTemplateFieldResponse seats = fields.get(1);
      Assertions.assertEquals(Optional.of(3), seats.getMaxLength(),
          "maxLength should be parsed");
      Assertions.assertEquals(Optional.of(5.0), seats.getValue(),
          "a number value should be parsed");
      Assertions.assertFalse(seats.getOptions().isPresent(),
          "options should be empty when absent");
      Assertions.assertFalse(seats.getDescription().isPresent(),
          "description should be empty when absent");

      SigningTemplateFieldResponse terms = fields.get(2);
      Assertions.assertEquals(Optional.of(true), terms.getChecked(), "checked should be parsed");
      Assertions.assertEquals(Optional.of(true), terms.getValue(),
          "a boolean value should be parsed");
      Assertions.assertFalse(terms.getMaxLength().isPresent(),
          "maxLength should be empty when absent");

      SigningTemplateFieldResponse signedAt = fields.get(3);
      Assertions.assertEquals(DocumentFieldType.DATETIME, signedAt.getType(),
          "type should be parsed");
      Assertions.assertEquals(Optional.of(true), signedAt.getAutoFill(),
          "autoFill should be parsed");
      Assertions.assertEquals(Optional.of(true), signedAt.getDisabled(),
          "disabled should be parsed");
      Assertions.assertFalse(signedAt.getValue().isPresent(),
          "value should be empty when absent");
      Assertions.assertFalse(signedAt.getChecked().isPresent(),
          "checked should be empty when absent");

      SigningTemplateFieldOptionResponse card = fields.get(4).getOptions().get().get(0);
      Assertions.assertEquals(Optional.of(2), card.getPage(), "option page should be parsed");
      Assertions.assertEquals(Optional.of("card_button"), card.getButtonValue(),
          "option buttonValue should be parsed");
      Assertions.assertFalse(fields.get(4).getAutoFill().isPresent(),
          "autoFill should be empty when absent");

      Assertions.assertEquals("object",
          ((Map<?, ?>) fields.get(5).getValue().get()).get("nested"),
          "an object value should be parsed");
    }
  }

  @Test
  public void listSigningTemplatesSendsNoQueryStringWithoutParameters() throws Exception {
    String body = signingTemplateListJson(
        signingTemplateJson("id", "tpl_new", "version", 3),
        signingTemplateJson("id", "tpl_old"));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplateListResponse result = pdfGateClient.listSigningTemplates();

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/signing-templates", request.getPath(),
          "path should be /signing-templates with no query string");
      Assertions.assertEquals("Bearer test_mock_key", request.getHeader("Authorization"),
          "the API key should be sent");
      Assertions.assertEquals(0, request.getBodySize(), "list should send no body");

      Assertions.assertEquals(2, result.getSigningTemplates().size(),
          "both signing templates should be parsed");
      Assertions.assertEquals("tpl_new", result.getSigningTemplates().get(0).getId(),
          "the order of the response should be kept");
      Assertions.assertEquals(Optional.of(3), result.getSigningTemplates().get(0).getVersion(),
          "version should be parsed");
      Assertions.assertEquals("tpl_old", result.getSigningTemplates().get(1).getId(),
          "the order of the response should be kept");
      Assertions.assertFalse(result.getSigningTemplates().get(1).getVersion().isPresent(),
          "version should be empty when absent");
      Assertions.assertEquals(Instant.parse("2026-01-01T00:00:00.000Z"),
          result.getSigningTemplates().get(0).getCreatedAt(), "createdAt should be parsed");
      SigningTemplatePagination pagination = result.getPagination();
      Assertions.assertEquals(1, pagination.getPage(), "page should be parsed");
      Assertions.assertEquals(20, pagination.getLimit(), "limit should be parsed");
      Assertions.assertEquals(2, pagination.getTotalRecords(), "totalRecords should be parsed");
      Assertions.assertEquals(1, pagination.getTotalPages(), "totalPages should be parsed");
    }
  }

  @Test
  public void listSigningTemplatesSendsPageAndLimitAsQueryParameters() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      for (int i = 0; i < 5; i++) {
        server.enqueue(jsonResponse(200, signingTemplateListJson()));
      }
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplateListResponse result = pdfGateClient.listSigningTemplates(
          ListSigningTemplatesParams.builder().page(2).limit(50).build());
      Assertions.assertEquals("GET /signing-templates?page=2&limit=50", methodAndPath(server),
          "page and limit should both be sent");
      Assertions.assertTrue(result.getSigningTemplates().isEmpty(),
          "an empty list should be parsed");
      Assertions.assertEquals(0, result.getPagination().getTotalRecords(),
          "totalRecords should be parsed");

      pdfGateClient.listSigningTemplates(ListSigningTemplatesParams.builder().limit(5).build());
      Assertions.assertEquals("GET /signing-templates?limit=5", methodAndPath(server),
          "only the limit should be sent");

      pdfGateClient.listSigningTemplates(ListSigningTemplatesParams.builder().page(3).build());
      Assertions.assertEquals("GET /signing-templates?page=3", methodAndPath(server),
          "only the page should be sent");

      pdfGateClient.listSigningTemplates(ListSigningTemplatesParams.builder().build());
      Assertions.assertEquals("GET /signing-templates", methodAndPath(server),
          "empty parameters should send no query string");

      pdfGateClient.listSigningTemplates(null);
      Assertions.assertEquals("GET /signing-templates", methodAndPath(server),
          "missing parameters should send no query string");
    }
  }

  @Test
  public void getSigningTemplateSendsGetRequestAndParsesResponse() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, signingTemplateJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplate result = pdfGateClient.getSigningTemplate(
          GetSigningTemplateParams.builder().id("tpl_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("GET", request.getMethod(), "method should be GET");
      Assertions.assertEquals("/signing-template/tpl_123", request.getPath(),
          "path should target the signing template");
      Assertions.assertEquals(0, request.getBodySize(), "get should send no body");
      Assertions.assertEquals("Employment contract", result.getName(), "name should be parsed");
      Assertions.assertFalse(result.getVersion().isPresent(),
          "version should be empty when absent");
      Assertions.assertFalse(result.getUpdatedAt().isPresent(),
          "updatedAt should be empty when absent");
      Assertions.assertEquals(DocumentFieldType.SIGNATURE,
          result.getDocuments().get(0).getRoles().get(1).getFields().get(0).getType(),
          "field type should be parsed");
    }
  }

  @Test
  public void updateSigningTemplateSendsOnlyTheSetValues() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      for (int i = 0; i < 4; i++) {
        server.enqueue(jsonResponse(200, signingTemplateJson(
            "name", "Employment contract 2026",
            "updatedAt", "2026-01-02T00:00:00.000Z")));
      }
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplate result = pdfGateClient.updateSigningTemplate(
          UpdateSigningTemplateParams.builder()
              .id("tpl_123")
              .name("Employment contract 2026")
              .build());
      pdfGateClient.updateSigningTemplate(UpdateSigningTemplateParams.builder()
          .id("tpl_123")
          .metadata(mapOf("department", "hr", "year", "2026"))
          .build());
      pdfGateClient.updateSigningTemplate(UpdateSigningTemplateParams.builder()
          .id("tpl_123")
          .documents(java.util.Collections.singletonList(SigningTemplateDocument.builder()
              .sourceDocumentId("doc_456")
              .name("Contract")
              .build()))
          .build());
      pdfGateClient.updateSigningTemplate(UpdateSigningTemplateParams.builder()
          .id("tpl_123")
          .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("PATCH", request.getMethod(), "method should be PATCH");
      Assertions.assertEquals("/signing-template/tpl_123", request.getPath(),
          "path should target the signing template");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("application/json"),
          "content type should be JSON");
      Assertions.assertEquals("{\"name\":\"Employment contract 2026\"}",
          request.getBody().readUtf8(),
          "body should only contain the name, without the template id");
      Assertions.assertEquals("Employment contract 2026", result.getName(),
          "name should be parsed");
      Assertions.assertEquals(Optional.of(Instant.parse("2026-01-02T00:00:00.000Z")),
          result.getUpdatedAt(), "updatedAt should be parsed");

      Assertions.assertEquals("{\"metadata\":{\"department\":\"hr\",\"year\":\"2026\"}}",
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(),
          "body should only contain the metadata");
      Assertions.assertEquals(
          "{\"documents\":[{\"sourceDocumentId\":\"doc_456\",\"name\":\"Contract\"}]}",
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(),
          "body should only contain the documents");
      Assertions.assertEquals("{}",
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(),
          "body should be empty when no value is set, so the API answers");
    }
  }

  @Test
  public void deleteSigningTemplateSendsDeleteRequestWithoutBody() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.deleteSigningTemplate(
          DeleteSigningTemplateParams.builder().id("tpl_123").build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE", request.getMethod(), "method should be DELETE");
      Assertions.assertEquals("/signing-template/tpl_123", request.getPath(),
          "path should target the signing template");
      Assertions.assertEquals(0, request.getBodySize(), "delete should send no body");
    }
  }

  @Test
  public void signingTemplateMethodsRequireAnId() {
    PdfGate pdfGateClient = buildClient("http://localhost");

    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.getSigningTemplateCall(GetSigningTemplateParams.builder().build()),
        "a missing id should be rejected on get");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.getSigningTemplateCall(null),
        "missing params should be rejected on get");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.updateSigningTemplateCall(
            UpdateSigningTemplateParams.builder().name("Employment contract").build()),
        "a missing id should be rejected on update");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.deleteSigningTemplateCall(DeleteSigningTemplateParams.builder().build()),
        "a missing id should be rejected on delete");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateEnvelopeCall(
            CreateSigningTemplateEnvelopeParams.builder().requesterName("John Doe").build()),
        "a missing id should be rejected on create envelope");
    Assertions.assertThrows(IllegalArgumentException.class, () ->
        pdfGateClient.createSigningTemplateEnvelopeCall(null),
        "missing params should be rejected on create envelope");
  }

  @Test
  public void createSigningTemplateEnvelopeSendsBodyWithoutTheTemplateIdAndParsesTheTemplate()
      throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, templateEnvelopeJson(
          "template", mapOf("id", "tpl_123", "version", 2))));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope result = pdfGateClient.createSigningTemplateEnvelope(
          CreateSigningTemplateEnvelopeParams.builder()
              .id("tpl_123")
              .requesterName("John Doe")
              .requestSubject("Please sign {{documentName}}")
              .requestNote("Hi {{recipientName}},\nplease sign.")
              .expiresInDays(30)
              .brandingId("brd_123")
              .viewers(java.util.Collections.singletonList(EnvelopeViewer.builder()
                  .email("vera@example.com")
                  .name("Vera Viewer")
                  .build()))
              .metadata(mapOf("customerId", "cus_123"))
              .documents(java.util.Collections.singletonList(
                  SigningTemplateEnvelopeDocument.builder()
                      .documentId("tdoc_123")
                      .name("Contract for Anna")
                      .recipients(java.util.Arrays.asList(
                          EnvelopeRecipient.builder()
                              .role("employee")
                              .email("anna@example.com")
                              .name("Anna Smith")
                              .signingOrder(1)
                              .embedded(true)
                              .requestSubject("For you only")
                              .build(),
                          EnvelopeRecipient.builder()
                              .role("manager")
                              .recipientId("rec_123")
                              .signingOrder(2)
                              .autoSign(true)
                              .build()))
                      .build()))
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("POST", request.getMethod(), "method should be POST");
      Assertions.assertEquals("/signing-template/tpl_123/envelope", request.getPath(),
          "path should target the envelope endpoint of the signing template");
      Assertions.assertEquals("Bearer test_mock_key", request.getHeader("Authorization"),
          "the API key should be sent");
      Assertions.assertTrue(request.getHeader("Content-Type").startsWith("application/json"),
          "content type should be JSON");
      String requestBody = request.getBody().readUtf8();
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertFalse(requestJson.has("id"),
          "the template id should not be part of the body");
      Assertions.assertFalse(requestJson.has("noBranding"),
          "noBranding should never be part of the request");
      Assertions.assertEquals(8, requestJson.size(),
          "body should hold the eight values that were set");
      Assertions.assertEquals("John Doe", requestJson.get("requesterName").getAsString(),
          "requesterName should be forwarded");
      Assertions.assertEquals("Please sign {{documentName}}",
          requestJson.get("requestSubject").getAsString(), "requestSubject should be forwarded");
      Assertions.assertEquals("Hi {{recipientName}},\nplease sign.",
          requestJson.get("requestNote").getAsString(),
          "requestNote should be forwarded with its line break");
      Assertions.assertEquals(30, requestJson.get("expiresInDays").getAsInt(),
          "expiresInDays should be forwarded");
      Assertions.assertEquals("brd_123", requestJson.get("brandingId").getAsString(),
          "brandingId should be forwarded");
      Assertions.assertEquals("cus_123",
          requestJson.getAsJsonObject("metadata").get("customerId").getAsString(),
          "metadata should be forwarded");
      Assertions.assertEquals(
          "[{\"email\":\"vera@example.com\",\"name\":\"Vera Viewer\"}]",
          requestJson.getAsJsonArray("viewers").toString(), "viewers should be forwarded");
      Assertions.assertEquals(1, requestJson.getAsJsonArray("documents").size(),
          "the document should be forwarded");
      JsonObject requestDocument =
          requestJson.getAsJsonArray("documents").get(0).getAsJsonObject();
      Assertions.assertEquals(3, requestDocument.size(),
          "a document should hold its documentId, name and recipients");
      Assertions.assertFalse(requestDocument.has("sourceDocumentId"),
          "a template envelope document is not named by a sourceDocumentId");
      Assertions.assertEquals("tdoc_123", requestDocument.get("documentId").getAsString(),
          "documentId should be forwarded");
      Assertions.assertEquals("Contract for Anna", requestDocument.get("name").getAsString(),
          "document name should be forwarded");
      Assertions.assertEquals(
          "{\"email\":\"anna@example.com\",\"name\":\"Anna Smith\",\"embedded\":true,"
              + "\"role\":\"employee\",\"signingOrder\":1,\"requestSubject\":\"For you only\"}",
          requestDocument.getAsJsonArray("recipients").get(0).toString(),
          "the first recipient should be forwarded with its role");
      Assertions.assertEquals(
          "{\"recipientId\":\"rec_123\",\"role\":\"manager\",\"signingOrder\":2,"
              + "\"autoSign\":true}",
          requestDocument.getAsJsonArray("recipients").get(1).toString(),
          "the second recipient should be forwarded with its role");
      Assertions.assertFalse(requestBody.contains("null"),
          "the request should carry no null values");

      Assertions.assertEquals("env_123", result.getId(), "id should be parsed");
      Assertions.assertEquals(EnvelopeStatus.CREATED, result.getStatus(),
          "status should be parsed");
      Assertions.assertTrue(result.getTemplate().isPresent(), "template should be parsed");
      Assertions.assertEquals("tpl_123", result.getTemplate().get().getId(),
          "template id should be parsed");
      Assertions.assertEquals(2, result.getTemplate().get().getVersion(),
          "template version should be parsed");
    }
  }

  @Test
  public void createSigningTemplateEnvelopeOmitsUnsetValues() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, templateEnvelopeJson(
          "template", mapOf("id", "tpl_123", "version", 1))));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      pdfGateClient.createSigningTemplateEnvelope(
          CreateSigningTemplateEnvelopeParams.builder()
              .id("tpl_123")
              .requesterName("John Doe")
              .documents(java.util.Collections.singletonList(
                  SigningTemplateEnvelopeDocument.builder()
                      .documentId("tdoc_123")
                      .recipients(java.util.Collections.singletonList(
                          EnvelopeRecipient.builder()
                              .role("employee")
                              .recipientId("rec_123")
                              .build()))
                      .build()))
              .build());

      Assertions.assertEquals(
          "{\"documents\":[{\"documentId\":\"tdoc_123\","
              + "\"recipients\":[{\"recipientId\":\"rec_123\",\"role\":\"employee\"}]}],"
              + "\"requesterName\":\"John Doe\"}",
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(),
          "unset values should be omitted, so the account default branding applies and "
              + "the document keeps its name in the template");
    }
  }

  @Test
  public void createSigningTemplateEnvelopeSendsNullBrandingIdForNoBranding() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, templateEnvelopeJson()));
      server.enqueue(jsonResponse(201, templateEnvelopeJson()));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      java.util.List<SigningTemplateEnvelopeDocument> documents =
          java.util.Collections.singletonList(SigningTemplateEnvelopeDocument.builder()
              .documentId("tdoc_123")
              .recipients(java.util.Collections.singletonList(EnvelopeRecipient.builder()
                  .role("employee")
                  .recipientId("rec_123")
                  .build()))
              .build());
      pdfGateClient.createSigningTemplateEnvelope(
          CreateSigningTemplateEnvelopeParams.builder()
              .id("tpl_123")
              .requesterName("John Doe")
              .documents(documents)
              .noBranding(true)
              .build());
      pdfGateClient.createSigningTemplateEnvelope(
          CreateSigningTemplateEnvelopeParams.builder()
              .id("tpl_123")
              .requesterName("John Doe")
              .documents(documents)
              .brandingId("brd_123")
              .noBranding(true)
              .build());

      okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(2, TimeUnit.SECONDS);
      Assertions.assertEquals("/signing-template/tpl_123/envelope", request.getPath(),
          "path should target the envelope endpoint of the signing template");
      String requestBody = request.getBody().readUtf8();
      Assertions.assertTrue(requestBody.contains("\"brandingId\":null"),
          "the request should carry an explicit null brandingId");
      JsonObject requestJson = PdfGateJson.gson().fromJson(requestBody, JsonObject.class);
      Assertions.assertTrue(requestJson.get("brandingId").isJsonNull(),
          "brandingId should be a JSON null");
      Assertions.assertFalse(requestJson.has("id"),
          "the template id should not be part of the body");
      Assertions.assertFalse(requestJson.has("noBranding"),
          "noBranding should never be part of the request");
      Assertions.assertEquals(3, requestJson.size(),
          "body should hold documents, requesterName and the null brandingId");
      JsonObject requestDocument =
          requestJson.getAsJsonArray("documents").get(0).getAsJsonObject();
      Assertions.assertEquals(2, requestDocument.size(),
          "an unset document name should still be omitted, not sent as null");
      Assertions.assertEquals(2,
          requestDocument.getAsJsonArray("recipients").get(0).getAsJsonObject().size(),
          "unset recipient values should still be omitted, not sent as null");

      JsonObject secondJson = PdfGateJson.gson().fromJson(
          server.takeRequest(2, TimeUnit.SECONDS).getBody().readUtf8(), JsonObject.class);
      Assertions.assertTrue(secondJson.get("brandingId").isJsonNull(),
          "noBranding should win over a brandingId");
    }
  }

  @Test
  public void envelopeNotCreatedFromASigningTemplateHasNoTemplate() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, templateEnvelopeJson()));
      server.enqueue(jsonResponse(200, templateEnvelopeJson(
          "template", mapOf("id", "tpl_123", "version", 4))));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PDFGateEnvelope plain = pdfGateClient.getEnvelope(
          GetEnvelopeParams.builder().id("env_123").build());
      PDFGateEnvelope fromTemplate = pdfGateClient.getEnvelope(
          GetEnvelopeParams.builder().id("env_123").build());

      Assertions.assertFalse(plain.getTemplate().isPresent(),
          "template should be empty when absent");
      Assertions.assertEquals("tpl_123", fromTemplate.getTemplate().get().getId(),
          "getEnvelope should return the template id");
      Assertions.assertEquals(4, fromTemplate.getTemplate().get().getVersion(),
          "getEnvelope should return the template version");
      Assertions.assertNotEquals(plain, fromTemplate,
          "the template should be part of the equality of an envelope");
    }
  }

  @Test
  public void signingTemplateAsyncMethodsReturnParsedResponses() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(201, signingTemplateJson()));
      server.enqueue(jsonResponse(200, signingTemplateListJson(signingTemplateJson())));
      server.enqueue(jsonResponse(200, signingTemplateListJson(signingTemplateJson())));
      server.enqueue(jsonResponse(200, signingTemplateJson()));
      server.enqueue(jsonResponse(200, signingTemplateJson("name", "Renamed")));
      server.enqueue(jsonResponse(201, templateEnvelopeJson(
          "template", mapOf("id", "tpl_123", "version", 1))));
      server.enqueue(new MockResponse().setResponseCode(204));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateSigningTemplate created = pdfGateClient.createSigningTemplateAsync(
          CreateSigningTemplateParams.builder()
              .name("Employment contract")
              .documents(java.util.Collections.singletonList(SigningTemplateDocument.builder()
                  .sourceDocumentId("doc_123")
                  .name("Contract")
                  .build()))
              .build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("tpl_123", created.getId(),
          "created signing template should be parsed");
      Assertions.assertEquals("POST /signing-template", methodAndPath(server),
          "create should post to /signing-template");

      PdfGateSigningTemplateListResponse listed =
          pdfGateClient.listSigningTemplatesAsync().get(2, TimeUnit.SECONDS);
      Assertions.assertEquals(1, listed.getSigningTemplates().size(),
          "the list should be parsed");
      Assertions.assertEquals("GET /signing-templates", methodAndPath(server),
          "list should get /signing-templates");

      PdfGateSigningTemplateListResponse listedPage = pdfGateClient.listSigningTemplatesAsync(
          ListSigningTemplatesParams.builder().page(2).limit(1).build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals(1, listedPage.getPagination().getTotalRecords(),
          "the pagination should be parsed");
      Assertions.assertEquals("GET /signing-templates?page=2&limit=1", methodAndPath(server),
          "list should send the page and the limit");

      PdfGateSigningTemplate fetched = pdfGateClient.getSigningTemplateAsync(
          GetSigningTemplateParams.builder().id("tpl_123").build()).get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("tpl_123", fetched.getId(),
          "fetched signing template should be parsed");
      Assertions.assertEquals("GET /signing-template/tpl_123", methodAndPath(server),
          "get should target the signing template");

      PdfGateSigningTemplate updated = pdfGateClient.updateSigningTemplateAsync(
          UpdateSigningTemplateParams.builder().id("tpl_123").name("Renamed").build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("Renamed", updated.getName(),
          "updated signing template should be parsed");
      Assertions.assertEquals("PATCH /signing-template/tpl_123", methodAndPath(server),
          "update should patch the signing template");

      PDFGateEnvelope envelope = pdfGateClient.createSigningTemplateEnvelopeAsync(
          CreateSigningTemplateEnvelopeParams.builder()
              .id("tpl_123")
              .requesterName("John Doe")
              .documents(java.util.Collections.singletonList(
                  SigningTemplateEnvelopeDocument.builder()
                      .documentId("tdoc_123")
                      .recipients(java.util.Collections.singletonList(
                          EnvelopeRecipient.builder()
                              .role("employee")
                              .recipientId("rec_123")
                              .build()))
                      .build()))
              .build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals(1, envelope.getTemplate().get().getVersion(),
          "the template of the envelope should be parsed");
      Assertions.assertEquals("POST /signing-template/tpl_123/envelope", methodAndPath(server),
          "create envelope should post to the envelope endpoint of the signing template");

      pdfGateClient.deleteSigningTemplateAsync(
          DeleteSigningTemplateParams.builder().id("tpl_123").build())
          .get(2, TimeUnit.SECONDS);
      Assertions.assertEquals("DELETE /signing-template/tpl_123", methodAndPath(server),
          "delete should target the signing template");
    }
  }

  @Test
  public void signingTemplateCallsCanBeEnqueuedWithCallbacks() throws Exception {
    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(200, signingTemplateJson()));
      server.enqueue(jsonResponse(200, signingTemplateListJson(signingTemplateJson())));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      CountDownLatch latch = new CountDownLatch(2);
      AtomicReference<PdfGateSigningTemplate> template = new AtomicReference<>();
      AtomicReference<PdfGateSigningTemplateListResponse> templateList =
          new AtomicReference<>();
      AtomicReference<Throwable> failure = new AtomicReference<>();

      pdfGateClient.enqueue(
          pdfGateClient.getSigningTemplateCall(
              GetSigningTemplateParams.builder().id("tpl_123").build()),
          new PdfGateCallback<PdfGateSigningTemplate>() {
            @Override
            public void onSuccess(okhttp3.Call call, PdfGateSigningTemplate value) {
              template.set(value);
              latch.countDown();
            }

            @Override
            public void onFailure(okhttp3.Call call, Throwable t) {
              failure.set(t);
              latch.countDown();
            }
          });
      Assertions.assertEquals("GET /signing-template/tpl_123", methodAndPath(server),
          "the first call should get the signing template");
      pdfGateClient.enqueue(
          pdfGateClient.listSigningTemplatesCall(
              ListSigningTemplatesParams.builder().limit(10).build()),
          new PdfGateCallback<PdfGateSigningTemplateListResponse>() {
            @Override
            public void onSuccess(okhttp3.Call call, PdfGateSigningTemplateListResponse value) {
              templateList.set(value);
              latch.countDown();
            }

            @Override
            public void onFailure(okhttp3.Call call, Throwable t) {
              failure.set(t);
              latch.countDown();
            }
          });
      Assertions.assertEquals("GET /signing-templates?limit=10", methodAndPath(server),
          "the second call should list the signing templates");

      Assertions.assertTrue(latch.await(2, TimeUnit.SECONDS), "both callbacks should be called");
      Assertions.assertNull(failure.get(), "no call should fail");
      Assertions.assertEquals("tpl_123", template.get().getId(),
          "signing template should be parsed");
      Assertions.assertEquals(1, templateList.get().getSigningTemplates().size(),
          "signing template list should be parsed");
    }
  }

  @Test
  public void signingTemplateErrorsSurfaceAsPdfGateException() throws Exception {
    String body = PdfGateJson.gson().toJson(mapOf(
        "statusCode", 404,
        "error", "Not Found",
        "message", "Signing template not found"
    ));

    try (MockWebServer server = new MockWebServer()) {
      server.enqueue(jsonResponse(404, body));
      server.start();

      PdfGate pdfGateClient = buildClient(server.url("/").toString());
      PdfGateException error = Assertions.assertThrows(PdfGateException.class, () ->
          pdfGateClient.getSigningTemplate(
              GetSigningTemplateParams.builder().id("tpl_missing").build()),
          "an unknown signing template should throw");
      Assertions.assertEquals(404, error.getStatusCode(), "status code should be exposed");
      Assertions.assertTrue(error.getResponseBody().contains("Signing template not found"),
          "the API message should be exposed");
    }
  }
}
