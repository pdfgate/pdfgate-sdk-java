package com.pdfgate;

import java.io.IOException;
import okhttp3.Response;

/**
 * Parses JSON responses into {@link PdfGateSigningTemplate} instances.
 */
public class PdfGateSigningTemplateResponseParserCallback
    extends PdfGateResponseParserCallback<PdfGateSigningTemplate> {

  /**
   * Creates a response parser callback for signing template payloads.
   *
   * @param callback callback invoked with parsed responses.
   */
  public PdfGateSigningTemplateResponseParserCallback(
      PdfGateCallback<PdfGateSigningTemplate> callback) {
    this.callback = callback;
  }

  @Override
  public PdfGateSigningTemplate parseResponse(Response response) throws IOException {
    return PdfGateResponseParser.parseSigningTemplate(response);
  }
}
