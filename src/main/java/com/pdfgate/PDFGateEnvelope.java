package com.pdfgate;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Envelope metadata returned by JSON responses from the PDFGate API.
 */
public final class PDFGateEnvelope {
  private String id;
  private EnvelopeStatus status;
  private List<EnvelopeDocumentResponse> documents;
  private Instant createdAt;
  private Instant expiresAt;
  private Instant completedAt;
  private Instant expiredAt;
  private Instant voidedAt;
  private String voidReason;
  private Map<String, Object> metadata;
  private String brandingId;
  private String requestSubject;
  private String requestNote;
  private List<EnvelopeViewerResponse> viewers;
  private EnvelopeTemplateResponse template;

  /**
   * Creates an empty envelope instance for JSON deserialization.
   */
  public PDFGateEnvelope() {
  }

  /**
   * Returns the envelope identifier.
   *
   * @return the envelope identifier.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the envelope status.
   *
   * @return the envelope status.
   */
  public EnvelopeStatus getStatus() {
    return status;
  }

  /**
   * Returns the document entries included in the envelope.
   *
   * @return the document entries included in the envelope.
   */
  public List<EnvelopeDocumentResponse> getDocuments() {
    return documents;
  }

  /**
   * Returns when the envelope was created.
   *
   * @return when the envelope was created.
   */
  public Instant getCreatedAt() {
    return createdAt;
  }

  /**
   * Returns when the envelope was completed, if present.
   *
   * @return when the envelope was completed, if present.
   */
  public Optional<Instant> getCompletedAt() {
    return Optional.ofNullable(completedAt);
  }

  /**
   * Returns when the envelope expired, if present.
   *
   * @return when the envelope expired, if present.
   */
  public Optional<Instant> getExpiredAt() {
    return Optional.ofNullable(expiredAt);
  }

  /**
   * Returns when the envelope will expire if it is not completed, if present.
   *
   * @return when the envelope will expire, if present.
   */
  public Optional<Instant> getExpiresAt() {
    return Optional.ofNullable(expiresAt);
  }

  /**
   * Returns when the envelope was voided, if present.
   *
   * @return when the envelope was voided, if present.
   */
  public Optional<Instant> getVoidedAt() {
    return Optional.ofNullable(voidedAt);
  }

  /**
   * Returns the reason provided when the envelope was voided, if present.
   *
   * @return the void reason, if present.
   */
  public Optional<String> getVoidReason() {
    return Optional.ofNullable(voidReason);
  }

  /**
   * Returns metadata attached to the envelope, if present.
   *
   * @return metadata attached to the envelope, if present.
   */
  public Optional<Map<String, Object>> getMetadata() {
    return Optional.ofNullable(metadata);
  }

  /**
   * Returns the id of the branding of the envelope, if present.
   *
   * @return the id of the branding of the envelope, if present.
   */
  public Optional<String> getBrandingId() {
    return Optional.ofNullable(brandingId);
  }

  /**
   * Returns the subject of the signature request email set on the envelope, if
   * present.
   *
   * @return the subject of the signature request email, if present.
   */
  public Optional<String> getRequestSubject() {
    return Optional.ofNullable(requestSubject);
  }

  /**
   * Returns the message of the signature request email set on the envelope, if
   * present.
   *
   * @return the message of the signature request email, if present.
   */
  public Optional<String> getRequestNote() {
    return Optional.ofNullable(requestNote);
  }

  /**
   * Returns the viewers of the envelope, if present.
   *
   * @return the viewers of the envelope, if present.
   */
  public Optional<List<EnvelopeViewerResponse>> getViewers() {
    return Optional.ofNullable(viewers);
  }

  /**
   * Returns the signing template the envelope was created from, if present.
   *
   * <p>Present only on envelopes created from a signing template. It holds the ID of
   * the template and the version it had when the envelope was created.
   *
   * @return the signing template the envelope was created from, if present.
   */
  public Optional<EnvelopeTemplateResponse> getTemplate() {
    return Optional.ofNullable(template);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PDFGateEnvelope that = (PDFGateEnvelope) o;
    return Objects.equals(id, that.id)
        && status == that.status
        && Objects.equals(documents, that.documents)
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(expiresAt, that.expiresAt)
        && Objects.equals(completedAt, that.completedAt)
        && Objects.equals(expiredAt, that.expiredAt)
        && Objects.equals(voidedAt, that.voidedAt)
        && Objects.equals(voidReason, that.voidReason)
        && Objects.equals(metadata, that.metadata)
        && Objects.equals(brandingId, that.brandingId)
        && Objects.equals(requestSubject, that.requestSubject)
        && Objects.equals(requestNote, that.requestNote)
        && Objects.equals(viewers, that.viewers)
        && Objects.equals(template, that.template);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, status, documents, createdAt, expiresAt, completedAt, expiredAt,
        voidedAt, voidReason, metadata, brandingId, requestSubject, requestNote, viewers,
        template);
  }
}
