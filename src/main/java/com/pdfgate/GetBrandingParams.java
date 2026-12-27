package com.pdfgate;

/**
 * Parameters for retrieving a branding.
 */
public final class GetBrandingParams {
  /**
   * Branding id to retrieve.
   */
  private final String id;

  private GetBrandingParams(Builder builder) {
    this.id = builder.id;
  }

  /**
   * Creates a new builder for get branding parameters.
   *
   * @return the builder for get branding parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the branding id to retrieve.
   *
   * @return the branding id to retrieve.
   */
  public String getId() {
    return id;
  }

  /**
   * Builder for {@link GetBrandingParams}.
   */
  public static final class Builder {
    /**
     * Branding id to retrieve.
     */
    private String id;

    /**
     * Creates a builder for get branding parameters.
     */
    public Builder() {
    }

    /**
     * Sets the branding id to retrieve.
     *
     * @param id the branding id to retrieve.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Builds the get branding parameters.
     *
     * @return the get branding parameters.
     */
    public GetBrandingParams build() {
      return new GetBrandingParams(this);
    }
  }
}
