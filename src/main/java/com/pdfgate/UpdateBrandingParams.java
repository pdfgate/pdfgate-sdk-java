package com.pdfgate;

/**
 * Parameters for updating a branding.
 *
 * <p>Only the values that are set change.
 */
public final class UpdateBrandingParams {
  /**
   * Branding id to update.
   */
  private final String id;

  /**
   * Optional new branding name.
   */
  private final String name;

  /**
   * Optional new logo file.
   */
  private final FileParam logo;

  /**
   * Optional new colour as a hex value. An empty string removes the colour.
   */
  private final String primaryColor;

  /**
   * Optional flag that sets or removes the default mark.
   */
  private final Boolean isDefault;

  /**
   * Optional new metadata attached to the branding.
   */
  private final Object metadata;

  private UpdateBrandingParams(Builder builder) {
    this.id = builder.id;
    this.name = builder.name;
    this.logo = builder.logo;
    this.primaryColor = builder.primaryColor;
    this.isDefault = builder.isDefault;
    this.metadata = builder.metadata;
  }

  /**
   * Creates a new builder for update branding parameters.
   *
   * @return the builder for update branding parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the branding id to update.
   *
   * @return the branding id to update.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the new branding name, if present.
   *
   * @return the new branding name, if present.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the new logo file, if present.
   *
   * @return the new logo file, if present.
   */
  public FileParam getLogo() {
    return logo;
  }

  /**
   * Returns the new colour as a hex value, if present. An empty string removes the
   * colour.
   *
   * @return the new colour as a hex value, if present.
   */
  public String getPrimaryColor() {
    return primaryColor;
  }

  /**
   * Returns whether the branding becomes or stops being the default, if present.
   *
   * @return whether the branding becomes or stops being the default, if present.
   */
  public Boolean getIsDefault() {
    return isDefault;
  }

  /**
   * Returns the new metadata attached to the branding, if present.
   *
   * @return the new metadata attached to the branding, if present.
   */
  public Object getMetadata() {
    return metadata;
  }

  /**
   * Builder for {@link UpdateBrandingParams}.
   */
  public static final class Builder {
    /**
     * Branding id to update.
     */
    private String id;

    /**
     * Optional new branding name.
     */
    private String name;

    /**
     * Optional new logo file.
     */
    private FileParam logo;

    /**
     * Optional new colour as a hex value. An empty string removes the colour.
     */
    private String primaryColor;

    /**
     * Optional flag that sets or removes the default mark.
     */
    private Boolean isDefault;

    /**
     * Optional new metadata attached to the branding.
     */
    private Object metadata;

    /**
     * Creates a builder for update branding parameters.
     */
    public Builder() {
    }

    /**
     * Sets the branding id to update.
     *
     * @param id the branding id to update.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Sets the new branding name (up to 100 characters).
     *
     * @param name the new branding name.
     * @return this builder.
     */
    public Builder name(String name) {
      this.name = name;
      return this;
    }

    /**
     * Sets a new logo file. The logo is a PNG or JPG of up to 200 KB, with a width
     * and a height of up to 2000 pixels each. The request is sent as multipart when
     * a logo is set. The address of a replaced logo keeps working. The ending of
     * {@code logoUrl} follows the file type, so it changes when a PNG is replaced
     * with a JPG. The new image can take up to 10 minutes to appear.
     *
     * @param logo the new logo file.
     * @return this builder.
     */
    public Builder logo(FileParam logo) {
      this.logo = logo;
      return this;
    }

    /**
     * Sets the new colour as a hex value such as {@code #0055d4}. The colour has to
     * be dark enough for white text. An empty string removes the colour.
     *
     * @param primaryColor the new colour as a hex value, or an empty string to remove
     *                     the colour.
     * @return this builder.
     */
    public Builder primaryColor(String primaryColor) {
      this.primaryColor = primaryColor;
      return this;
    }

    /**
     * Sets or removes the default mark. {@code true} makes this the default branding
     * of the account in place of the previous one, {@code false} removes the mark.
     *
     * @param isDefault whether the branding becomes or stops being the default.
     * @return this builder.
     */
    public Builder isDefault(Boolean isDefault) {
      this.isDefault = isDefault;
      return this;
    }

    /**
     * Sets the new metadata attached to the branding. It replaces the stored
     * metadata as a whole.
     *
     * @param metadata the new metadata attached to the branding.
     * @return this builder.
     */
    public Builder metadata(Object metadata) {
      this.metadata = metadata;
      return this;
    }

    /**
     * Builds the update branding parameters.
     *
     * @return the update branding parameters.
     */
    public UpdateBrandingParams build() {
      return new UpdateBrandingParams(this);
    }
  }
}
