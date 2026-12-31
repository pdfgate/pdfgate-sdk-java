package com.pdfgate;

import okhttp3.Call;
import org.jetbrains.annotations.NotNull;

/**
 * Marker class for calls that require a {@link PdfGateSigningTemplate} response.
 *
 * <p>Use it as a normal {@link Call}.
 */
final class PdfGateSigningTemplateCall extends PdfGateCall implements CallSigningTemplate {
  PdfGateSigningTemplateCall(Call delegate) {
    super(delegate);
  }

  @NotNull
  @Override
  public Call clone() {
    return new PdfGateSigningTemplateCall(cloneDelegate());
  }
}
