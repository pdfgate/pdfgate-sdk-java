package com.pdfgate;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Sandbox checks for brandings and for the branding, request text and viewers of an
 * envelope. The tests run in order and share one branding.
 *
 * <p>No branding is marked as default, so the default branding of the account stays as
 * it is. No envelope is sent, so no email goes out. The envelopes and the branding are
 * removed at the end.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PdfGateBrandingAcceptanceTest {
  private static final byte[] LOGO_240_BY_60 = Base64.getDecoder().decode(
      "iVBORw0KGgoAAAANSUhEUgAAAPAAAAA8CAIAAADXHaAKAAAAiUlEQVR42u3SAQkAAAzDsJm88wuajxGIgtLkHnZI"
          + "gKHB0GBoMDSGBkODocHQYGgMDYYGQ4OhwdAYGgwNhgZDg6ExNBgaDA2GBkNjaDA0GBoMDYbG0GBoMDQYGgyN"
          + "ocHQYGgwNIYGQ4OhwdBgaAwNhgZDg6HB0BgaDA2GBkODoTE0GBoMDYYGQ7Ov04xGEOJpAXQAAAAASUVORK5C"
          + "YII="
  );
  private static final byte[] LOGO_120_BY_120 = Base64.getDecoder().decode(
      "iVBORw0KGgoAAAANSUhEUgAAAHgAAAB4CAIAAAC2BqGFAAAArklEQVR42u3QMQEAAAwCIEPYP6sttgcikHIiCkSL"
          + "RrRo0YgWjWjRohEtGtGiRSNaNKJFi0a0aESLFo1o0YgWLRrRohEtWjSiRSNatGhEi0a0aNGIFo1o0aIRLRrR"
          + "okUjWjSiRYtGtGhEixaNaNGIFi0a0aIRLVo0okUjWrRoRItGtGjRiBaNaNGiES0a0aJFI1o0okWLRrRoRIsW"
          + "jWjRiBYtGtGiES1aNKJFI/rfAKziL8Rn5gX8AAAAAElFTkSuQmCC"
  );
  private static final String SOURCE_HTML = "<html>"
      + "<body style=\"font-family: Arial, sans-serif; padding: 40px;\">"
      + "<h2>Agreement</h2>"
      + "<div style=\"margin-top: 30px;\">"
      + "<label>Full Name</label><br />"
      + "<input type=\"text\" name=\"recipient-name\" "
      + "style=\"width: 300px; height: 30px;\" />"
      + "</div>"
      + "<div style=\"margin-top: 30px;\">"
      + "<label>Signature</label><br />"
      + "<pdfgate-signature-field name=\"signature\" "
      + "style=\"width: 200px; height: 200px;\"></pdfgate-signature-field>"
      + "</div>"
      + "<div style=\"margin-top: 30px;\">"
      + "<label>Date</label><br />"
      + "<input type=\"datetime-local\" name=\"signature-date\" pdfgate-auto-fill=\"true\" "
      + "style=\"width: 200px; height: 30px;\" />"
      + "</div>"
      + "</body>"
      + "</html>";
  private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);
  private static final String BRANDING_NAME = "Java SDK acceptance " + RUN_ID;
  private static final String RECIPIENT_EMAIL = "anna-" + RUN_ID + "@example.com";
  private static final String VIEWER_EMAIL = "viewer-" + RUN_ID + "@example.com";

  private static PdfGate client;
  private static String sourceDocumentId;
  private static PdfGateBrandingResponse branding;
  private static boolean brandingDeleted;
  private static final List<String> envelopeIds = new ArrayList<String>();

  @BeforeAll
  static void beforeAll() throws IOException {
    String apiKey = System.getenv("PDFGATE_API_KEY");

    Assumptions.assumeTrue(!Strings.isBlank(apiKey), "PDFGATE_API_KEY not set");
    Assumptions.assumeTrue(apiKey.startsWith("test_"), "PDFGATE_API_KEY must be a sandbox key");

    client = new PdfGate(apiKey);
    sourceDocumentId = client.generatePdf(GeneratePdfParams.builder()
        .html(SOURCE_HTML)
        .enableFormFields(true)
        .build()).getId();
  }

  @AfterAll
  static void afterAll() {
    if (client == null) {
      return;
    }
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
    if (branding != null && !brandingDeleted) {
      try {
        client.deleteBranding(DeleteBrandingParams.builder().id(branding.getId()).build());
      } catch (IOException e) {
        System.err.println("Could not delete branding " + branding.getId() + ": "
            + e.getMessage());
      }
    }
  }

  private static List<EnvelopeDocument> documentsFor(EnvelopeRecipient recipient) {
    return Collections.singletonList(EnvelopeDocument.builder()
        .sourceDocumentId(sourceDocumentId)
        .name("Branding Agreement")
        .recipients(Collections.singletonList(recipient))
        .build());
  }

  private static EnvelopeRecipient plainRecipient() {
    return EnvelopeRecipient.builder()
        .email(RECIPIENT_EMAIL)
        .name("Anna Smith")
        .build();
  }

  private static PDFGateEnvelope createEnvelope(CreateEnvelopeParams params) throws IOException {
    PDFGateEnvelope created = client.createEnvelope(params);
    envelopeIds.add(created.getId());
    return created;
  }

  private static PdfGateException assertRefused(int statusCode,
      org.junit.jupiter.api.function.Executable call, String message) {
    PdfGateException error = Assertions.assertThrows(PdfGateException.class, call, message);
    Assertions.assertEquals(statusCode, error.getStatusCode(), message);
    return error;
  }

  @Test
  @Order(1)
  public void createBrandingUploadsALogo() throws Exception {
    branding = client.createBranding(CreateBrandingParams.builder()
        .name(BRANDING_NAME)
        .logo(new FileParam("logo.png", LOGO_240_BY_60))
        .primaryColor("#0055d4")
        .metadata(Collections.singletonMap("source", "java-sdk-acceptance"))
        .build());

    Assertions.assertFalse(Strings.isBlank(branding.getId()), "branding id should be present");
    Assertions.assertEquals(BRANDING_NAME, branding.getName(), "name should be echoed");
    Assertions.assertFalse(branding.isDefault(), "the branding should not be the default");
    Assertions.assertEquals(240, branding.getLogoWidth(), "logo width should be read");
    Assertions.assertEquals(60, branding.getLogoHeight(), "logo height should be read");
    Assertions.assertEquals(Optional.of("#0055d4"), branding.getPrimaryColor(),
        "colour should be echoed");
    Assertions.assertEquals("java-sdk-acceptance", branding.getMetadata().get().get("source"),
        "metadata should be echoed");
    Assertions.assertTrue(branding.getLogoUrl().matches(".*/branding/logo/.+\\.png$"),
        "logoUrl should point to the stored PNG");
    Assertions.assertNotNull(branding.getCreatedAt(), "createdAt should be present");
  }

  @Test
  @Order(2)
  public void createBrandingRefusesAColourThatIsTooLight() {
    assertRefused(400, () -> {
      PdfGateBrandingResponse unexpected = client.createBranding(CreateBrandingParams.builder()
          .name(BRANDING_NAME + " light")
          .logo(new FileParam("logo.png", LOGO_240_BY_60))
          .primaryColor("#ffffff")
          .build());
      client.deleteBranding(DeleteBrandingParams.builder().id(unexpected.getId()).build());
    }, "a colour too light for white text should be refused with 400");
  }

  @Test
  @Order(3)
  public void getBrandingAndListBrandingsReturnTheBranding() throws Exception {
    PdfGateBrandingResponse fetched = client.getBranding(
        GetBrandingParams.builder().id(branding.getId()).build());
    Assertions.assertEquals(branding.getId(), fetched.getId(), "id should match");
    Assertions.assertEquals(branding.getLogoUrl(), fetched.getLogoUrl(), "logoUrl should match");

    PdfGateBrandingListResponse listed = client.listBrandings();
    boolean found = false;
    for (PdfGateBrandingResponse item : listed.getBrandings()) {
      found = found || branding.getId().equals(item.getId());
    }
    Assertions.assertTrue(found, "the list should contain the new branding");
  }

  @Test
  @Order(4)
  public void updateBrandingRenamesAndRemovesTheColour() throws Exception {
    PdfGateBrandingResponse updated = client.updateBranding(UpdateBrandingParams.builder()
        .id(branding.getId())
        .name(BRANDING_NAME + " renamed")
        .primaryColor("")
        .build());

    Assertions.assertEquals(BRANDING_NAME + " renamed", updated.getName(),
        "name should be changed");
    Assertions.assertFalse(updated.getPrimaryColor().isPresent(), "colour should be removed");
    Assertions.assertEquals("java-sdk-acceptance", updated.getMetadata().get().get("source"),
        "metadata should be kept");
    Assertions.assertEquals(240, updated.getLogoWidth(), "logo should be kept");
  }

  @Test
  @Order(5)
  public void updateBrandingReplacesTheLogo() throws Exception {
    PdfGateBrandingResponse updated = client.updateBranding(UpdateBrandingParams.builder()
        .id(branding.getId())
        .logo(new FileParam("square.png", LOGO_120_BY_120))
        .primaryColor("#1a1a1a")
        .build());

    Assertions.assertEquals(120, updated.getLogoWidth(), "logo width should be replaced");
    Assertions.assertEquals(120, updated.getLogoHeight(), "logo height should be replaced");
    Assertions.assertEquals(branding.getLogoUrl(), updated.getLogoUrl(),
        "logoUrl should stay the same");
    Assertions.assertEquals(Optional.of("#1a1a1a"), updated.getPrimaryColor(),
        "colour should be set");
    Assertions.assertEquals(BRANDING_NAME + " renamed", updated.getName(),
        "name should be kept");
  }

  @Test
  @Order(6)
  public void updateBrandingRemovesTheColourInAMultipartRequest() throws Exception {
    PdfGateBrandingResponse updated = client.updateBranding(UpdateBrandingParams.builder()
        .id(branding.getId())
        .logo(new FileParam("square.png", LOGO_120_BY_120))
        .primaryColor("")
        .build());

    Assertions.assertFalse(updated.getPrimaryColor().isPresent(),
        "an empty colour sent with a logo should remove the colour");
    Assertions.assertEquals(120, updated.getLogoWidth(), "logo should be kept");
  }

  @Test
  @Order(7)
  public void createEnvelopeTakesABrandingRequestTextAndViewers() throws Exception {
    PDFGateEnvelope created = createEnvelope(CreateEnvelopeParams.builder()
        .requesterName("John Doe")
        .brandingId(branding.getId())
        .requestSubject("Please sign {{documentName}}")
        .requestNote("Hi {{recipientName}},\n{{requesterName}} asks you to sign.")
        .viewers(Collections.singletonList(EnvelopeViewer.builder()
            .email(VIEWER_EMAIL)
            .name("Vera Viewer")
            .build()))
        .documents(documentsFor(EnvelopeRecipient.builder()
            .email(RECIPIENT_EMAIL)
            .name("Anna Smith")
            .requestSubject("For you only")
            .requestNote("This message is for one recipient.")
            .build()))
        .build());

    Assertions.assertEquals(Optional.of(branding.getId()), created.getBrandingId(),
        "brandingId should be echoed");
    Assertions.assertEquals(Optional.of("Please sign {{documentName}}"),
        created.getRequestSubject(), "requestSubject should be echoed");
    Assertions.assertEquals(
        Optional.of("Hi {{recipientName}},\n{{requesterName}} asks you to sign."),
        created.getRequestNote(), "requestNote should be echoed with its line break");
    Assertions.assertEquals(1, created.getViewers().get().size(), "one viewer should be stored");
    EnvelopeViewerResponse viewer = created.getViewers().get().get(0);
    Assertions.assertEquals(VIEWER_EMAIL, viewer.getEmail(), "viewer email should be echoed");
    Assertions.assertEquals("Vera Viewer", viewer.getName(), "viewer name should be echoed");
    Assertions.assertFalse(viewer.getPreviewLink().isPresent(),
        "previewLink should be absent until a document is completed");
    EnvelopeRecipientResponse recipient =
        created.getDocuments().get(0).getRecipients().get(0);
    Assertions.assertEquals(Optional.of("For you only"), recipient.getRequestSubject(),
        "the recipient's own requestSubject should be echoed");
    Assertions.assertEquals(Optional.of("This message is for one recipient."),
        recipient.getRequestNote(), "the recipient's own requestNote should be echoed");

    PDFGateEnvelope fetched = client.getEnvelope(
        GetEnvelopeParams.builder().id(created.getId()).build());
    Assertions.assertEquals(Optional.of(branding.getId()), fetched.getBrandingId(),
        "getEnvelope should return the brandingId");
    Assertions.assertEquals(1, fetched.getViewers().get().size(),
        "getEnvelope should return the viewer");
  }

  @Test
  @Order(8)
  public void createEnvelopeWithNoBranding() throws Exception {
    PDFGateEnvelope created = createEnvelope(CreateEnvelopeParams.builder()
        .requesterName("John Doe")
        .noBranding(true)
        .documents(documentsFor(plainRecipient()))
        .build());

    Assertions.assertFalse(created.getBrandingId().isPresent(), "brandingId should be absent");
    Assertions.assertFalse(created.getViewers().isPresent(), "viewers should be absent");
    Assertions.assertFalse(created.getRequestSubject().isPresent(),
        "requestSubject should be absent");
  }

  @Test
  @Order(9)
  public void createEnvelopeRefusesAnUnknownPlaceholderAndAViewerWhoIsARecipient() {
    PdfGateException placeholderError = assertRefused(400, () ->
        createEnvelope(CreateEnvelopeParams.builder()
            .requesterName("John Doe")
            .noBranding(true)
            .requestSubject("Hello {{unknownPlaceholder}}")
            .documents(documentsFor(plainRecipient()))
            .build()),
        "an unknown placeholder should be refused with 400");
    Assertions.assertTrue(placeholderError.getMessage().contains("unknownPlaceholder")
            || String.valueOf(placeholderError.getResponseBody()).contains("unknownPlaceholder"),
        "the error should name the placeholder");

    assertRefused(400, () ->
        createEnvelope(CreateEnvelopeParams.builder()
            .requesterName("John Doe")
            .noBranding(true)
            .viewers(Collections.singletonList(EnvelopeViewer.builder()
                .email(RECIPIENT_EMAIL)
                .name("Anna Smith")
                .build()))
            .documents(documentsFor(plainRecipient()))
            .build()),
        "a viewer who is also a recipient should be refused with 400");
  }

  @Test
  @Order(10)
  public void deleteBrandingRemovesIt() throws Exception {
    client.deleteBranding(DeleteBrandingParams.builder().id(branding.getId()).build());
    brandingDeleted = true;

    assertRefused(404, () ->
        client.getBranding(GetBrandingParams.builder().id(branding.getId()).build()),
        "a deleted branding should no longer be found");
  }
}
