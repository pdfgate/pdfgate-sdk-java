package com.pdfgate;

import com.google.gson.annotations.SerializedName;

/**
 * Events that a webhook can subscribe to.
 */
public enum WebhookEventType {
  /**
   * An envelope was sent to its recipients.
   */
  @SerializedName("envelope.sent")
  ENVELOPE_SENT,
  /**
   * An envelope was completed by all recipients.
   */
  @SerializedName("envelope.completed")
  ENVELOPE_COMPLETED,
  /**
   * An envelope expired before completion.
   */
  @SerializedName("envelope.expired")
  ENVELOPE_EXPIRED,
  /**
   * An envelope was voided (cancelled) by the sender.
   */
  @SerializedName("envelope.voided")
  ENVELOPE_VOIDED,
  /**
   * An envelope was permanently deleted by the sender.
   */
  @SerializedName("envelope.deleted")
  ENVELOPE_DELETED,
  /**
   * A recipient signed a document within an envelope.
   */
  @SerializedName("envelope.recipient.signed")
  ENVELOPE_RECIPIENT_SIGNED,
  /**
   * It became a recipient's turn to sign on a document with a signing order.
   *
   * <p>The flat payload contains {@code sourceDocumentId}, {@code recipientId}, and
   * {@code activatedAt}. Fires for every recipient, including those activated when
   * the envelope is sent.
   */
  @SerializedName("envelope.recipient.activated")
  ENVELOPE_RECIPIENT_ACTIVATED,
  /**
   * A recipient who had not signed was replaced with another recipient on a document.
   *
   * <p>The event data contains {@code sourceDocumentId}, {@code newRecipientId}, and
   * {@code previousRecipientId}. Fires once for each changed document.
   */
  @SerializedName("envelope.recipient.changed")
  ENVELOPE_RECIPIENT_CHANGED,
  /**
   * A document within an envelope was completed.
   */
  @SerializedName("envelope.document.completed")
  ENVELOPE_DOCUMENT_COMPLETED,
  /**
   * A recipient completed the enrolment of a stored signature (automatic signing).
   */
  @SerializedName("recipient.signature.enrolled")
  RECIPIENT_SIGNATURE_ENROLLED,
  /**
   * An active stored signature was removed from a recipient (automatic signing).
   */
  @SerializedName("recipient.signature.revoked")
  RECIPIENT_SIGNATURE_REVOKED
}
