package com.pdfgate;

import java.io.IOException;
import okhttp3.Response;

/**
 * Parses JSON responses into {@link PdfGateBrandingResponse} instances.
 */
public class PdfGateBrandingResponseParserCallback
    extends PdfGateResponseParserCallback<PdfGateBrandingResponse> {

  /**
   * Creates a response parser callback for branding payloads.
   *
   * @param callback callback invoked with parsed responses.
   */
  public PdfGateBrandingResponseParserCallback(
      PdfGateCallback<PdfGateBrandingResponse> callback) {
    this.callback = callback;
  }

  @Override
  public PdfGateBrandingResponse parseResponse(Response response) throws IOException {
    return PdfGateResponseParser.parseBranding(response);
  }
}
