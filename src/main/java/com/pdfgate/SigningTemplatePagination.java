package com.pdfgate;

import java.util.Objects;

/**
 * Pagination of a signing template list returned by the PDFGate API.
 */
public final class SigningTemplatePagination {
  private int page;
  private int limit;
  private int totalRecords;
  private int totalPages;

  /**
   * Creates an empty pagination instance for JSON deserialization.
   */
  public SigningTemplatePagination() {
  }

  /**
   * Returns the page that was returned, starting from 1.
   *
   * @return the page that was returned.
   */
  public int getPage() {
    return page;
  }

  /**
   * Returns the number of signing templates per page.
   *
   * @return the number of signing templates per page.
   */
  public int getLimit() {
    return limit;
  }

  /**
   * Returns the number of signing templates of the account.
   *
   * @return the number of signing templates of the account.
   */
  public int getTotalRecords() {
    return totalRecords;
  }

  /**
   * Returns the number of pages.
   *
   * @return the number of pages.
   */
  public int getTotalPages() {
    return totalPages;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SigningTemplatePagination that = (SigningTemplatePagination) o;
    return page == that.page
        && limit == that.limit
        && totalRecords == that.totalRecords
        && totalPages == that.totalPages;
  }

  @Override
  public int hashCode() {
    return Objects.hash(page, limit, totalRecords, totalPages);
  }
}
