package com.pdfgate;

import java.util.List;
import java.util.Objects;

/**
 * Document of a signing template returned by the PDFGate API.
 */
public final class SigningTemplateDocumentResponse {
  private String documentId;
  private String name;
  private List<SigningTemplateRoleResponse> roles;

  /**
   * Creates an empty signing template document response for JSON deserialization.
   */
  public SigningTemplateDocumentResponse() {
  }

  /**
   * Returns the ID of the document in the signing template.
   *
   * <p>It is the ID to send as {@code documentId} when an envelope is created from
   * the template.
   *
   * @return the ID of the document in the signing template.
   */
  public String getDocumentId() {
    return documentId;
  }

  /**
   * Returns the document name.
   *
   * @return the document name.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the roles of the document.
   *
   * <p>Every role needs one recipient in an envelope created from the template.
   *
   * @return the roles of the document.
   */
  public List<SigningTemplateRoleResponse> getRoles() {
    return roles;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SigningTemplateDocumentResponse that = (SigningTemplateDocumentResponse) o;
    return Objects.equals(documentId, that.documentId)
        && Objects.equals(name, that.name)
        && Objects.equals(roles, that.roles);
  }

  @Override
  public int hashCode() {
    return Objects.hash(documentId, name, roles);
  }
}
