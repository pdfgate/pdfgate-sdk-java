package com.pdfgate;

import java.util.List;

/**
 * Parameters for changing a recipient of an envelope.
 */
public final class ChangeEnvelopeRecipientParams {
  /**
   * Envelope id to change the recipient on.
   */
  private final String id;

  /**
   * Id of the recipient to replace.
   */
  private final String recipientId;

  /**
   * Optional source document ids to change the recipient on.
   */
  private final List<String> documentIds;

  /**
   * Id of the recipient who takes the place.
   */
  private final String newRecipientId;

  private ChangeEnvelopeRecipientParams(Builder builder) {
    this.id = builder.id;
    this.recipientId = builder.recipientId;
    this.documentIds = builder.documentIds;
    this.newRecipientId = builder.newRecipientId;
  }

  /**
   * Creates a new builder for change envelope recipient parameters.
   *
   * @return the builder for change envelope recipient parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the envelope id to change the recipient on.
   *
   * @return the envelope id to change the recipient on.
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the id of the recipient to replace.
   *
   * @return the id of the recipient to replace.
   */
  public String getRecipientId() {
    return recipientId;
  }

  /**
   * Returns the source document ids to change the recipient on, if present.
   *
   * @return the source document ids to change the recipient on, if present.
   */
  public List<String> getDocumentIds() {
    return documentIds;
  }

  /**
   * Returns the id of the recipient who takes the place.
   *
   * @return the id of the recipient who takes the place.
   */
  public String getNewRecipientId() {
    return newRecipientId;
  }

  /**
   * Builder for {@link ChangeEnvelopeRecipientParams}.
   */
  public static final class Builder {
    /**
     * Envelope id to change the recipient on.
     */
    private String id;

    /**
     * Id of the recipient to replace.
     */
    private String recipientId;

    /**
     * Optional source document ids to change the recipient on.
     */
    private List<String> documentIds;

    /**
     * Id of the recipient who takes the place.
     */
    private String newRecipientId;

    /**
     * Creates a builder for change envelope recipient parameters.
     */
    public Builder() {
    }

    /**
     * Sets the envelope id to change the recipient on. The envelope must be in
     * {@code created} or {@code in_progress} status.
     *
     * @param id the envelope id to change the recipient on.
     * @return this builder.
     */
    public Builder id(String id) {
      this.id = id;
      return this;
    }

    /**
     * Sets the id of the recipient to replace, as returned in the envelope's recipients.
     *
     * @param recipientId the id of the recipient to replace.
     * @return this builder.
     */
    public Builder recipientId(String recipientId) {
      this.recipientId = recipientId;
      return this;
    }

    /**
     * Sets the {@code sourceDocumentId} of each envelope document to change the
     * recipient on. When unset, every document the recipient has not signed is changed.
     *
     * @param documentIds the source document ids to change the recipient on.
     * @return this builder.
     */
    public Builder documentIds(List<String> documentIds) {
      this.documentIds = documentIds;
      return this;
    }

    /**
     * Sets the id of the recipient who takes the place. Must be different from
     * {@code recipientId}.
     *
     * @param newRecipientId the id of the recipient who takes the place.
     * @return this builder.
     */
    public Builder newRecipientId(String newRecipientId) {
      this.newRecipientId = newRecipientId;
      return this;
    }

    /**
     * Builds the change envelope recipient parameters.
     *
     * @return the change envelope recipient parameters.
     */
    public ChangeEnvelopeRecipientParams build() {
      return new ChangeEnvelopeRecipientParams(this);
    }
  }
}
