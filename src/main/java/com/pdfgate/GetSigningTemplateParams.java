package com.pdfgate;

/**
 * Parameters for retrieving a signing template.
 */
public final class GetSigningTemplateParams {
  /**
   * Signing template id to retrieve.
   */
  private final String id;

  private GetSigningTemplateParams(Builder builder) {
    this.id = builder.id;
  }

  /**
   * Creates a new builder for get signing template parameters.
   *
   * @return the builder for get signing template parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the signing template id to retrieve.
   *
   * @return the signing template id to retrieve.
   */
  public String getId() {
    return id;
  }

  /**
   * Builder for {@link GetSigningTemplateParams}.
   */
  public static final class Builder {
    /**
     * Signing template id to retrieve.
     */
    private String id;

    /**
     * Creates a builder for get signing template parameters.
     */
    public Builder() {
    }

    /**
     * Sets the signing template id to retrieve.
     *
     * @param id the signing template id to retrieve.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Builds the get signing template parameters.
     *
     * @return the get signing template parameters.
     */
    public GetSigningTemplateParams build() {
      return new GetSigningTemplateParams(this);
    }
  }
}
