package com.pdfgate;

/**
 * Parameters for deleting a branding.
 */
public final class DeleteBrandingParams {
  /**
   * Branding id to delete.
   */
  private final String id;

  private DeleteBrandingParams(Builder builder) {
    this.id = builder.id;
  }

  /**
   * Creates a new builder for delete branding parameters.
   *
   * @return the builder for delete branding parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the branding id to delete.
   *
   * @return the branding id to delete.
   */
  public String getId() {
    return id;
  }

  /**
   * Builder for {@link DeleteBrandingParams}.
   */
  public static final class Builder {
    /**
     * Branding id to delete.
     */
    private String id;

    /**
     * Creates a builder for delete branding parameters.
     */
    public Builder() {
    }

    /**
     * Sets the branding id to delete.
     *
     * @param id the branding id to delete.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Builds the delete branding parameters.
     *
     * @return the delete branding parameters.
     */
    public DeleteBrandingParams build() {
      return new DeleteBrandingParams(this);
    }
  }
}
