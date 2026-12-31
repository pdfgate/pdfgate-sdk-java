package com.pdfgate;

import java.util.List;

/**
 * Document parameters for a create signing template envelope request.
 *
 * <p>The document is named by the {@code documentId} it has in the signing template,
 * in place of a {@code sourceDocumentId}.
 */
public final class SigningTemplateEnvelopeDocument {
  private final String documentId;
  private final String name;
  private final List<EnvelopeRecipient> recipients;

  /**
   * Initializes signing template envelope document parameters from the builder.
   *
   * @param builder builder with configured values.
   */
  private SigningTemplateEnvelopeDocument(Builder builder) {
    this.documentId = builder.documentId;
    this.name = builder.name;
    this.recipients = builder.recipients;
  }

  /**
   * Creates a new builder for signing template envelope document parameters.
   *
   * @return the builder for signing template envelope document parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the ID of the document in the signing template.
   *
   * @return the ID of the document in the signing template.
   */
  public String getDocumentId() {
    return documentId;
  }

  /**
   * Returns the document name inside the envelope, if present.
   *
   * @return the document name inside the envelope, if present.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the recipients for the document.
   *
   * @return the recipients for the document.
   */
  public List<EnvelopeRecipient> getRecipients() {
    return recipients;
  }

  /**
   * Builder for {@link SigningTemplateEnvelopeDocument}.
   */
  public static final class Builder {
    private String documentId;
    private String name;
    private List<EnvelopeRecipient> recipients;

    private Builder() {
    }

    /**
     * Sets the {@code documentId} of the document in the signing template.
     *
     * @param documentId ID of the document in the signing template.
     * @return this builder.
     */
    public Builder documentId(String documentId) {
      this.documentId = documentId;
      return this;
    }

    /**
     * Sets the name of the document in the envelope. Defaults to its name in the
     * template.
     *
     * @param name name of the document in the envelope.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets the recipients for the document, one for each role of the template
     * document. Every recipient needs the {@code role} it takes, set with
     * {@link EnvelopeRecipient.Builder#role(String)}.
     *
     * @param recipients recipients for the document.
     * @return this builder.
     */
    public Builder recipients(List<EnvelopeRecipient> recipients) {
      this.recipients = recipients;
      return this;
    }

    /**
     * Builds the signing template envelope document parameters.
     *
     * @return the signing template envelope document parameters.
     */
    public SigningTemplateEnvelopeDocument build() {
      return new SigningTemplateEnvelopeDocument(this);
    }
  }
}
