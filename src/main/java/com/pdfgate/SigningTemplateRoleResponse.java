package com.pdfgate;

import java.util.List;
import java.util.Objects;

/**
 * Role of a signing template document, with the fields its recipient fills in.
 */
public final class SigningTemplateRoleResponse {
  private String name;
  private List<SigningTemplateFieldResponse> fields;

  /**
   * Creates an empty role response for JSON deserialization.
   */
  public SigningTemplateRoleResponse() {
  }

  /**
   * Returns the name of the role.
   *
   * <p>It is the {@code role} to send for the recipient who takes this place.
   *
   * @return the name of the role.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the fields the recipient of the role fills in.
   *
   * @return the fields the recipient of the role fills in.
   */
  public List<SigningTemplateFieldResponse> getFields() {
    return fields;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SigningTemplateRoleResponse that = (SigningTemplateRoleResponse) o;
    return Objects.equals(name, that.name)
        && Objects.equals(fields, that.fields);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, fields);
  }
}
