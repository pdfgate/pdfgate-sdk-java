package com.pdfgate;

import java.util.List;
import java.util.Objects;

/**
 * List of the brandings of the account returned by the PDFGate API, newest first.
 */
public final class PdfGateBrandingListResponse {
  private List<PdfGateBrandingResponse> brandings;

  /**
   * Creates an empty branding list response for JSON deserialization.
   */
  public PdfGateBrandingListResponse() {
  }

  /**
   * Returns the brandings of the account, newest first.
   *
   * @return the brandings of the account, newest first.
   */
  public List<PdfGateBrandingResponse> getBrandings() {
    return brandings;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PdfGateBrandingListResponse that = (PdfGateBrandingListResponse) o;
    return Objects.equals(brandings, that.brandings);
  }

  @Override
  public int hashCode() {
    return Objects.hash(brandings);
  }
}
