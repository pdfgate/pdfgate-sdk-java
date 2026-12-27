package com.pdfgate;

import okhttp3.Call;
import org.jetbrains.annotations.NotNull;

/**
 * Marker class for calls that require a {@link PdfGateBrandingListResponse} response.
 *
 * <p>Use it as a normal {@link Call}.
 */
final class PdfGateBrandingListCall extends PdfGateCall implements CallBrandingList {
  PdfGateBrandingListCall(Call delegate) {
    super(delegate);
  }

  @NotNull
  @Override
  public Call clone() {
    return new PdfGateBrandingListCall(cloneDelegate());
  }
}
