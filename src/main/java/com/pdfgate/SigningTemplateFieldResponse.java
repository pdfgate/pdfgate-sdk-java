package com.pdfgate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Field of a signing template returned by the PDFGate API.
 *
 * <p>Everything after {@code required} is present only when it is set on the field.
 */
public final class SigningTemplateFieldResponse {
  private String name;
  private DocumentFieldType type;
  private boolean required;
  private Integer page;
  private String description;
  private String format;
  private Integer maxLength;
  private Boolean disabled;
  private Boolean autoFill;
  private Boolean checked;
  private Object value;
  private List<SigningTemplateFieldOptionResponse> options;

  /**
   * Creates an empty field response for JSON deserialization.
   */
  public SigningTemplateFieldResponse() {
  }

  /**
   * Returns the field name.
   *
   * @return the field name.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the field type.
   *
   * @return the field type.
   */
  public DocumentFieldType getType() {
    return type;
  }

  /**
   * Returns whether the recipient must fill in the field.
   *
   * @return whether the recipient must fill in the field.
   */
  public boolean isRequired() {
    return required;
  }

  /**
   * Returns the page of the document the field is on, starting from 1, if present.
   *
   * @return the page of the document the field is on, if present.
   */
  public Optional<Integer> getPage() {
    return Optional.ofNullable(page);
  }

  /**
   * Returns the description of the field, if present.
   *
   * @return the description of the field, if present.
   */
  public Optional<String> getDescription() {
    return Optional.ofNullable(description);
  }

  /**
   * Returns the date and time format of a date, time or datetime field, if present.
   *
   * @return the date and time format of the field, if present.
   */
  public Optional<String> getFormat() {
    return Optional.ofNullable(format);
  }

  /**
   * Returns the maximum length of the value, if present.
   *
   * @return the maximum length of the value, if present.
   */
  public Optional<Integer> getMaxLength() {
    return Optional.ofNullable(maxLength);
  }

  /**
   * Returns whether the field is read-only for the recipient, if present.
   *
   * @return whether the field is read-only for the recipient, if present.
   */
  public Optional<Boolean> getDisabled() {
    return Optional.ofNullable(disabled);
  }

  /**
   * Returns whether a datetime field is filled in with the date and time of signing,
   * if present.
   *
   * @return whether the field is filled in at signing, if present.
   */
  public Optional<Boolean> getAutoFill() {
    return Optional.ofNullable(autoFill);
  }

  /**
   * Returns whether the field is checked, if present.
   *
   * @return whether the field is checked, if present.
   */
  public Optional<Boolean> getChecked() {
    return Optional.ofNullable(checked);
  }

  /**
   * Returns the value the field starts with, if present.
   *
   * @return the value the field starts with, if present.
   */
  public Optional<Object> getValue() {
    return Optional.ofNullable(value);
  }

  /**
   * Returns the choices of a select or radio field, if present.
   *
   * @return the choices of a select or radio field, if present.
   */
  public Optional<List<SigningTemplateFieldOptionResponse>> getOptions() {
    return Optional.ofNullable(options);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SigningTemplateFieldResponse that = (SigningTemplateFieldResponse) o;
    return Objects.equals(name, that.name)
        && type == that.type
        && required == that.required
        && Objects.equals(page, that.page)
        && Objects.equals(description, that.description)
        && Objects.equals(format, that.format)
        && Objects.equals(maxLength, that.maxLength)
        && Objects.equals(disabled, that.disabled)
        && Objects.equals(autoFill, that.autoFill)
        && Objects.equals(checked, that.checked)
        && Objects.equals(value, that.value)
        && Objects.equals(options, that.options);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, type, required, page, description, format, maxLength, disabled,
        autoFill, checked, value, options);
  }
}
