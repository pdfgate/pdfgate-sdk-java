package com.pdfgate;

/**
 * Viewer parameters for a create envelope request.
 *
 * <p>A viewer does not sign. They get an email when a document of the envelope is
 * completed, with a link to the signed documents and their audit logs.
 */
public final class EnvelopeViewer {
  private final String email;
  private final String name;

  /**
   * Initializes envelope viewer parameters from the builder.
   *
   * @param builder builder with configured values.
   */
  private EnvelopeViewer(Builder builder) {
    this.email = builder.email;
    this.name = builder.name;
  }

  /**
   * Creates a new builder for envelope viewer parameters.
   *
   * @return the builder for envelope viewer parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the viewer email address.
   *
   * @return the viewer email address.
   */
  public String getEmail() {
    return email;
  }

  /**
   * Returns the viewer display name.
   *
   * @return the viewer display name.
   */
  public String getName() {
    return name;
  }

  /**
   * Builder for {@link EnvelopeViewer}.
   */
  public static final class Builder {
    private String email;
    private String name;

    private Builder() {
    }

    /**
     * Sets the viewer email address. It cannot be the email of a recipient of the
     * envelope.
     *
     * @param email viewer email address.
     * @return this builder.
     */
    public Builder email(String email) {
      this.email = email;
      return this;
    }

    /**
     * Sets the viewer display name.
     *
     * @param name viewer display name.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Builds the envelope viewer parameters.
     *
     * @return the envelope viewer parameters.
     */
    public EnvelopeViewer build() {
      return new EnvelopeViewer(this);
    }
  }
}
