package com.pdfgate;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.net.URLConnection;
import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

/**
 * Builds OkHttp calls for PdfGate API requests.
 */
final class PdfGateCallBuilder {
  /**
   * JSON media type for body encoding.
   */
  private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

  /**
   * Serializer that keeps explicit JSON nulls, used where the API gives a null a meaning.
   */
  private static final Gson NULL_WRITING_GSON = new GsonBuilder().serializeNulls().create();

  /**
   * API key used to authenticate requests.
   */
  private final String apiKey;
  /**
   * Base OkHttp client used to create per-endpoint clients.
   */
  private final OkHttpClient httpClient;
  /**
   * SDK configuration for timeouts and domains.
   */
  private final PdfGateConfig config;
  /**
   * URL builder for API endpoints.
   */
  private final UrlBuilder urlBuilder;

  /**
   * Creates a new call builder for PdfGate requests.
   */
  PdfGateCallBuilder(String apiKey, OkHttpClient httpClient, PdfGateConfig config,
                     UrlBuilder urlBuilder) {
    this.apiKey = apiKey;
    this.httpClient = httpClient;
    this.config = config;
    this.urlBuilder = urlBuilder;
  }

  /**
   * Builds the call for generating a PDF.
   */
  Call buildGeneratePdfCall(GeneratePdfParams params) {
    validateGeneratePdfParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    String requestUrl = urlBuilder.generatePdf();
    Request request = new Request.Builder()
        .url(requestUrl)
        .header("Authorization", "Bearer " + apiKey)
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getGeneratePdfTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for flattening a PDF.
   */
  Call buildFlattenPdfCall(FlattenPdfParams params) {
    validateFlattenPdfParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);
    addFlattenPdfCommonFields(bodyBuilder, params.getPreSignedUrlExpiresIn(), params.getMetadata());

    String documentId = params.getDocumentId();
    if (!Strings.isBlank(documentId)) {
      bodyBuilder.addFormDataPart("documentId", documentId);
    }

    java.util.List<String> fieldNames = params.getFieldNames();
    if (fieldNames != null && !fieldNames.isEmpty()) {
      bodyBuilder.addFormDataPart("fieldNames", PdfGateJson.gson().toJson(fieldNames));
    }

    Request request = new Request.Builder()
        .url(urlBuilder.flattenPdf())
        .header("Authorization", "Bearer " + apiKey)
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getFlattenPdfTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for adding form fields to a PDF.
   */
  Call buildAddFormFieldsCall(AddFormFieldsParams params) {
    validateAddFormFieldsParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.addFormFields())
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getFlattenPdfTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting a stored document.
   */
  Call buildDeleteDocumentCall(DeleteDocumentParams params) {
    validateDeleteDocumentParams(params);
    Request request = authorizedRequestFor(urlBuilder.getDocument(params.getDocumentId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating a webhook.
   */
  Call buildCreateWebhookCall(CreateWebhookParams params) {
    validateCreateWebhookParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.webhook())
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving a webhook.
   */
  Call buildGetWebhookCall(GetWebhookParams params) {
    validateGetWebhookParams(params);
    Request request = authorizedRequestFor(urlBuilder.webhook(params.getId()))
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting a webhook.
   */
  Call buildDeleteWebhookCall(DeleteWebhookParams params) {
    validateDeleteWebhookParams(params);
    Request request = authorizedRequestFor(urlBuilder.webhook(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for watermarking a PDF.
   */
  Call buildWatermarkPdfCall(WatermarkPdfParams params) {
    validateWatermarkPdfParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);
    addWatermarkPdfCommonFields(
        bodyBuilder,
        params.getType(),
        params.getText(),
        params.getFont(),
        params.getFontSize(),
        params.getFontColor(),
        params.getOpacity(),
        params.getXPosition(),
        params.getYPosition(),
        params.getImageWidth(),
        params.getImageHeight(),
        params.getRotate(),
        params.getPreSignedUrlExpiresIn(),
        params.getMetadata()
    );

    String documentId = params.getDocumentId();
    if (!Strings.isBlank(documentId)) {
      bodyBuilder.addFormDataPart("documentId", documentId);
    }

    if (params.getType() == WatermarkPdfParams.WatermarkType.IMAGE) {
      FileParam watermark = params.getWatermark();
      if (watermark != null) {
        MediaType mediaType = resolveFileMediaType(watermark);
        bodyBuilder.addFormDataPart(
            "watermark",
            watermark.getName(),
            RequestBody.create(watermark.getData(), mediaType)
        );
      }
    }

    FileParam fontFile = params.getFontFile();
    if (fontFile != null) {
      MediaType fontMediaType = resolveFileMediaType(fontFile);
      bodyBuilder.addFormDataPart(
          "fontFile",
          fontFile.getName(),
          RequestBody.create(fontFile.getData(), fontMediaType)
      );
    }

    Request request = new Request.Builder()
        .url(urlBuilder.watermarkPdf())
        .header("Authorization", "Bearer " + apiKey)
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for protecting a PDF.
   */
  Call buildProtectPdfCall(ProtectPdfParams params) {
    validateProtectPdfParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);
    addProtectPdfCommonFields(
        bodyBuilder,
        params.getAlgorithm(),
        params.getUserPassword(),
        params.getOwnerPassword(),
        params.getDisablePrint(),
        params.getDisableCopy(),
        params.getDisableEditing(),
        params.getEncryptMetadata(),
        params.getPreSignedUrlExpiresIn(),
        params.getMetadata()
    );

    String documentId = params.getDocumentId();
    if (!Strings.isBlank(documentId)) {
      bodyBuilder.addFormDataPart("documentId", documentId);
    }

    Request request = new Request.Builder()
        .url(urlBuilder.protectPdf())
        .header("Authorization", "Bearer " + apiKey)
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getProtectPdfTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for compressing a PDF.
   */
  Call buildCompressPdfCall(CompressPdfParams params) {
    validateCompressPdfParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);
    addCompressPdfCommonFields(
        bodyBuilder,
        params.getLinearize(),
        params.getPreSignedUrlExpiresIn(),
        params.getMetadata()
    );

    String documentId = params.getDocumentId();
    if (!Strings.isBlank(documentId)) {
      bodyBuilder.addFormDataPart("documentId", documentId);
    }

    Request request = new Request.Builder()
        .url(urlBuilder.compressPdf())
        .header("Authorization", "Bearer " + apiKey)
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getCompressPdfTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating an envelope.
   */
  Call buildCreateEnvelopeCall(CreateEnvelopeParams params) {
    validateCreateEnvelopeParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    if (params.isNoBranding()) {
      jsonBody = createEnvelopeJsonWithNoBranding(params);
    }
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.createEnvelope())
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for sending an envelope.
   */
  Call buildSendEnvelopeCall(SendEnvelopeParams params) {
    validateSendEnvelopeParams(params);
    RequestBody body = RequestBody.create(new byte[0], null);
    Request request = authorizedRequestFor(urlBuilder.sendEnvelope(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for voiding an envelope.
   */
  Call buildVoidEnvelopeCall(VoidEnvelopeParams params) {
    validateVoidEnvelopeParams(params);
    String jsonBody = Strings.isBlank(params.getReason())
        ? "{}"
        : PdfGateJson.gson().toJson(
            java.util.Collections.singletonMap("reason", params.getReason()));
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.voidEnvelope(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting an envelope.
   */
  Call buildDeleteEnvelopeCall(DeleteEnvelopeParams params) {
    validateDeleteEnvelopeParams(params);
    Request request = authorizedRequestFor(urlBuilder.deleteEnvelope(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating an embedded signing link.
   */
  Call buildCreateEmbedLinkCall(CreateEmbedLinkParams params) {
    validateCreateEmbedLinkParams(params);
    CreateEmbedLinkJsonPayload payload = new CreateEmbedLinkJsonPayload(
        params.getDocumentId(),
        params.getRecipientId(),
        params.getReturnUrl()
    );
    String jsonBody = PdfGateJson.gson().toJson(payload);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.createEmbedLink(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for changing a recipient of an envelope.
   */
  Call buildChangeEnvelopeRecipientCall(ChangeEnvelopeRecipientParams params) {
    validateChangeEnvelopeRecipientParams(params);
    ChangeEnvelopeRecipientJsonPayload payload = new ChangeEnvelopeRecipientJsonPayload(
        params.getRecipientId(),
        params.getDocumentIds(),
        params.getNewRecipientId()
    );
    String jsonBody = PdfGateJson.gson().toJson(payload);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.changeEnvelopeRecipient(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating a branding.
   */
  Call buildCreateBrandingCall(CreateBrandingParams params) {
    validateCreateBrandingParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);
    addBrandingFields(bodyBuilder, params.getName(), params.getPrimaryColor(),
        params.getIsDefault(), params.getMetadata(), params.getLogo());
    Request request = authorizedRequestFor(urlBuilder.branding())
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for listing the brandings of the account.
   */
  Call buildListBrandingsCall() {
    Request request = authorizedRequestFor(urlBuilder.brandings())
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving a branding.
   */
  Call buildGetBrandingCall(GetBrandingParams params) {
    validateGetBrandingParams(params);
    Request request = authorizedRequestFor(urlBuilder.branding(params.getId()))
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for updating a branding. The body is JSON, or multipart when a
   * new logo is given. An empty colour is sent as it is in both, it removes the colour.
   */
  Call buildUpdateBrandingCall(UpdateBrandingParams params) {
    validateUpdateBrandingParams(params);
    RequestBody body;
    if (params.getLogo() != null) {
      MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
          .setType(MultipartBody.FORM);
      addBrandingFields(bodyBuilder, params.getName(), params.getPrimaryColor(),
          params.getIsDefault(), params.getMetadata(), params.getLogo());
      body = bodyBuilder.build();
    } else {
      UpdateBrandingJsonPayload payload = new UpdateBrandingJsonPayload(
          params.getName(),
          params.getPrimaryColor(),
          params.getIsDefault(),
          params.getMetadata()
      );
      body = RequestBody.create(PdfGateJson.gson().toJson(payload), JSON_MEDIA_TYPE);
    }
    Request request = authorizedRequestFor(urlBuilder.branding(params.getId()))
        .patch(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting a branding.
   */
  Call buildDeleteBrandingCall(DeleteBrandingParams params) {
    validateDeleteBrandingParams(params);
    Request request = authorizedRequestFor(urlBuilder.branding(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating a signing template.
   */
  Call buildCreateSigningTemplateCall(CreateSigningTemplateParams params) {
    validateCreateSigningTemplateParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.signingTemplate())
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for listing the signing templates of the account. The page and
   * the limit are sent as query parameters only when they are set.
   */
  Call buildListSigningTemplatesCall(ListSigningTemplatesParams params) {
    String requestUrl = urlBuilder.signingTemplates();
    HttpUrl url = HttpUrl.parse(requestUrl);
    if (url == null) {
      throw new IllegalArgumentException("Failed to build signing templates URL.");
    }
    HttpUrl.Builder requestUrlBuilder = url.newBuilder();
    if (params != null && params.getPage() != null) {
      requestUrlBuilder.addQueryParameter("page", params.getPage().toString());
    }
    if (params != null && params.getLimit() != null) {
      requestUrlBuilder.addQueryParameter("limit", params.getLimit().toString());
    }
    Request request = new Request.Builder()
        .url(requestUrlBuilder.build())
        .header("Authorization", "Bearer " + apiKey)
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving a signing template.
   */
  Call buildGetSigningTemplateCall(GetSigningTemplateParams params) {
    validateGetSigningTemplateParams(params);
    Request request = authorizedRequestFor(urlBuilder.signingTemplate(params.getId()))
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for updating a signing template. Only the values that are set
   * are sent, and the id goes in the path, not in the body.
   */
  Call buildUpdateSigningTemplateCall(UpdateSigningTemplateParams params) {
    validateUpdateSigningTemplateParams(params);
    UpdateSigningTemplateJsonPayload payload = new UpdateSigningTemplateJsonPayload(
        params.getName(),
        params.getMetadata(),
        params.getDocuments()
    );
    String jsonBody = PdfGateJson.gson().toJson(payload);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.signingTemplate(params.getId()))
        .patch(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting a signing template.
   */
  Call buildDeleteSigningTemplateCall(DeleteSigningTemplateParams params) {
    validateDeleteSigningTemplateParams(params);
    Request request = authorizedRequestFor(urlBuilder.signingTemplate(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating an envelope from a signing template. The id goes in
   * the path, not in the body.
   */
  Call buildCreateSigningTemplateEnvelopeCall(CreateSigningTemplateEnvelopeParams params) {
    validateCreateSigningTemplateEnvelopeParams(params);
    CreateSigningTemplateEnvelopeJsonPayload payload =
        new CreateSigningTemplateEnvelopeJsonPayload(
            params.getDocuments(),
            params.getRequesterName(),
            params.getMetadata(),
            params.getExpiresInDays(),
            params.getBrandingId(),
            params.getRequestSubject(),
            params.getRequestNote(),
            params.getViewers()
        );
    String jsonBody = PdfGateJson.gson().toJson(payload);
    if (params.isNoBranding()) {
      jsonBody = createSigningTemplateEnvelopeJsonWithNoBranding(payload);
    }
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.signingTemplateEnvelope(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for creating a stored recipient.
   */
  Call buildCreateRecipientCall(CreateRecipientParams params) {
    validateCreateRecipientParams(params);
    String jsonBody = PdfGateJson.gson().toJson(params);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.recipient())
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for listing stored recipients by email.
   */
  Call buildListRecipientsCall(ListRecipientsParams params) {
    validateListRecipientsParams(params);
    String requestUrl = urlBuilder.recipients();
    HttpUrl url = HttpUrl.parse(requestUrl);
    if (url == null) {
      throw new IllegalArgumentException("Failed to build recipients URL.");
    }
    Request request = new Request.Builder()
        .url(url.newBuilder().addQueryParameter("email", params.getEmail()).build())
        .header("Authorization", "Bearer " + apiKey)
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving a stored recipient.
   */
  Call buildGetRecipientCall(GetRecipientParams params) {
    validateGetRecipientParams(params);
    Request request = authorizedRequestFor(urlBuilder.recipient(params.getId()))
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for updating a stored recipient.
   */
  Call buildUpdateRecipientCall(UpdateRecipientParams params) {
    validateUpdateRecipientParams(params);
    UpdateRecipientJsonPayload payload = new UpdateRecipientJsonPayload(
        params.getName(),
        params.getMetadata()
    );
    String jsonBody = PdfGateJson.gson().toJson(payload);
    RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
    Request request = authorizedRequestFor(urlBuilder.recipient(params.getId()))
        .patch(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for deleting a stored recipient.
   */
  Call buildDeleteRecipientCall(DeleteRecipientParams params) {
    validateDeleteRecipientParams(params);
    Request request = authorizedRequestFor(urlBuilder.recipient(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for requesting a stored signature from a recipient.
   */
  Call buildRequestRecipientSignatureCall(RequestRecipientSignatureParams params) {
    validateRequestRecipientSignatureParams(params);
    RequestBody body = RequestBody.create(new byte[0], null);
    Request request = authorizedRequestFor(urlBuilder.requestRecipientSignature(params.getId()))
        .post(body)
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for removing the stored signature of a recipient.
   */
  Call buildRemoveRecipientSignatureCall(RemoveRecipientSignatureParams params) {
    validateRemoveRecipientSignatureParams(params);
    Request request = authorizedRequestFor(urlBuilder.recipientSignature(params.getId()))
        .delete()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving an envelope.
   */
  Call buildGetEnvelopeCall(GetEnvelopeParams params) {
    validateGetEnvelopeParams(params);
    Request request = authorizedRequestFor(urlBuilder.getEnvelope(params.getId()))
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for extracting form data from a PDF.
   */
  Call buildExtractPdfFormDataCall(ExtractPdfFormDataParams params) {
    validateExtractPdfFormDataParams(params);
    MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
        .setType(MultipartBody.FORM);

    String documentId = params.getDocumentId();
    if (!Strings.isBlank(documentId)) {
      bodyBuilder.addFormDataPart("documentId", documentId);
    }

    Request request = new Request.Builder()
        .url(urlBuilder.extractPdfFormData())
        .header("Authorization", "Bearer " + apiKey)
        .post(bodyBuilder.build())
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for retrieving a document's metadata.
   */
  Call buildGetDocumentCall(GetDocumentParams params) {
    validateGetDocumentParams(params);
    String requestUrl = urlBuilder.getDocument(params.getDocumentId());
    HttpUrl url = HttpUrl.parse(requestUrl);
    if (url == null) {
      throw new IllegalArgumentException("Failed to build document URL.");
    }
    HttpUrl.Builder requestUrlBuilder = url.newBuilder();
    if (params.getPreSignedUrlExpiresIn() != null) {
      requestUrlBuilder.addQueryParameter("preSignedUrlExpiresIn",
          params.getPreSignedUrlExpiresIn().toString());
    }
    Request request = new Request.Builder()
        .url(requestUrlBuilder.build())
        .header("Authorization", "Bearer " + apiKey)
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Returns a request builder with the Authorization header set.
   *
   * @param url full request URL.
   * @return a request builder with authentication configured.
   */
  private Request.Builder authorizedRequestFor(String url) {
    return new Request.Builder()
        .url(url)
        .header("Authorization", "Bearer " + apiKey);
  }

  /**
   * Builds the call for retrieving a document's file.
   */
  Call buildGetFileCall(GetFileParams params) {
    validateGetFileParams(params);
    String requestUrl = urlBuilder.getFile(params.getDocumentId());
    Request request = authorizedRequestFor(requestUrl)
        .get()
        .build();

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Builds the call for uploading a PDF file or URL.
   */
  Call buildUploadFileCall(UploadFileParams params) {
    validateUploadFileParams(params);
    FileParam file = params.getFile();
    Request request;
    if (file != null) {
      MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
          .setType(MultipartBody.FORM);
      addCommonFields(bodyBuilder, params.getPreSignedUrlExpiresIn(),
          params.getMetadata());

      MediaType mediaType = resolveFileMediaType(file);
      bodyBuilder.addFormDataPart(
          "file",
          file.getName(),
          RequestBody.create(file.getData(), mediaType)
      );

      request = authorizedRequestFor(urlBuilder.uploadFile())
          .post(bodyBuilder.build())
          .build();
    } else {
      UploadFileJsonPayload payload = new UploadFileJsonPayload(
          params.getUrl(),
          params.getMetadata(),
          params.getPreSignedUrlExpiresIn()
      );
      String jsonBody = PdfGateJson.gson().toJson(payload);
      RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);
      request = authorizedRequestFor(urlBuilder.uploadFile())
          .post(body)
          .build();
    }

    OkHttpClient client = clientWithTimeout(config.getDefaultTimeout());

    return client.newCall(request);
  }

  /**
   * Validates generate PDF request parameters.
   */
  private void validateGeneratePdfParams(GeneratePdfParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    String html = params.getHtml();
    String url = params.getUrl();
    if (Strings.isBlank(html) && Strings.isBlank(url)) {
      throw new IllegalArgumentException(
          "Either the 'html' or 'url' parameters must be provided to generate a PDF."
      );
    }
  }

  /**
   * Adds shared multipart fields for flatten PDF requests.
   */
  private void addFlattenPdfCommonFields(
      MultipartBody.Builder bodyBuilder,
      Long preSignedUrlExpiresIn,
      Object metadata
  ) {
    bodyBuilder.addFormDataPart("jsonResponse", Boolean.TRUE.toString());
    addCommonFields(bodyBuilder, preSignedUrlExpiresIn, metadata);
  }

  /**
   * Adds shared multipart fields for watermark PDF requests.
   */
  private void addWatermarkPdfCommonFields(
      MultipartBody.Builder bodyBuilder,
      WatermarkPdfParams.WatermarkType type,
      String text,
      String font,
      Integer fontSize,
      String fontColor,
      Double opacity,
      Integer xPosition,
      Integer yPosition,
      Integer imageWidth,
      Integer imageHeight,
      Double rotate,
      Long preSignedUrlExpiresIn,
      Object metadata
  ) {
    if (type != null) {
      bodyBuilder.addFormDataPart("type", type.toString());
    }
    if (text != null) {
      bodyBuilder.addFormDataPart("text", text);
    }
    if (font != null) {
      bodyBuilder.addFormDataPart("font", font);
    }
    if (fontSize != null) {
      bodyBuilder.addFormDataPart("fontSize", fontSize.toString());
    }
    if (fontColor != null) {
      bodyBuilder.addFormDataPart("fontColor", fontColor);
    }
    if (opacity != null) {
      bodyBuilder.addFormDataPart("opacity", opacity.toString());
    }
    if (xPosition != null) {
      bodyBuilder.addFormDataPart("xPosition", xPosition.toString());
    }
    if (yPosition != null) {
      bodyBuilder.addFormDataPart("yPosition", yPosition.toString());
    }
    if (imageWidth != null) {
      bodyBuilder.addFormDataPart("imageWidth", imageWidth.toString());
    }
    if (imageHeight != null) {
      bodyBuilder.addFormDataPart("imageHeight", imageHeight.toString());
    }
    if (rotate != null) {
      bodyBuilder.addFormDataPart("rotate", rotate.toString());
    }
    bodyBuilder.addFormDataPart("jsonResponse", Boolean.TRUE.toString());
    addCommonFields(bodyBuilder, preSignedUrlExpiresIn, metadata);
  }

  /**
   * Adds shared multipart fields for protect PDF requests.
   */
  private void addProtectPdfCommonFields(
      MultipartBody.Builder bodyBuilder,
      ProtectPdfParams.EncryptionAlgorithm algorithm,
      String userPassword,
      String ownerPassword,
      Boolean disablePrint,
      Boolean disableCopy,
      Boolean disableEditing,
      Boolean encryptMetadata,
      Long preSignedUrlExpiresIn,
      Object metadata
  ) {
    if (algorithm != null) {
      bodyBuilder.addFormDataPart("algorithm", algorithm.toString());
    }
    if (userPassword != null) {
      bodyBuilder.addFormDataPart("userPassword", userPassword);
    }
    if (ownerPassword != null) {
      bodyBuilder.addFormDataPart("ownerPassword", ownerPassword);
    }
    if (disablePrint != null) {
      bodyBuilder.addFormDataPart("disablePrint", disablePrint.toString());
    }
    if (disableCopy != null) {
      bodyBuilder.addFormDataPart("disableCopy", disableCopy.toString());
    }
    if (disableEditing != null) {
      bodyBuilder.addFormDataPart("disableEditing", disableEditing.toString());
    }
    if (encryptMetadata != null) {
      bodyBuilder.addFormDataPart("encryptMetadata", encryptMetadata.toString());
    }
    bodyBuilder.addFormDataPart("jsonResponse", Boolean.TRUE.toString());
    addCommonFields(bodyBuilder, preSignedUrlExpiresIn, metadata);
  }

  /**
   * Adds shared multipart fields for compress PDF requests.
   */
  private void addCompressPdfCommonFields(
      MultipartBody.Builder bodyBuilder,
      Boolean linearize,
      Long preSignedUrlExpiresIn,
      Object metadata
  ) {
    if (linearize != null) {
      bodyBuilder.addFormDataPart("linearize", linearize.toString());
    }
    bodyBuilder.addFormDataPart("jsonResponse", Boolean.TRUE.toString());
    addCommonFields(bodyBuilder, preSignedUrlExpiresIn, metadata);
  }

  /**
   * Validates flatten PDF request parameters.
   */
  private void validateFlattenPdfParams(FlattenPdfParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates watermark PDF request parameters.
   */
  private void validateWatermarkPdfParams(WatermarkPdfParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    if (params.getType() == null) {
      throw new IllegalArgumentException("type must be provided.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
    if (params.getType() == WatermarkPdfParams.WatermarkType.TEXT) {
      if (Strings.isBlank(params.getText())) {
        throw new IllegalArgumentException("text must be provided when type is text.");
      }
    }
    if (params.getType() == WatermarkPdfParams.WatermarkType.IMAGE) {
      FileParam watermark = params.getWatermark();
      if (watermark == null) {
        throw new IllegalArgumentException("watermark file must be provided when type is image.");
      }
      if (Strings.isBlank(watermark.getName())) {
        throw new IllegalArgumentException("watermark file name must be provided.");
      }
      if (watermark.getData() == null || watermark.getData().length == 0) {
        throw new IllegalArgumentException("watermark file data must be provided.");
      }
    }
  }

  /**
   * Validates protect PDF request parameters.
   */
  private void validateProtectPdfParams(ProtectPdfParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates compress PDF request parameters.
   */
  private void validateCompressPdfParams(CompressPdfParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates add form fields request parameters.
   */
  private void validateAddFormFieldsParams(AddFormFieldsParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (!params.isJsonResponse()) {
      throw new IllegalArgumentException("jsonResponse must be true.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates delete document request parameters.
   */
  private void validateDeleteDocumentParams(DeleteDocumentParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getDocumentId())) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates create webhook request parameters.
   */
  private void validateCreateWebhookParams(CreateWebhookParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getUrl())) {
      throw new IllegalArgumentException("url must be provided.");
    }
    if (params.getEventTypes() == null || params.getEventTypes().isEmpty()) {
      throw new IllegalArgumentException("eventTypes must be provided.");
    }
  }

  /**
   * Validates get webhook request parameters.
   */
  private void validateGetWebhookParams(GetWebhookParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates delete webhook request parameters.
   */
  private void validateDeleteWebhookParams(DeleteWebhookParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates extract PDF form data request parameters.
   */
  private void validateExtractPdfFormDataParams(ExtractPdfFormDataParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates create envelope request parameters.
   */
  private void validateCreateEnvelopeParams(CreateEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
  }

  /**
   * Validates send envelope request parameters.
   */
  private void validateSendEnvelopeParams(SendEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates void envelope request parameters.
   */
  private void validateVoidEnvelopeParams(VoidEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates delete envelope request parameters.
   */
  private void validateDeleteEnvelopeParams(DeleteEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates create embed link request parameters.
   */
  private void validateCreateEmbedLinkParams(CreateEmbedLinkParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
    if (Strings.isBlank(params.getDocumentId())) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
    if (Strings.isBlank(params.getRecipientId())) {
      throw new IllegalArgumentException("recipientId must be provided.");
    }
    if (Strings.isBlank(params.getReturnUrl())) {
      throw new IllegalArgumentException("returnUrl must be provided.");
    }
  }

  /**
   * Validates change envelope recipient request parameters.
   */
  private void validateChangeEnvelopeRecipientParams(ChangeEnvelopeRecipientParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
    if (Strings.isBlank(params.getRecipientId())) {
      throw new IllegalArgumentException("recipientId must be provided.");
    }
    if (Strings.isBlank(params.getNewRecipientId())) {
      throw new IllegalArgumentException("newRecipientId must be provided.");
    }
  }

  /**
   * Validates create recipient request parameters.
   */
  private void validateCreateRecipientParams(CreateRecipientParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getEmail())) {
      throw new IllegalArgumentException("email must be provided.");
    }
  }

  /**
   * Validates list recipients request parameters.
   */
  private void validateListRecipientsParams(ListRecipientsParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getEmail())) {
      throw new IllegalArgumentException("email must be provided.");
    }
  }

  /**
   * Validates get recipient request parameters.
   */
  private void validateGetRecipientParams(GetRecipientParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates update recipient request parameters.
   */
  private void validateUpdateRecipientParams(UpdateRecipientParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates delete recipient request parameters.
   */
  private void validateDeleteRecipientParams(DeleteRecipientParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates request recipient signature parameters.
   */
  private void validateRequestRecipientSignatureParams(RequestRecipientSignatureParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates remove recipient signature parameters.
   */
  private void validateRemoveRecipientSignatureParams(RemoveRecipientSignatureParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates get envelope request parameters.
   */
  private void validateGetEnvelopeParams(GetEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates get document request parameters.
   */
  private void validateGetDocumentParams(GetDocumentParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates get file request parameters.
   */
  private void validateGetFileParams(GetFileParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    String documentId = params.getDocumentId();
    if (Strings.isBlank(documentId)) {
      throw new IllegalArgumentException("documentId must be provided.");
    }
  }

  /**
   * Validates upload file request parameters.
   */
  private void validateUploadFileParams(UploadFileParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    FileParam file = params.getFile();
    String url = params.getUrl();
    if (file == null && Strings.isBlank(url)) {
      throw new IllegalArgumentException("Either the 'file' or 'url' parameters must be provided.");
    }
    if (file != null) {
      if (Strings.isBlank(file.getName())) {
        throw new IllegalArgumentException("file name must be provided.");
      }
      if (file.getData() == null || file.getData().length == 0) {
        throw new IllegalArgumentException("file data must be provided.");
      }
    }
  }

  /**
   * Validates create branding request parameters.
   */
  private void validateCreateBrandingParams(CreateBrandingParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getName())) {
      throw new IllegalArgumentException("name must be provided.");
    }
    if (params.getLogo() == null) {
      throw new IllegalArgumentException("logo must be provided.");
    }
    validateBrandingLogo(params.getLogo());
  }

  /**
   * Validates get branding request parameters.
   */
  private void validateGetBrandingParams(GetBrandingParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates update branding request parameters.
   */
  private void validateUpdateBrandingParams(UpdateBrandingParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
    if (params.getLogo() != null) {
      validateBrandingLogo(params.getLogo());
    }
  }

  /**
   * Validates delete branding request parameters.
   */
  private void validateDeleteBrandingParams(DeleteBrandingParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates the logo file of a branding request.
   */
  private void validateBrandingLogo(FileParam logo) {
    if (Strings.isBlank(logo.getName())) {
      throw new IllegalArgumentException("logo name must be provided.");
    }
    if (logo.getData() == null || logo.getData().length == 0) {
      throw new IllegalArgumentException("logo data must be provided.");
    }
  }

  /**
   * Adds the fields of a branding request to a multipart body. Values that are not
   * set are left out; an empty colour is sent as an empty value.
   */
  private void addBrandingFields(MultipartBody.Builder bodyBuilder, String name,
                                 String primaryColor, Boolean isDefault, Object metadata,
                                 FileParam logo) {
    if (name != null) {
      bodyBuilder.addFormDataPart("name", name);
    }
    if (primaryColor != null) {
      bodyBuilder.addFormDataPart("primaryColor", primaryColor);
    }
    if (isDefault != null) {
      bodyBuilder.addFormDataPart("isDefault", isDefault.toString());
    }
    if (metadata != null) {
      String metadataValue = metadata instanceof String
          ? (String) metadata
          : PdfGateJson.gson().toJson(metadata);
      bodyBuilder.addFormDataPart("metadata", metadataValue);
    }
    bodyBuilder.addFormDataPart(
        "logo",
        logo.getName(),
        RequestBody.create(logo.getData(), resolveFileMediaType(logo))
    );
  }

  /**
   * Builds the create envelope body with an explicit {@code "brandingId": null},
   * which the API reads as "use no branding". The default serializer leaves nulls out.
   */
  private String createEnvelopeJsonWithNoBranding(CreateEnvelopeParams params) {
    JsonObject json = PdfGateJson.gson().toJsonTree(params).getAsJsonObject();
    json.add("brandingId", JsonNull.INSTANCE);
    return NULL_WRITING_GSON.toJson(json);
  }

  /**
   * Validates create signing template request parameters.
   */
  private void validateCreateSigningTemplateParams(CreateSigningTemplateParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getName())) {
      throw new IllegalArgumentException("name must be provided.");
    }
    if (params.getDocuments() == null || params.getDocuments().isEmpty()) {
      throw new IllegalArgumentException("documents must be provided.");
    }
  }

  /**
   * Validates get signing template request parameters.
   */
  private void validateGetSigningTemplateParams(GetSigningTemplateParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates update signing template request parameters.
   */
  private void validateUpdateSigningTemplateParams(UpdateSigningTemplateParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates delete signing template request parameters.
   */
  private void validateDeleteSigningTemplateParams(DeleteSigningTemplateParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Validates create signing template envelope request parameters.
   */
  private void validateCreateSigningTemplateEnvelopeParams(
      CreateSigningTemplateEnvelopeParams params) {
    if (params == null) {
      throw new IllegalArgumentException("params must be provided.");
    }
    if (Strings.isBlank(params.getId())) {
      throw new IllegalArgumentException("id must be provided.");
    }
  }

  /**
   * Builds the create signing template envelope body with an explicit
   * {@code "brandingId": null}, which the API reads as "use no branding". The default
   * serializer leaves nulls out.
   */
  private String createSigningTemplateEnvelopeJsonWithNoBranding(
      CreateSigningTemplateEnvelopeJsonPayload payload) {
    JsonObject json = PdfGateJson.gson().toJsonTree(payload).getAsJsonObject();
    json.add("brandingId", JsonNull.INSTANCE);
    return NULL_WRITING_GSON.toJson(json);
  }

  private void addCommonFields(MultipartBody.Builder bodyBuilder, Long preSignedUrlExpiresIn,
                               Object metadata) {
    if (preSignedUrlExpiresIn != null) {
      bodyBuilder.addFormDataPart("preSignedUrlExpiresIn", preSignedUrlExpiresIn.toString());
    }
    if (metadata != null) {
      String metadataValue = metadata instanceof String
          ? (String) metadata
          : PdfGateJson.gson().toJson(metadata);
      bodyBuilder.addFormDataPart("metadata", metadataValue);
    }
  }

  private static final class CreateEmbedLinkJsonPayload {
    private final String documentId;
    private final String recipientId;
    private final String returnUrl;

    private CreateEmbedLinkJsonPayload(String documentId, String recipientId, String returnUrl) {
      this.documentId = documentId;
      this.recipientId = recipientId;
      this.returnUrl = returnUrl;
    }
  }

  private static final class ChangeEnvelopeRecipientJsonPayload {
    private final String recipientId;
    private final java.util.List<String> documentIds;
    private final String newRecipientId;

    private ChangeEnvelopeRecipientJsonPayload(
        String recipientId, java.util.List<String> documentIds, String newRecipientId) {
      this.recipientId = recipientId;
      this.documentIds = documentIds;
      this.newRecipientId = newRecipientId;
    }
  }

  private static final class UpdateRecipientJsonPayload {
    private final String name;
    private final Object metadata;

    private UpdateRecipientJsonPayload(String name, Object metadata) {
      this.name = name;
      this.metadata = metadata;
    }
  }

  private static final class UpdateBrandingJsonPayload {
    private final String name;
    private final String primaryColor;
    private final Boolean isDefault;
    private final Object metadata;

    private UpdateBrandingJsonPayload(String name, String primaryColor, Boolean isDefault,
                                      Object metadata) {
      this.name = name;
      this.primaryColor = primaryColor;
      this.isDefault = isDefault;
      this.metadata = metadata;
    }
  }

  private static final class UpdateSigningTemplateJsonPayload {
    private final String name;
    private final Object metadata;
    private final java.util.List<SigningTemplateDocument> documents;

    private UpdateSigningTemplateJsonPayload(String name, Object metadata,
                                             java.util.List<SigningTemplateDocument> documents) {
      this.name = name;
      this.metadata = metadata;
      this.documents = documents;
    }
  }

  private static final class CreateSigningTemplateEnvelopeJsonPayload {
    private final java.util.List<SigningTemplateEnvelopeDocument> documents;
    private final String requesterName;
    private final Object metadata;
    private final Integer expiresInDays;
    private final String brandingId;
    private final String requestSubject;
    private final String requestNote;
    private final java.util.List<EnvelopeViewer> viewers;

    private CreateSigningTemplateEnvelopeJsonPayload(
        java.util.List<SigningTemplateEnvelopeDocument> documents, String requesterName,
        Object metadata, Integer expiresInDays, String brandingId, String requestSubject,
        String requestNote, java.util.List<EnvelopeViewer> viewers) {
      this.documents = documents;
      this.requesterName = requesterName;
      this.metadata = metadata;
      this.expiresInDays = expiresInDays;
      this.brandingId = brandingId;
      this.requestSubject = requestSubject;
      this.requestNote = requestNote;
      this.viewers = viewers;
    }
  }

  private static final class UploadFileJsonPayload {
    private final String url;
    private final Object metadata;
    private final Long preSignedUrlExpiresIn;

    private UploadFileJsonPayload(String url, Object metadata, Long preSignedUrlExpiresIn) {
      this.url = url;
      this.metadata = metadata;
      this.preSignedUrlExpiresIn = preSignedUrlExpiresIn;
    }
  }

  /**
   * Creates a client where the same timeout applies to every phase of the request lifecycle.
   *
   * <p>Connect timeout covers establishing the TCP/TLS connection, write timeout covers sending
   * the request body, read timeout covers receiving the response body, and call timeout caps the
   * total end-to-end request duration.
   */
  private OkHttpClient clientWithTimeout(java.time.Duration timeout) {
    return httpClient.newBuilder()
        .connectTimeout(timeout)
        .callTimeout(timeout)
        .readTimeout(timeout)
        .writeTimeout(timeout)
        .build();
  }

  /**
   * Resolves a file's media type for multipart uploads.
   */
  private MediaType resolveFileMediaType(FileParam file) {
    String mimeType = file.getType();
    if (Strings.isBlank(mimeType)) {
      mimeType = URLConnection.guessContentTypeFromName(file.getName());
    }
    if (Strings.isBlank(mimeType)) {
      mimeType = "application/octet-stream";
    }
    return MediaType.get(mimeType);
  }
}
