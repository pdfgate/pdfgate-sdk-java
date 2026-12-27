package com.pdfgate;

import java.io.IOException;
import okhttp3.Response;

/**
 * Parses JSON responses into {@link PdfGateBrandingListResponse} instances.
 */
public class PdfGateBrandingListResponseParserCallback
    extends PdfGateResponseParserCallback<PdfGateBrandingListResponse> {

  /**
   * Creates a response parser callback for branding list payloads.
   *
   * @param callback callback invoked with parsed responses.
   */
  public PdfGateBrandingListResponseParserCallback(
      PdfGateCallback<PdfGateBrandingListResponse> callback) {
    this.callback = callback;
  }

  @Override
  public PdfGateBrandingListResponse parseResponse(Response response) throws IOException {
    return PdfGateResponseParser.parseBrandingList(response);
  }
}
