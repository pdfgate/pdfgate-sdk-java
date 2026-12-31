package com.pdfgate;

/**
 * Document parameters for a create or update signing template request.
 *
 * <p>A stored document that a signing template takes a copy of.
 */
public final class SigningTemplateDocument {
  private final String sourceDocumentId;
  private final String name;

  /**
   * Initializes signing template document parameters from the builder.
   *
   * @param builder builder with configured values.
   */
  private SigningTemplateDocument(Builder builder) {
    this.sourceDocumentId = builder.sourceDocumentId;
    this.name = builder.name;
  }

  /**
   * Creates a new builder for signing template document parameters.
   *
   * @return the builder for signing template document parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the source document ID.
   *
   * @return the source document ID.
   */
  public String getSourceDocumentId() {
    return sourceDocumentId;
  }

  /**
   * Returns the document name inside the signing template and its envelopes.
   *
   * @return the document name inside the signing template and its envelopes.
   */
  public String getName() {
    return name;
  }

  /**
   * Builder for {@link SigningTemplateDocument}.
   */
  public static final class Builder {
    private String sourceDocumentId;
    private String name;

    private Builder() {
    }

    /**
     * Sets the ID of a stored document with fillable fields. The template gets its
     * own copy of the document and of its fields.
     *
     * @param sourceDocumentId source document ID.
     * @return this builder.
     */
    public Builder sourceDocumentId(String sourceDocumentId) {
      this.sourceDocumentId = sourceDocumentId;
      return this;
    }

    /**
     * Sets the name of the document inside the signing template and its envelopes.
     *
     * @param name name of the document inside the signing template.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Builds the signing template document parameters.
     *
     * @return the signing template document parameters.
     */
    public SigningTemplateDocument build() {
      return new SigningTemplateDocument(this);
    }
  }
}
