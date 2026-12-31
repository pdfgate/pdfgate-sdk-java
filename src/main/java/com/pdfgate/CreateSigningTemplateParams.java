package com.pdfgate;

import java.util.List;

/**
 * Parameters for creating a signing template.
 */
public final class CreateSigningTemplateParams {
  /**
   * Signing template name.
   */
  private final String name;

  /**
   * Stored documents to copy into the template.
   */
  private final List<SigningTemplateDocument> documents;

  /**
   * Optional metadata attached to the signing template.
   */
  private final Object metadata;

  private CreateSigningTemplateParams(Builder builder) {
    this.name = builder.name;
    this.documents = builder.documents;
    this.metadata = builder.metadata;
  }

  /**
   * Creates a new builder for create signing template parameters.
   *
   * @return the builder for create signing template parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the signing template name.
   *
   * @return the signing template name.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the stored documents to copy into the template.
   *
   * @return the stored documents to copy into the template.
   */
  public List<SigningTemplateDocument> getDocuments() {
    return documents;
  }

  /**
   * Returns metadata attached to the signing template, if present.
   *
   * @return metadata attached to the signing template, if present.
   */
  public Object getMetadata() {
    return metadata;
  }

  /**
   * Builder for {@link CreateSigningTemplateParams}.
   */
  public static final class Builder {
    /**
     * Signing template name.
     */
    private String name;

    /**
     * Stored documents to copy into the template.
     */
    private List<SigningTemplateDocument> documents;

    /**
     * Optional metadata attached to the signing template.
     */
    private Object metadata;

    /**
     * Creates a builder for create signing template parameters.
     */
    public Builder() {
    }

    /**
     * Sets the signing template name (required).
     *
     * @param name the signing template name.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets the stored documents to copy into the template (required), each with a
     * {@code sourceDocumentId} and a {@code name}. A source document must be a
     * stored document with fillable fields.
     *
     * @param documents the stored documents to copy into the template.
     * @return this builder.
     */
    public Builder documents(List<SigningTemplateDocument> documents) {
      this.documents = documents;
      return this;
    }

    /**
     * Sets metadata attached to the signing template.
     *
     * @param metadata metadata attached to the signing template.
     * @return this builder.
     */
    public Builder metadata(Object metadata) {
      this.metadata = metadata;
      return this;
    }

    /**
     * Builds the create signing template parameters.
     *
     * @return the create signing template parameters.
     */
    public CreateSigningTemplateParams build() {
      return new CreateSigningTemplateParams(this);
    }
  }
}
