package com.pdfgate;

import java.util.Objects;
import java.util.Optional;

/**
 * One choice of a select or radio field of a signing template.
 */
public final class SigningTemplateFieldOptionResponse {
  private String label;
  private Object value;
  private Integer page;
  private String buttonValue;

  /**
   * Creates an empty field option response for JSON deserialization.
   */
  public SigningTemplateFieldOptionResponse() {
  }

  /**
   * Returns the label of the choice.
   *
   * @return the label of the choice.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Returns the value of the choice, if present.
   *
   * @return the value of the choice, if present.
   */
  public Optional<Object> getValue() {
    return Optional.ofNullable(value);
  }

  /**
   * Returns the page of a radio button, starting from 1, if present.
   *
   * @return the page of a radio button, if present.
   */
  public Optional<Integer> getPage() {
    return Optional.ofNullable(page);
  }

  /**
   * Returns the button value of a radio button, if present.
   *
   * @return the button value of a radio button, if present.
   */
  public Optional<String> getButtonValue() {
    return Optional.ofNullable(buttonValue);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SigningTemplateFieldOptionResponse that = (SigningTemplateFieldOptionResponse) o;
    return Objects.equals(label, that.label)
        && Objects.equals(value, that.value)
        && Objects.equals(page, that.page)
        && Objects.equals(buttonValue, that.buttonValue);
  }

  @Override
  public int hashCode() {
    return Objects.hash(label, value, page, buttonValue);
  }
}
