package com.pdfgate;

import java.util.List;

/**
 * Parameters for creating a signing envelope.
 */
public final class CreateEnvelopeParams {
  private final List<EnvelopeDocument> documents;
  private final String requesterName;
  private final Object metadata;
  private final Integer expiresInDays;
  private final String brandingId;
  private final transient boolean noBranding;
  private final String requestSubject;
  private final String requestNote;
  private final List<EnvelopeViewer> viewers;

  /**
   * Initializes create envelope parameters from the builder.
   *
   * @param builder builder with configured values.
   */
  private CreateEnvelopeParams(Builder builder) {
    this.documents = builder.documents;
    this.requesterName = builder.requesterName;
    this.metadata = builder.metadata;
    this.expiresInDays = builder.expiresInDays;
    this.brandingId = builder.brandingId;
    this.noBranding = builder.noBranding;
    this.requestSubject = builder.requestSubject;
    this.requestNote = builder.requestNote;
    this.viewers = builder.viewers;
  }

  /**
   * Creates a new builder for create envelope parameters.
   *
   * @return the builder for create envelope parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the envelope documents.
   *
   * @return the envelope documents.
   */
  public List<EnvelopeDocument> getDocuments() {
    return documents;
  }

  /**
   * Returns the requester name.
   *
   * @return the requester name.
   */
  public String getRequesterName() {
    return requesterName;
  }

  /**
   * Returns metadata attached to the envelope, if present.
   *
   * @return metadata attached to the envelope, if present.
   */
  public Object getMetadata() {
    return metadata;
  }

  /**
   * Returns days until the envelope and its signing links expire, if present.
   *
   * @return days until the envelope expires, if present.
   */
  public Integer getExpiresInDays() {
    return expiresInDays;
  }

  /**
   * Returns the id of the branding of the envelope, if present.
   *
   * @return the id of the branding of the envelope, if present.
   */
  public String getBrandingId() {
    return brandingId;
  }

  /**
   * Returns whether the envelope is created with no branding.
   *
   * @return whether the envelope is created with no branding.
   */
  public boolean isNoBranding() {
    return noBranding;
  }

  /**
   * Returns the subject of the signature request email, if present.
   *
   * @return the subject of the signature request email, if present.
   */
  public String getRequestSubject() {
    return requestSubject;
  }

  /**
   * Returns the message of the signature request email, if present.
   *
   * @return the message of the signature request email, if present.
   */
  public String getRequestNote() {
    return requestNote;
  }

  /**
   * Returns the viewers of the envelope, if present.
   *
   * @return the viewers of the envelope, if present.
   */
  public List<EnvelopeViewer> getViewers() {
    return viewers;
  }

  /**
   * Builder for {@link CreateEnvelopeParams}.
   */
  public static final class Builder {
    private List<EnvelopeDocument> documents;
    private String requesterName;
    private Object metadata;
    private Integer expiresInDays;
    private String brandingId;
    private boolean noBranding;
    private String requestSubject;
    private String requestNote;
    private List<EnvelopeViewer> viewers;

    private Builder() {
    }

    /**
     * Sets the envelope documents.
     *
     * @param documents envelope documents.
     * @return this builder.
     */
    public Builder documents(List<EnvelopeDocument> documents) {
      this.documents = documents;
      return this;
    }

    /**
     * Sets the requester name.
     *
     * @param requesterName requester name.
     * @return this builder.
     */
    public Builder requesterName(String requesterName) {
      this.requesterName = requesterName;
      return this;
    }

    /**
     * Sets metadata attached to the envelope.
     *
     * @param metadata metadata attached to the envelope.
     * @return this builder.
     */
    public Builder metadata(Object metadata) {
      this.metadata = metadata;
      return this;
    }

    /**
     * Sets how many days until the envelope and its signing links expire,
     * counted from creation (min 1, max 90). Defaults to the account's
     * envelope expiration setting when not set.
     *
     * @param expiresInDays days until the envelope expires.
     * @return this builder.
     */
    public Builder expiresInDays(Integer expiresInDays) {
      this.expiresInDays = expiresInDays;
      return this;
    }

    /**
     * Sets the id of the branding of the envelope. The envelope shows the logo and
     * the colour of the branding in its signing emails, on its signing page and in
     * its audit log. When not set, the default branding of the account is used, if
     * there is one. Use {@link #noBranding(boolean)} to create the envelope with no
     * branding.
     *
     * @param brandingId id of the branding of the envelope.
     * @return this builder.
     */
    public Builder brandingId(String brandingId) {
      this.brandingId = brandingId;
      return this;
    }

    /**
     * Sets whether the envelope is created with no branding, even when the account
     * has a default branding. When {@code true}, the request carries
     * {@code "brandingId": null} and a value set with {@link #brandingId(String)} is
     * ignored.
     *
     * @param noBranding whether the envelope is created with no branding.
     * @return this builder.
     */
    public Builder noBranding(boolean noBranding) {
      this.noBranding = noBranding;
      return this;
    }

    /**
     * Sets the subject of the signature request email for every recipient of the
     * envelope. One line of up to 200 characters. The placeholders
     * <code>{{documentName}}</code>, <code>{{recipientName}}</code> and
     * <code>{{requesterName}}</code> are filled in for each recipient. Any other
     * placeholder is refused. The reminder emails use the same subject with
     * {@code Reminder:} in front.
     *
     * @param requestSubject subject of the signature request email.
     * @return this builder.
     */
    public Builder requestSubject(String requestSubject) {
      this.requestSubject = requestSubject;
      return this;
    }

    /**
     * Sets the message of the signature request email for every recipient of the
     * envelope. Plain text of up to 2,000 characters, line breaks are kept. The
     * placeholders <code>{{documentName}}</code>, <code>{{recipientName}}</code> and
     * <code>{{requesterName}}</code> are filled in for each recipient. Any other
     * placeholder is refused. The reminder emails use the same message.
     *
     * @param requestNote message of the signature request email.
     * @return this builder.
     */
    public Builder requestNote(String requestNote) {
      this.requestNote = requestNote;
      return this;
    }

    /**
     * Sets the viewers of the envelope, up to 10 people who do not sign. Each viewer
     * gets an email when a document of the envelope is completed, with a link to the
     * signed documents and their audit logs. A viewer cannot be a recipient of the
     * envelope, and viewers cannot be changed after the envelope is created.
     *
     * @param viewers viewers of the envelope.
     * @return this builder.
     */
    public Builder viewers(List<EnvelopeViewer> viewers) {
      this.viewers = viewers;
      return this;
    }

    /**
     * Builds the create envelope parameters.
     *
     * @return the create envelope parameters.
     */
    public CreateEnvelopeParams build() {
      return new CreateEnvelopeParams(this);
    }
  }
}
