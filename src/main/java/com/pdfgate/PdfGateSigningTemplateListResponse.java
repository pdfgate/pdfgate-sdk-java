package com.pdfgate;

import java.util.List;
import java.util.Objects;

/**
 * One page of the signing templates of the account returned by the PDFGate API,
 * newest first.
 */
public final class PdfGateSigningTemplateListResponse {
  private List<PdfGateSigningTemplate> signingTemplates;
  private SigningTemplatePagination pagination;

  /**
   * Creates an empty signing template list response for JSON deserialization.
   */
  public PdfGateSigningTemplateListResponse() {
  }

  /**
   * Returns the signing templates of the page, newest first.
   *
   * @return the signing templates of the page, newest first.
   */
  public List<PdfGateSigningTemplate> getSigningTemplates() {
    return signingTemplates;
  }

  /**
   * Returns the pagination of the list.
   *
   * @return the pagination of the list.
   */
  public SigningTemplatePagination getPagination() {
    return pagination;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PdfGateSigningTemplateListResponse that = (PdfGateSigningTemplateListResponse) o;
    return Objects.equals(signingTemplates, that.signingTemplates)
        && Objects.equals(pagination, that.pagination);
  }

  @Override
  public int hashCode() {
    return Objects.hash(signingTemplates, pagination);
  }
}
