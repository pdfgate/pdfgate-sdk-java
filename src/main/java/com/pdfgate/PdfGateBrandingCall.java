package com.pdfgate;

import okhttp3.Call;
import org.jetbrains.annotations.NotNull;

/**
 * Marker class for calls that require a {@link PdfGateBrandingResponse} response.
 *
 * <p>Use it as a normal {@link Call}.
 */
final class PdfGateBrandingCall extends PdfGateCall implements CallBranding {
  PdfGateBrandingCall(Call delegate) {
    super(delegate);
  }

  @NotNull
  @Override
  public Call clone() {
    return new PdfGateBrandingCall(cloneDelegate());
  }
}
