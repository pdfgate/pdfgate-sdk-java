package com.pdfgate;

import java.util.List;

/**
 * Parameters for updating a signing template.
 *
 * <p>Only the values that are set change. At least one of {@code name},
 * {@code metadata} and {@code documents} is needed.
 */
public final class UpdateSigningTemplateParams {
  /**
   * Signing template id to update.
   */
  private final String id;

  /**
   * Optional new signing template name.
   */
  private final String name;

  /**
   * Optional new metadata attached to the signing template.
   */
  private final Object metadata;

  /**
   * Optional stored documents that replace the documents of the template.
   */
  private final List<SigningTemplateDocument> documents;

  private UpdateSigningTemplateParams(Builder builder) {
    this.id = builder.id;
    this.name = builder.name;
    this.metadata = builder.metadata;
    this.documents = builder.documents;
  }

  /**
   * Creates a new builder for update signing template parameters.
   *
   * @return the builder for update signing template parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the signing template id to update.
   *
   * @return the signing template id to update.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the new signing template name, if present.
   *
   * @return the new signing template name, if present.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the new metadata attached to the signing template, if present.
   *
   * @return the new metadata attached to the signing template, if present.
   */
  public Object getMetadata() {
    return metadata;
  }

  /**
   * Returns the stored documents that replace the documents of the template, if
   * present.
   *
   * @return the stored documents that replace the documents of the template, if present.
   */
  public List<SigningTemplateDocument> getDocuments() {
    return documents;
  }

  /**
   * Builder for {@link UpdateSigningTemplateParams}.
   */
  public static final class Builder {
    /**
     * Signing template id to update.
     */
    private String id;

    /**
     * Optional new signing template name.
     */
    private String name;

    /**
     * Optional new metadata attached to the signing template.
     */
    private Object metadata;

    /**
     * Optional stored documents that replace the documents of the template.
     */
    private List<SigningTemplateDocument> documents;

    /**
     * Creates a builder for update signing template parameters.
     */
    public Builder() {
    }

    /**
     * Sets the signing template id to update.
     *
     * @param id the signing template id to update.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Sets the new signing template name.
     *
     * @param name the new signing template name.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets the new metadata attached to the signing template. It replaces the
     * stored metadata as a whole.
     *
     * @param metadata the new metadata attached to the signing template.
     * @return this builder.
     */
    public Builder metadata(Object metadata) {
      this.metadata = metadata;
      return this;
    }

    /**
     * Sets the stored documents that replace the documents of the template. Every
     * document of the template is replaced with a new copy, and each new document
     * gets a new {@code documentId}.
     *
     * @param documents the stored documents that replace the documents of the template.
     * @return this builder.
     */
    public Builder documents(List<SigningTemplateDocument> documents) {
      this.documents = documents;
      return this;
    }

    /**
     * Builds the update signing template parameters.
     *
     * @return the update signing template parameters.
     */
    public UpdateSigningTemplateParams build() {
      return new UpdateSigningTemplateParams(this);
    }
  }
}
