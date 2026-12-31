package com.pdfgate;

import java.io.IOException;
import okhttp3.Response;

/**
 * Parses JSON responses into {@link PdfGateSigningTemplateListResponse} instances.
 */
public class PdfGateSigningTemplateListResponseParserCallback
    extends PdfGateResponseParserCallback<PdfGateSigningTemplateListResponse> {

  /**
   * Creates a response parser callback for signing template list payloads.
   *
   * @param callback callback invoked with parsed responses.
   */
  public PdfGateSigningTemplateListResponseParserCallback(
      PdfGateCallback<PdfGateSigningTemplateListResponse> callback) {
    this.callback = callback;
  }

  @Override
  public PdfGateSigningTemplateListResponse parseResponse(Response response)
      throws IOException {
    return PdfGateResponseParser.parseSigningTemplateList(response);
  }
}
