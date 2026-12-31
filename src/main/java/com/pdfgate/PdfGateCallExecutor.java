package com.pdfgate;

import com.google.gson.JsonObject;
import java.io.IOException;
import okhttp3.Response;

/**
 * Executes PdfGate API calls and parses responses.
 */
final class PdfGateCallExecutor {
  private PdfGateCallExecutor() {
  }

  static byte[] execute(CallFile call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseBytes(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateDocument execute(CallJson call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseJson(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PDFGateEnvelope execute(CallEnvelope call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseEnvelope(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static JsonObject execute(CallJsonObject call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseJsonObject(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateWebhookResponse execute(CallWebhook call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseWebhook(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateEmbedLinkResponse execute(CallEmbedLink call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseEmbedLink(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateRecipientResponse execute(CallRecipient call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseRecipient(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateRecipientListResponse execute(CallRecipientList call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseRecipientList(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateBrandingResponse execute(CallBranding call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseBranding(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateBrandingListResponse execute(CallBrandingList call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseBrandingList(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateSigningTemplate execute(CallSigningTemplate call) throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseSigningTemplate(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static PdfGateSigningTemplateListResponse execute(CallSigningTemplateList call)
      throws PdfGateException {
    try (Response response = call.execute()) {
      return PdfGateResponseParser.parseSigningTemplateList(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }

  static void execute(CallVoid call) throws PdfGateException {
    try (Response response = call.execute()) {
      PdfGateResponseParser.ensureSuccess(response);
    } catch (PdfGateException e) {
      throw e;
    } catch (IOException e) {
      throw PdfGateException.fromException(e);
    }
  }
}
