package com.pdfgate;

/**
 * Parameters for deleting a signing template.
 */
public final class DeleteSigningTemplateParams {
  /**
   * Signing template id to delete.
   */
  private final String id;

  private DeleteSigningTemplateParams(Builder builder) {
    this.id = builder.id;
  }

  /**
   * Creates a new builder for delete signing template parameters.
   *
   * @return the builder for delete signing template parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the signing template id to delete.
   *
   * @return the signing template id to delete.
   */
  public String getId() {
    return id;
  }

  /**
   * Builder for {@link DeleteSigningTemplateParams}.
   */
  public static final class Builder {
    /**
     * Signing template id to delete.
     */
    private String id;

    /**
     * Creates a builder for delete signing template parameters.
     */
    public Builder() {
    }

    /**
     * Sets the signing template id to delete.
     *
     * @param id the signing template id to delete.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Builds the delete signing template parameters.
     *
     * @return the delete signing template parameters.
     */
    public DeleteSigningTemplateParams build() {
      return new DeleteSigningTemplateParams(this);
    }
  }
}
