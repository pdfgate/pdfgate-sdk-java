package com.pdfgate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Sandbox checks for signing templates and for the envelope created from one. The
 * tests run in order and share one signing template.
 *
 * <p>The envelope is never sent and its recipients are embedded, so no email goes
 * out. The envelope, its recipients, the signing template and the source documents
 * are removed at the end.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PdfGateSigningTemplateAcceptanceTest {
  private static final String RUN_ID = String.valueOf(System.currentTimeMillis());
  private static final String TEMPLATE_NAME = "Java SDK Acceptance " + RUN_ID;
  private static final String EMPLOYEE_EMAIL = "java-template-employee-" + RUN_ID
      + "@example.com";
  private static final String MANAGER_EMAIL = "java-template-manager-" + RUN_ID
      + "@example.com";

  private static PdfGate client;
  private static String sourceDocumentId;
  private static String secondSourceDocumentId;
  private static PdfGateSigningTemplate template;
  private static boolean templateDeleted;
  private static PDFGateEnvelope envelope;
  private static final List<String> envelopeIds = new ArrayList<String>();
  private static final List<String> recipientIds = new ArrayList<String>();

  private static String sourceHtml(String title) {
    return "<html>"
        + "<body style=\"font-family:Arial;padding:40px\">"
        + "<h2>" + title + "</h2>"
        + "<div>"
        + "<input type=\"text\" name=\"employee_name\" pdfgate-role=\"employee\" "
        + "style=\"width:300px;height:30px\">"
        + "</div>"
        + "<div style=\"margin-top:30px\">"
        + "<pdfgate-signature-field name=\"employee_signature\" pdfgate-role=\"employee\" "
        + "style=\"width:200px;height:60px\"></pdfgate-signature-field>"
        + "</div>"
        + "<div style=\"margin-top:30px\">"
        + "<pdfgate-signature-field name=\"manager_signature\" pdfgate-role=\"manager\" "
        + "style=\"width:200px;height:60px\"></pdfgate-signature-field>"
        + "</div>"
        + "</body>"
        + "</html>";
  }

  @BeforeAll
  static void beforeAll() {
    String apiKey = System.getenv("PDFGATE_API_KEY");

    Assumptions.assumeTrue(!Strings.isBlank(apiKey), "PDFGATE_API_KEY not set");
    Assumptions.assumeTrue(apiKey.startsWith("test_"), "PDFGATE_API_KEY must be a sandbox key");

    client = new PdfGate(apiKey);
  }

  @AfterAll
  static void afterAll() {
    if (client == null) {
      return;
    }
    // Every step is tried, so one failed call leaves nothing else behind.
    for (String envelopeId : envelopeIds) {
      try {
        // A "created" (never sent) envelope has sent no email, so the void sends none.
        client.voidEnvelope(VoidEnvelopeParams.builder()
            .id(envelopeId)
            .reason("Acceptance test cleanup")
            .build());
      } catch (IOException e) {
        // Keep cleaning up: the delete below still removes the envelope.
      }
      try {
        client.deleteEnvelope(DeleteEnvelopeParams.builder().id(envelopeId).build());
      } catch (IOException e) {
        System.err.println("Could not delete envelope " + envelopeId + ": " + e.getMessage());
      }
    }
    for (String recipientId : recipientIds) {
      try {
        client.deleteRecipient(DeleteRecipientParams.builder().id(recipientId).build());
      } catch (IOException e) {
        System.err.println("Could not delete recipient " + recipientId + ": "
            + e.getMessage());
      }
    }
    if (template != null && !templateDeleted) {
      try {
        client.deleteSigningTemplate(
            DeleteSigningTemplateParams.builder().id(template.getId()).build());
      } catch (IOException e) {
        System.err.println("Could not delete signing template " + template.getId() + ": "
            + e.getMessage());
      }
    }
    for (String documentId : Arrays.asList(sourceDocumentId, secondSourceDocumentId)) {
      if (documentId == null) {
        continue;
      }
      try {
        client.deleteDocument(DeleteDocumentParams.builder().documentId(documentId).build());
      } catch (IOException e) {
        System.err.println("Could not delete document " + documentId + ": " + e.getMessage());
      }
    }
  }

  private static String generateSourceDocument(String title) throws IOException {
    return client.generatePdf(GeneratePdfParams.builder()
        .html(sourceHtml(title))
        .enableFormFields(true)
        .build()).getId();
  }

  private static EnvelopeRecipient embeddedRecipient(String role, String email, String name) {
    return EnvelopeRecipient.builder()
        .role(role)
        .email(email)
        .name(name)
        .embedded(true)
        .build();
  }

  /**
   * Creates an envelope from the template and records it, with its recipients, for
   * the cleanup.
   */
  private static PDFGateEnvelope createTemplateEnvelope(List<EnvelopeRecipient> recipients)
      throws IOException {
    PDFGateEnvelope created = client.createSigningTemplateEnvelope(
        CreateSigningTemplateEnvelopeParams.builder()
            .id(template.getId())
            .requesterName("PDFGate Java SDK Acceptance Tests")
            .metadata(Collections.singletonMap("source", "java-sdk-acceptance"))
            .documents(Collections.singletonList(SigningTemplateEnvelopeDocument.builder()
                .documentId(template.getDocuments().get(0).getDocumentId())
                .recipients(recipients)
                .build()))
            .build());
    envelopeIds.add(created.getId());
    for (EnvelopeDocumentResponse document : created.getDocuments()) {
      for (EnvelopeRecipientResponse recipient : document.getRecipients()) {
        if (recipient.getRecipientId().isPresent()) {
          recipientIds.add(recipient.getRecipientId().get());
        }
      }
    }
    return created;
  }

  private static void assertTemplateOfEnvelope(PDFGateEnvelope checked, String message) {
    Assertions.assertTrue(checked.getTemplate().isPresent(), message);
    Assertions.assertEquals(template.getId(), checked.getTemplate().get().getId(), message);
    Assertions.assertEquals(1, checked.getTemplate().get().getVersion(), message);
  }

  private static PdfGateException assertRefused(int statusCode,
      org.junit.jupiter.api.function.Executable call, String message) {
    PdfGateException error = Assertions.assertThrows(PdfGateException.class, call, message);
    Assertions.assertEquals(statusCode, error.getStatusCode(), message);
    return error;
  }

  @Test
  @Order(1)
  public void createSigningTemplateCopiesTheDocumentAndReturnsItsRolesAndFields()
      throws Exception {
    sourceDocumentId = generateSourceDocument("Contract");

    template = client.createSigningTemplate(CreateSigningTemplateParams.builder()
        .name(TEMPLATE_NAME)
        .documents(Collections.singletonList(SigningTemplateDocument.builder()
            .sourceDocumentId(sourceDocumentId)
            .name("Contract")
            .build()))
        .metadata(Collections.singletonMap("source", "java-sdk-acceptance"))
        .build());

    Assertions.assertFalse(Strings.isBlank(template.getId()), "template id should be present");
    Assertions.assertEquals(TEMPLATE_NAME, template.getName(), "name should be echoed");
    Assertions.assertFalse(template.getVersion().isPresent(),
        "version should be absent until the first envelope");
    Assertions.assertFalse(template.getUpdatedAt().isPresent(),
        "updatedAt should be absent on a new template");
    Assertions.assertEquals(Collections.singletonMap("source", "java-sdk-acceptance"),
        template.getMetadata().get(), "metadata should be echoed");
    Assertions.assertNotNull(template.getCreatedAt(), "createdAt should be present");
    Assertions.assertEquals(1, template.getDocuments().size(), "one document should be stored");
    SigningTemplateDocumentResponse document = template.getDocuments().get(0);
    Assertions.assertEquals("Contract", document.getName(), "document name should be echoed");
    Assertions.assertNotEquals(sourceDocumentId, document.getDocumentId(),
        "the template should have its own copy of the document");
    Assertions.assertEquals(2, document.getRoles().size(), "both roles should be returned");
    Assertions.assertEquals("employee", document.getRoles().get(0).getName(),
        "the first role should be the employee");
    Assertions.assertEquals("manager", document.getRoles().get(1).getName(),
        "the second role should be the manager");
    List<SigningTemplateFieldResponse> employeeFields = document.getRoles().get(0).getFields();
    Assertions.assertEquals(2, employeeFields.size(), "the employee should have two fields");
    Assertions.assertEquals("employee_name", employeeFields.get(0).getName(),
        "the first field should be the name");
    Assertions.assertEquals(DocumentFieldType.TEXT, employeeFields.get(0).getType(),
        "the name should be a text field");
    Assertions.assertEquals("employee_signature", employeeFields.get(1).getName(),
        "the second field should be the signature");
    Assertions.assertEquals(DocumentFieldType.SIGNATURE, employeeFields.get(1).getType(),
        "the signature should be a signature field");
    Assertions.assertTrue(employeeFields.get(0).isRequired(), "the name should be required");
    Assertions.assertEquals(Optional.of(1), employeeFields.get(0).getPage(),
        "the name should be on the first page");
  }

  @Test
  @Order(2)
  public void createSigningTemplateRefusesASourceDocumentThatDoesNotExist() {
    assertRefused(404, () -> {
      PdfGateSigningTemplate unexpected = client.createSigningTemplate(
          CreateSigningTemplateParams.builder()
              .name(TEMPLATE_NAME + " Missing")
              .documents(Collections.singletonList(SigningTemplateDocument.builder()
                  .sourceDocumentId("000000000000000000000000")
                  .name("Contract")
                  .build()))
              .build());
      client.deleteSigningTemplate(
          DeleteSigningTemplateParams.builder().id(unexpected.getId()).build());
    }, "a source document that does not exist should be refused with 404");
  }

  @Test
  @Order(3)
  public void getSigningTemplateAndListSigningTemplatesReturnTheSigningTemplate()
      throws Exception {
    PdfGateSigningTemplate fetched = client.getSigningTemplate(
        GetSigningTemplateParams.builder().id(template.getId()).build());
    Assertions.assertEquals(template.getId(), fetched.getId(), "id should match");
    Assertions.assertEquals(template.getDocuments().get(0).getDocumentId(),
        fetched.getDocuments().get(0).getDocumentId(), "documentId should match");

    PdfGateSigningTemplateListResponse listed = client.listSigningTemplates();
    boolean found = false;
    for (PdfGateSigningTemplate item : listed.getSigningTemplates()) {
      found = found || template.getId().equals(item.getId());
    }
    Assertions.assertTrue(found, "the list should contain the new signing template");
    Assertions.assertEquals(1, listed.getPagination().getPage(), "page should default to 1");
    Assertions.assertEquals(20, listed.getPagination().getLimit(), "limit should default to 20");
    Assertions.assertTrue(listed.getPagination().getTotalRecords() >= 1,
        "totalRecords should count the new signing template");
    Assertions.assertTrue(listed.getPagination().getTotalPages() >= 1,
        "totalPages should be at least 1");

    PdfGateSigningTemplateListResponse firstOnly = client.listSigningTemplates(
        ListSigningTemplatesParams.builder().page(1).limit(1).build());
    Assertions.assertEquals(1, firstOnly.getSigningTemplates().size(),
        "a limit of 1 should return one signing template");
    Assertions.assertEquals(template.getId(), firstOnly.getSigningTemplates().get(0).getId(),
        "the newest signing template should come first");
    Assertions.assertEquals(1, firstOnly.getPagination().getLimit(), "limit should be echoed");
  }

  @Test
  @Order(4)
  public void updateSigningTemplateChangesTheNameAndTheMetadataAndKeepsTheDocuments()
      throws Exception {
    Map<String, Object> metadata = new LinkedHashMap<String, Object>();
    metadata.put("source", "java-sdk-acceptance");
    metadata.put("round", "2");

    PdfGateSigningTemplate updated = client.updateSigningTemplate(
        UpdateSigningTemplateParams.builder()
            .id(template.getId())
            .name(TEMPLATE_NAME + " Renamed")
            .metadata(metadata)
            .build());

    Assertions.assertEquals(TEMPLATE_NAME + " Renamed", updated.getName(),
        "name should be changed");
    Assertions.assertEquals(metadata, updated.getMetadata().get(),
        "metadata should be replaced");
    Assertions.assertEquals(template.getDocuments().get(0).getDocumentId(),
        updated.getDocuments().get(0).getDocumentId(), "the document should be kept");
    Assertions.assertTrue(updated.getUpdatedAt().isPresent(),
        "updatedAt should be present after an update");
  }

  @Test
  @Order(5)
  public void updateSigningTemplateRefusesARequestWithoutAValueToChange() {
    assertRefused(400, () ->
        client.updateSigningTemplate(
            UpdateSigningTemplateParams.builder().id(template.getId()).build()),
        "an update without a value to change should be refused with 400");
  }

  @Test
  @Order(6)
  public void createSigningTemplateEnvelopeCreatesAnUnsentEnvelopeWithTheTemplateAndVersion()
      throws Exception {
    envelope = createTemplateEnvelope(Arrays.asList(
        embeddedRecipient("employee", EMPLOYEE_EMAIL, "Anna Smith"),
        embeddedRecipient("manager", MANAGER_EMAIL, "John Doe")));

    Assertions.assertEquals(EnvelopeStatus.CREATED, envelope.getStatus(),
        "the envelope should be created, not sent");
    assertTemplateOfEnvelope(envelope,
        "the envelope should carry the template id and version 1");
    Assertions.assertEquals(1, envelope.getDocuments().size(),
        "the envelope should have one document");
    Assertions.assertNotEquals(template.getDocuments().get(0).getDocumentId(),
        envelope.getDocuments().get(0).getSourceDocumentId(),
        "the envelope should have its own copy of the document");
    Assertions.assertEquals(2, envelope.getDocuments().get(0).getRecipients().size(),
        "the envelope document should have both recipients");

    PDFGateEnvelope fetchedEnvelope = client.getEnvelope(
        GetEnvelopeParams.builder().id(envelope.getId()).build());
    assertTemplateOfEnvelope(fetchedEnvelope, "getEnvelope should return the template");

    PdfGateSigningTemplate fetchedTemplate = client.getSigningTemplate(
        GetSigningTemplateParams.builder().id(template.getId()).build());
    Assertions.assertEquals(Optional.of(1), fetchedTemplate.getVersion(),
        "the template should be at version 1 after its first envelope");
  }

  @Test
  @Order(7)
  public void createSigningTemplateEnvelopeRefusesARoleThatHasNoRecipient() {
    assertRefused(400, () ->
        createTemplateEnvelope(Collections.singletonList(
            embeddedRecipient("employee", "java-template-missing-" + RUN_ID + "@example.com",
                "Anna Smith"))),
        "a role without a recipient should be refused with 400");
  }

  @Test
  @Order(8)
  public void updateSigningTemplateReplacesTheDocumentsWithNewCopies() throws Exception {
    secondSourceDocumentId = generateSourceDocument("Contract, second edition");

    PdfGateSigningTemplate updated = client.updateSigningTemplate(
        UpdateSigningTemplateParams.builder()
            .id(template.getId())
            .documents(Collections.singletonList(SigningTemplateDocument.builder()
                .sourceDocumentId(secondSourceDocumentId)
                .name("Contract v2")
                .build()))
            .build());

    Assertions.assertEquals(1, updated.getDocuments().size(), "one document should be stored");
    Assertions.assertEquals("Contract v2", updated.getDocuments().get(0).getName(),
        "the new document name should be stored");
    Assertions.assertNotEquals(template.getDocuments().get(0).getDocumentId(),
        updated.getDocuments().get(0).getDocumentId(),
        "the new document should have a new documentId");
    // The version only moves when an envelope is created from the new state.
    Assertions.assertEquals(Optional.of(1), updated.getVersion(),
        "the version should stay at 1 until the next envelope");

    PDFGateEnvelope unchangedEnvelope = client.getEnvelope(
        GetEnvelopeParams.builder().id(envelope.getId()).build());
    assertTemplateOfEnvelope(unchangedEnvelope,
        "the envelope should keep the template id and version 1");
  }

  @Test
  @Order(9)
  public void deleteSigningTemplateRemovesTheSigningTemplateAndKeepsTheEnvelope()
      throws Exception {
    client.deleteSigningTemplate(
        DeleteSigningTemplateParams.builder().id(template.getId()).build());
    templateDeleted = true;

    assertRefused(404, () ->
        client.getSigningTemplate(
            GetSigningTemplateParams.builder().id(template.getId()).build()),
        "a deleted signing template should no longer be found");

    PDFGateEnvelope keptEnvelope = client.getEnvelope(
        GetEnvelopeParams.builder().id(envelope.getId()).build());
    assertTemplateOfEnvelope(keptEnvelope,
        "the envelope should keep the template id and version 1");
  }
}
