package com.pdfgate;

/**
 * Parameters for creating a branding.
 */
public final class CreateBrandingParams {
  /**
   * Branding name.
   */
  private final String name;

  /**
   * Logo file.
   */
  private final FileParam logo;

  /**
   * Optional colour as a hex value.
   */
  private final String primaryColor;

  /**
   * Optional flag that makes this the default branding of the account.
   */
  private final Boolean isDefault;

  /**
   * Optional metadata attached to the branding.
   */
  private final Object metadata;

  private CreateBrandingParams(Builder builder) {
    this.name = builder.name;
    this.logo = builder.logo;
    this.primaryColor = builder.primaryColor;
    this.isDefault = builder.isDefault;
    this.metadata = builder.metadata;
  }

  /**
   * Creates a new builder for create branding parameters.
   *
   * @return the builder for create branding parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the branding name.
   *
   * @return the branding name.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the logo file.
   *
   * @return the logo file.
   */
  public FileParam getLogo() {
    return logo;
  }

  /**
   * Returns the colour as a hex value, if present.
   *
   * @return the colour as a hex value, if present.
   */
  public String getPrimaryColor() {
    return primaryColor;
  }

  /**
   * Returns whether this becomes the default branding of the account, if present.
   *
   * @return whether this becomes the default branding of the account, if present.
   */
  public Boolean getIsDefault() {
    return isDefault;
  }

  /**
   * Returns metadata attached to the branding, if present.
   *
   * @return metadata attached to the branding, if present.
   */
  public Object getMetadata() {
    return metadata;
  }

  /**
   * Builder for {@link CreateBrandingParams}.
   */
  public static final class Builder {
    /**
     * Branding name.
     */
    private String name;

    /**
     * Logo file.
     */
    private FileParam logo;

    /**
     * Optional colour as a hex value.
     */
    private String primaryColor;

    /**
     * Optional flag that makes this the default branding of the account.
     */
    private Boolean isDefault;

    /**
     * Optional metadata attached to the branding.
     */
    private Object metadata;

    /**
     * Creates a builder for create branding parameters.
     */
    public Builder() {
    }

    /**
     * Sets the branding name (required, up to 100 characters).
     *
     * @param name the branding name.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets the logo file (required). The logo is a PNG or JPG of up to 200 KB, with
     * a width and a height of up to 2000 pixels each.
     *
     * @param logo the logo file.
     * @return this builder.
     */
    public Builder logo(FileParam logo) {
      this.logo = logo;
      return this;
    }

    /**
     * Sets the colour as a hex value such as {@code #0055d4}. The colour has to be
     * dark enough for white text.
     *
     * @param primaryColor the colour as a hex value.
     * @return this builder.
     */
    public Builder primaryColor(String primaryColor) {
      this.primaryColor = primaryColor;
      return this;
    }

    /**
     * Sets whether this becomes the default branding of the account. The default
     * branding is used for every envelope created without a {@code brandingId}.
     *
     * @param isDefault whether this becomes the default branding of the account.
     * @return this builder.
     */
    public Builder isDefault(Boolean isDefault) {
      this.isDefault = isDefault;
      return this;
    }

    /**
     * Sets metadata attached to the branding.
     *
     * @param metadata metadata attached to the branding.
     * @return this builder.
     */
    public Builder metadata(Object metadata) {
      this.metadata = metadata;
      return this;
    }

    /**
     * Builds the create branding parameters.
     *
     * @return the create branding parameters.
     */
    public CreateBrandingParams build() {
      return new CreateBrandingParams(this);
    }
  }
}
