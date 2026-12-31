package com.pdfgate;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Signing template metadata returned by the PDFGate API.
 *
 * <p>A signing template holds one or more documents with their fillable fields and
 * roles, and is sent for signing more than once. Each envelope created from it gets
 * its own copy of the documents.
 */
public final class PdfGateSigningTemplate {
  private String id;
  private String name;
  private Integer version;
  private List<SigningTemplateDocumentResponse> documents;
  private Map<String, Object> metadata;
  private Instant createdAt;
  private Instant updatedAt;

  /**
   * Creates an empty signing template instance for JSON deserialization.
   */
  public PdfGateSigningTemplate() {
  }

  /**
   * Returns the signing template identifier.
   *
   * @return the signing template identifier.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the signing template name.
   *
   * @return the signing template name.
   */
  public String getName() {
    return name;
  }

  /**
   * Returns the version of the template that the latest envelope was created from,
   * if present.
   *
   * <p>A template has no version until the first envelope is created from it.
   *
   * @return the version of the template, if present.
   */
  public Optional<Integer> getVersion() {
    return Optional.ofNullable(version);
  }

  /**
   * Returns the documents of the signing template, each with its roles and their
   * fields.
   *
   * @return the documents of the signing template.
   */
  public List<SigningTemplateDocumentResponse> getDocuments() {
    return documents;
  }

  /**
   * Returns metadata attached to the signing template, if present.
   *
   * @return metadata attached to the signing template, if present.
   */
  public Optional<Map<String, Object>> getMetadata() {
    return Optional.ofNullable(metadata);
  }

  /**
   * Returns when the signing template was created.
   *
   * @return when the signing template was created.
   */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns when the signing template was last updated, if present.
   *
   * @return when the signing template was last updated, if present.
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
    PdfGateSigningTemplate that = (PdfGateSigningTemplate) o;
    return Objects.equals(id, that.id)
        && Objects.equals(name, that.name)
        && Objects.equals(version, that.version)
        && Objects.equals(documents, that.documents)
        && Objects.equals(metadata, that.metadata)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(updatedAt, that.updatedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, version, documents, metadata, createdAt, updatedAt);
  }
}
