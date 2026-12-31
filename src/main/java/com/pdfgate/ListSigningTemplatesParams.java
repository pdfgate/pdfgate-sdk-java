package com.pdfgate;

/**
 * Parameters for listing the signing templates of the account.
 *
 * <p>Both values are optional.
 */
public final class ListSigningTemplatesParams {
  /**
   * Optional page to return, starting from 1.
   */
  private final Integer page;

  /**
   * Optional number of signing templates per page, from 1 to 100.
   */
  private final Integer limit;

  private ListSigningTemplatesParams(Builder builder) {
    this.page = builder.page;
    this.limit = builder.limit;
  }

  /**
   * Creates a new builder for list signing templates parameters.
   *
   * @return the builder for list signing templates parameters.
   */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Returns the page to return, if present.
   *
   * @return the page to return, if present.
   */
  public Integer getPage() {
    return page;
  }

  /**
   * Returns the number of signing templates per page, if present.
   *
   * @return the number of signing templates per page, if present.
   */
  public Integer getLimit() {
    return limit;
  }

  /**
   * Builder for {@link ListSigningTemplatesParams}.
   */
  public static final class Builder {
    /**
     * Optional page to return, starting from 1.
     */
    private Integer page;

    /**
     * Optional number of signing templates per page, from 1 to 100.
     */
    private Integer limit;

    /**
     * Creates a builder for list signing templates parameters.
     */
    public Builder() {
    }

    /**
     * Sets the page to return, starting from 1. Defaults to 1.
     *
     * @param page the page to return.
     * @return this builder.
     */
    public Builder page(Integer page) {
      this.page = page;
      return this;
    }

    /**
     * Sets the number of signing templates per page, from 1 to 100. Defaults to 20.
     *
     * @param limit the number of signing templates per page.
     * @return this builder.
     */
    public Builder limit(Integer limit) {
      this.limit = limit;
      return this;
    }

    /**
     * Builds the list signing templates parameters.
     *
     * @return the list signing templates parameters.
     */
    public ListSigningTemplatesParams build() {
      return new ListSigningTemplatesParams(this);
    }
  }
}
