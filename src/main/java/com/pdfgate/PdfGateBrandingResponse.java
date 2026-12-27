package com.pdfgate;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Branding metadata returned by the PDFGate API.
 *
 * <p>A branding is a logo and an optional colour. An envelope with a branding shows
 * them in its signing emails, on its signing page and in its audit log.
 */
public final class PdfGateBrandingResponse {
  private String id;
  private String name;
  private boolean isDefault;
  private String logoUrl;
  private int logoWidth;
  private int logoHeight;
  private String primaryColor;
  private Map<String, Object> metadata;
  private Instant createdAt;
  private Instant updatedAt;

  /**
   * Creates an empty branding response for JSON deserialization.
   */
  public PdfGateBrandingResponse() {
  }

  /**
   * Returns the branding identifier.
   *
   * @return the branding identifier.
   */
  public String getId() {
    return id;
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
   * Returns whether this is the default branding of the account.
   *
   * <p>The default branding is used for every envelope created without a
   * {@code brandingId}.
   *
   * @return whether this is the default branding of the account.
   */
  public boolean isDefault() {
    return isDefault;
  }

  /**
   * Returns the public address of the logo.
   *
   * <p>The address of a replaced logo keeps working. Its ending follows the file
   * type, so it changes when a PNG is replaced with a JPG.
   *
   * @return the public address of the logo.
   */
  public String getLogoUrl() {
    return logoUrl;
  }

  /**
   * Returns the width of the logo in pixels.
   *
   * @return the width of the logo in pixels.
   */
  public int getLogoWidth() {
    return logoWidth;
  }

  /**
   * Returns the height of the logo in pixels.
   *
   * @return the height of the logo in pixels.
   */
  public int getLogoHeight() {
    return logoHeight;
  }

  /**
   * Returns the colour of the branding as a hex value such as {@code #0055d4}, if present.
   *
   * @return the colour of the branding, if present.
   */
  public Optional<String> getPrimaryColor() {
    return Optional.ofNullable(primaryColor);
  }

  /**
   * Returns metadata attached to the branding, if present.
   *
   * @return metadata attached to the branding, if present.
   */
  public Optional<Map<String, Object>> getMetadata() {
    return Optional.ofNullable(metadata);
  }

  /**
   * Returns when the branding was created.
   *
   * @return when the branding was created.
   */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns when the branding was last updated, if present.
   *
   * @return when the branding was last updated, if present.
   */
  public Optional<Instant> getUpdatedAt() {
    return Optional.ofNullable(updatedAt);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PdfGateBrandingResponse that = (PdfGateBrandingResponse) o;
    return Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && isDefault == that.isDefault
        && Objects.equals(logoUrl, that.logoUrl)
        && logoWidth == that.logoWidth
        && logoHeight == that.logoHeight
        && Objects.equals(primaryColor, that.primaryColor)
        && Objects.equals(metadata, that.metadata)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(updatedAt, that.updatedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, isDefault, logoUrl, logoWidth, logoHeight, primaryColor,
        metadata, createdAt, updatedAt);
  }
}
