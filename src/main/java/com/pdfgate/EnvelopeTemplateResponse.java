package com.pdfgate;

import java.util.Objects;

/**
 * Signing template an envelope was created from, returned by the PDFGate API.
 */
public final class EnvelopeTemplateResponse {
  private String id;
  private int version;

  /**
   * Creates an empty envelope template instance for JSON deserialization.
   */
  public EnvelopeTemplateResponse() {
  }

  /**
   * Returns the ID of the signing template.
   *
   * @return the ID of the signing template.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the version of the signing template when the envelope was created.
   *
   * @return the version of the signing template when the envelope was created.
   */
  public int getVersion() {
    return version;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EnvelopeTemplateResponse that = (EnvelopeTemplateResponse) o;
    return Objects.equals(id, that.id)
        && version == that.version;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, version);
  }
}
