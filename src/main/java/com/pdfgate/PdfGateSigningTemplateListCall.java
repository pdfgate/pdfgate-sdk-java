package com.pdfgate;

import okhttp3.Call;
import org.jetbrains.annotations.NotNull;

/**
 * Marker class for calls that require a {@link PdfGateSigningTemplateListResponse} response.
 *
 * <p>Use it as a normal {@link Call}.
 */
final class PdfGateSigningTemplateListCall extends PdfGateCall
    implements CallSigningTemplateList {
  PdfGateSigningTemplateListCall(Call delegate) {
    super(delegate);
  }

  @NotNull
  @Override
  public Call clone() {
    return new PdfGateSigningTemplateListCall(cloneDelegate());
  }
}
