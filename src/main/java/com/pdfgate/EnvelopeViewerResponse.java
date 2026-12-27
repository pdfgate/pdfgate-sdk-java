package com.pdfgate;

import java.util.Objects;
import java.util.Optional;

/**
 * Viewer of an envelope returned by the PDFGate API.
 */
public final class EnvelopeViewerResponse {
  private String email;
  private String name;
  private String previewLink;

  /**
   * Creates an empty envelope viewer instance for JSON deserialization.
   */
  public EnvelopeViewerResponse() {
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
   * Returns the link to the signed documents and their audit logs, if present.
   *
   * <p>Present once a document of the envelope is completed.
   *
   * @return the preview link, if present.
   */
  public Optional<String> getPreviewLink() {
    return Optional.ofNullable(previewLink);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EnvelopeViewerResponse that = (EnvelopeViewerResponse) o;
    return Objects.equals(email, that.email)
        && Objects.equals(name, that.name)
        && Objects.equals(previewLink, that.previewLink);
  }

  @Override
  public int hashCode() {
    return Objects.hash(email, name, previewLink);
  }
}
