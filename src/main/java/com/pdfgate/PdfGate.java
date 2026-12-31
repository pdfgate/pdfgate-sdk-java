package com.pdfgate;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import okhttp3.OkHttpClient;

/**
 * Client for the PDFGate HTTP API.
 *
 * <p>Provides synchronous and asynchronous helpers for each endpoint, plus call builders
 * for custom execution. Non-2xx responses are surfaced as {@link PdfGateException} with
 * status code and response body details.
 */
public final class PdfGate {
  /**
   * Builds OkHttp calls for PdfGate API requests.
   */
  private final PdfGateCallBuilder callBuilder;
  /**
   * Enqueues calls and adapts responses for async usage.
   */
  private final PdfGateEnqueuer enqueuer;

  /**
   * Creates a client with the default configuration.
   *
   * @param apiKey API key used for authentication.
   */
  public PdfGate(String apiKey) {
    this(apiKey, PdfGateConfig.defaultConfig());
  }

  /**
   * Creates a client with a custom configuration.
   *
   * @param apiKey API key used for authentication.
   * @param config configuration for API domains and timeouts.
   */
  public PdfGate(String apiKey, PdfGateConfig config) {
    if (Strings.isBlank(apiKey)) {
      throw new IllegalArgumentException("apiKey must be provided.");
    }
    if (config == null) {
      throw new IllegalArgumentException("config must be provided.");
    }
    UrlBuilder urlBuilder = new UrlBuilder(apiKey, config);
    OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(config.getDefaultTimeout())
        .build();
    this.callBuilder = new PdfGateCallBuilder(apiKey, httpClient, config, urlBuilder);
    this.enqueuer = new PdfGateEnqueuer();
  }

  /**
   * Generates a PDF from HTML or a URL and returns a JSON document response.
   *
   * @param params parameters for the generate PDF request.
   * @return the generated document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument generatePdf(GeneratePdfParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(generatePdfCall(params));
  }

  /**
   * Generates a PDF from HTML or a URL asynchronously and returns a JSON document response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the generate PDF request.
   * @return a future that completes with the generated document metadata.
   */
  public CompletableFuture<PdfGateDocument> generatePdfAsync(GeneratePdfParams params) {
    return enqueuer.enqueueAsFuture(generatePdfCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * @param params parameters for the generate PDF request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson generatePdfCall(GeneratePdfParams params) {
    return new PdfGateJsonCall(callBuilder.buildGeneratePdfCall(params));
  }

  /**
   * Flattens a PDF and returns a JSON document response.
   *
   * <p>This SDK currently supports flattening by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the flatten PDF request.
   * @return the flattened document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument flattenPdf(FlattenPdfParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(flattenPdfCall(params));
  }

  /**
   * Flattens a PDF asynchronously and returns a JSON document response.
   *
   * <p>This SDK currently supports flattening by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the flatten PDF request.
   * @return a future that completes with the flattened document metadata.
   */
  public CompletableFuture<PdfGateDocument> flattenPdfAsync(FlattenPdfParams params) {
    return enqueuer.enqueueAsFuture(flattenPdfCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * <p>This SDK currently supports flattening by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the flatten PDF request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson flattenPdfCall(FlattenPdfParams params) {
    return new PdfGateJsonCall(callBuilder.buildFlattenPdfCall(params));
  }

  /**
   * Protects a PDF and returns a JSON document response.
   *
   * <p>This SDK currently supports protecting by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the protect PDF request.
   * @return the protected document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument protectPdf(ProtectPdfParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(protectPdfCall(params));
  }

  /**
   * Protects a PDF asynchronously and returns a JSON document response.
   *
   * <p>This SDK currently supports protecting by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the protect PDF request.
   * @return a future that completes with the protected document metadata.
   */
  public CompletableFuture<PdfGateDocument> protectPdfAsync(ProtectPdfParams params) {
    return enqueuer.enqueueAsFuture(protectPdfCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * <p>This SDK currently supports protecting by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the protect PDF request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson protectPdfCall(ProtectPdfParams params) {
    return new PdfGateJsonCall(callBuilder.buildProtectPdfCall(params));
  }

  /**
   * Compresses a PDF and returns a JSON document response.
   *
   * <p>This SDK currently supports compressing by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the compress PDF request.
   * @return the compressed document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument compressPdf(CompressPdfParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(compressPdfCall(params));
  }

  /**
   * Compresses a PDF asynchronously and returns a JSON document response.
   *
   * <p>This SDK currently supports compressing by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the compress PDF request.
   * @return a future that completes with the compressed document metadata.
   */
  public CompletableFuture<PdfGateDocument> compressPdfAsync(CompressPdfParams params) {
    return enqueuer.enqueueAsFuture(compressPdfCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * <p>This SDK currently supports compressing by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the compress PDF request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson compressPdfCall(CompressPdfParams params) {
    return new PdfGateJsonCall(callBuilder.buildCompressPdfCall(params));
  }

  /**
   * Applies a watermark to a PDF and returns a JSON document response.
   *
   * <p>This SDK currently supports watermarking by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the watermark PDF request.
   * @return the watermarked document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument watermarkPdf(WatermarkPdfParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(watermarkPdfCall(params));
  }

  /**
   * Applies a watermark to a PDF asynchronously and returns a JSON document response.
   *
   * <p>This SDK currently supports watermarking by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the watermark PDF request.
   * @return a future that completes with the watermarked document metadata.
   */
  public CompletableFuture<PdfGateDocument> watermarkPdfAsync(WatermarkPdfParams params) {
    return enqueuer.enqueueAsFuture(watermarkPdfCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * <p>This SDK currently supports watermarking by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the watermark PDF request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson watermarkPdfCall(WatermarkPdfParams params) {
    return new PdfGateJsonCall(callBuilder.buildWatermarkPdfCall(params));
  }

  /**
   * Creates an envelope and returns the envelope metadata response.
   *
   * <p>Each recipient is given either as {@code email} and {@code name} or as the
   * {@code recipientId} of a stored recipient. Embedded recipients receive no email
   * and get their signing links via {@link #createEmbedLink(CreateEmbedLinkParams)}
   * after the envelope is sent.
   *
   * @param params parameters for the create envelope request.
   * @return the created envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope createEnvelope(CreateEnvelopeParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createEnvelopeCall(params));
  }

  /**
   * Creates an envelope asynchronously and returns the envelope metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create envelope request.
   * @return a future that completes with the created envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> createEnvelopeAsync(CreateEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(createEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the create envelope request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope createEnvelopeCall(CreateEnvelopeParams params) {
    return new PdfGateEnvelopeCall(callBuilder.buildCreateEnvelopeCall(params));
  }

  /**
   * Sends an envelope and returns the updated envelope metadata response.
   *
   * <p>Recipients added with {@code email} and {@code name} or with a {@code recipientId}
   * are emailed their signing links. Embedded recipients receive no email; create their
   * signing links via {@link #createEmbedLink(CreateEmbedLinkParams)} after sending.
   * On documents with a {@code signingOrder} only the first recipients are emailed;
   * later recipients are activated as earlier ones sign.
   *
   * @param params parameters for the send envelope request.
   * @return the updated envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope sendEnvelope(SendEnvelopeParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(sendEnvelopeCall(params));
  }

  /**
   * Sends an envelope asynchronously and returns the updated envelope metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the send envelope request.
   * @return a future that completes with the updated envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> sendEnvelopeAsync(SendEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(sendEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the send envelope request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope sendEnvelopeCall(SendEnvelopeParams params) {
    return new PdfGateEnvelopeCall(callBuilder.buildSendEnvelopeCall(params));
  }

  /**
   * Retrieves an envelope and returns the envelope metadata response.
   *
   * @param params parameters for the get envelope request.
   * @return the envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope getEnvelope(GetEnvelopeParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getEnvelopeCall(params));
  }

  /**
   * Retrieves an envelope asynchronously and returns the envelope metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get envelope request.
   * @return a future that completes with the envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> getEnvelopeAsync(GetEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(getEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the get envelope request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope getEnvelopeCall(GetEnvelopeParams params) {
    return new PdfGateEnvelopeCall(callBuilder.buildGetEnvelopeCall(params));
  }

  /**
   * Voids (cancels) an envelope and returns the updated envelope metadata response.
   *
   * <p>Voiding is only possible while the envelope is in {@code created} or
   * {@code in_progress} status. Recipients who have not signed yet are notified by
   * email and their signing links stop working; documents already signed by all
   * recipients are not affected. The optional reason is visible to recipients.
   * This action cannot be undone.
   *
   * @param params parameters for the void envelope request.
   * @return the updated envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope voidEnvelope(VoidEnvelopeParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(voidEnvelopeCall(params));
  }

  /**
   * Voids (cancels) an envelope asynchronously and returns the updated envelope
   * metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the void envelope request.
   * @return a future that completes with the updated envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> voidEnvelopeAsync(VoidEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(voidEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the void envelope request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope voidEnvelopeCall(VoidEnvelopeParams params) {
    return new PdfGateEnvelopeCall(callBuilder.buildVoidEnvelopeCall(params));
  }

  /**
   * Permanently deletes an envelope and the files it produced.
   *
   * <p>The signed documents and audit logs are removed from storage, recipient data
   * is anonymized, and recipients lose access. Source documents are not deleted.
   * Only envelopes in {@code draft}, {@code completed}, {@code expired}, or
   * {@code voided} status can be deleted; void an active envelope first. This
   * action cannot be undone.
   *
   * @param params parameters for the delete envelope request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteEnvelope(DeleteEnvelopeParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteEnvelopeCall(params));
  }

  /**
   * Permanently deletes an envelope asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete envelope request.
   * @return a future that completes when the envelope has been deleted.
   */
  public CompletableFuture<Void> deleteEnvelopeAsync(DeleteEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(deleteEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete envelope request.
   * @return a call that yields no content.
   */
  public CallVoid deleteEnvelopeCall(DeleteEnvelopeParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteEnvelopeCall(params));
  }

  /**
   * Creates an embedded signing link for an embedded recipient and returns the
   * embed link response.
   *
   * <p>The envelope must be in {@code in_progress} status. The link expires 10
   * minutes after creation, so create it when the signer is ready to sign — one
   * link per signing session. When the session ends, the iframe redirects to
   * {@code returnUrl} with {@code event} ({@code signing_complete}, {@code voided},
   * {@code expired}, or {@code not_found}), {@code envelopeId}, {@code documentId},
   * and {@code recipientId} appended as query parameters; existing query parameters
   * on {@code returnUrl} are preserved.
   *
   * <p>On documents with a {@code signingOrder} the link can only be created once it
   * is the recipient's turn — the API returns an error before that. The
   * {@code envelope.recipient.activated} webhook event signals that moment.
   *
   * @param params parameters for the create embed link request.
   * @return the embed link response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateEmbedLinkResponse createEmbedLink(CreateEmbedLinkParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createEmbedLinkCall(params));
  }

  /**
   * Creates an embedded signing link asynchronously and returns the embed link response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create embed link request.
   * @return a future that completes with the embed link response.
   */
  public CompletableFuture<PdfGateEmbedLinkResponse> createEmbedLinkAsync(
      CreateEmbedLinkParams params) {
    return enqueuer.enqueueAsFuture(createEmbedLinkCall(params));
  }

  /**
   * Builds a call that expects an embed link JSON response.
   *
   * @param params parameters for the create embed link request.
   * @return a call that yields a {@link PdfGateEmbedLinkResponse} response.
   */
  public CallEmbedLink createEmbedLinkCall(CreateEmbedLinkParams params) {
    return new PdfGateEmbedLinkCall(callBuilder.buildCreateEmbedLinkCall(params));
  }

  /**
   * Replaces an envelope recipient who has not signed with another recipient and
   * returns the updated envelope metadata response.
   *
   * <p>The envelope must be in {@code created} or {@code in_progress} status. A
   * recipient who has signed a document cannot be changed on that document. The new
   * recipient is an existing recipient and must be different from the one being
   * replaced, so create a new person with
   * {@link #createRecipient(CreateRecipientParams)} first. The new recipient keeps
   * the role, fields and signing order of the previous one. Without
   * {@code documentIds} the change applies to every document of the envelope that
   * the recipient has not signed. The change applies to all of the documents or to
   * none.
   *
   * <p>An embedded recipient stays embedded. Embed links created before the change
   * stop working, so always create a new one with
   * {@link #createEmbedLink(CreateEmbedLinkParams)} and the {@code recipientId} of
   * the new recipient. Each changed document triggers the
   * {@code envelope.recipient.changed} webhook event.
   *
   * @param params parameters for the change envelope recipient request.
   * @return the updated envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope changeEnvelopeRecipient(ChangeEnvelopeRecipientParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(changeEnvelopeRecipientCall(params));
  }

  /**
   * Replaces an envelope recipient who has not signed with another recipient
   * asynchronously and returns the updated envelope metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the change envelope recipient request.
   * @return a future that completes with the updated envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> changeEnvelopeRecipientAsync(
      ChangeEnvelopeRecipientParams params) {
    return enqueuer.enqueueAsFuture(changeEnvelopeRecipientCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the change envelope recipient request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope changeEnvelopeRecipientCall(ChangeEnvelopeRecipientParams params) {
    return new PdfGateEnvelopeCall(callBuilder.buildChangeEnvelopeRecipientCall(params));
  }

  /**
   * Creates a branding and returns the branding metadata response.
   *
   * <p>A branding is a logo and an optional colour. An envelope with a branding shows
   * them in its signing emails, on its signing page and in its audit log, in place of
   * the PDFGate logo and colours. The logo is a PNG or JPG of up to 200 KB, with a
   * width and a height of up to 2000 pixels each.
   *
   * @param params parameters for the create branding request.
   * @return the created branding metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateBrandingResponse createBranding(CreateBrandingParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createBrandingCall(params));
  }

  /**
   * Creates a branding asynchronously and returns the branding metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create branding request.
   * @return a future that completes with the created branding metadata.
   */
  public CompletableFuture<PdfGateBrandingResponse> createBrandingAsync(
      CreateBrandingParams params) {
    return enqueuer.enqueueAsFuture(createBrandingCall(params));
  }

  /**
   * Builds a call that expects a branding JSON response.
   *
   * @param params parameters for the create branding request.
   * @return a call that yields a {@link PdfGateBrandingResponse} response.
   */
  public CallBranding createBrandingCall(CreateBrandingParams params) {
    return new PdfGateBrandingCall(callBuilder.buildCreateBrandingCall(params));
  }

  /**
   * Lists the brandings of the account and returns the branding list response.
   *
   * <p>The brandings are returned newest first.
   *
   * @return the branding list response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateBrandingListResponse listBrandings()
      throws IOException {
    return PdfGateCallExecutor.execute(listBrandingsCall());
  }

  /**
   * Lists the brandings of the account asynchronously and returns the branding list
   * response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @return a future that completes with the branding list response.
   */
  public CompletableFuture<PdfGateBrandingListResponse> listBrandingsAsync() {
    return enqueuer.enqueueAsFuture(listBrandingsCall());
  }

  /**
   * Builds a call that expects a branding list JSON response.
   *
   * @return a call that yields a {@link PdfGateBrandingListResponse} response.
   */
  public CallBrandingList listBrandingsCall() {
    return new PdfGateBrandingListCall(callBuilder.buildListBrandingsCall());
  }

  /**
   * Retrieves a branding and returns the branding metadata response.
   *
   * @param params parameters for the get branding request.
   * @return the branding metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateBrandingResponse getBranding(GetBrandingParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getBrandingCall(params));
  }

  /**
   * Retrieves a branding asynchronously and returns the branding metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get branding request.
   * @return a future that completes with the branding metadata.
   */
  public CompletableFuture<PdfGateBrandingResponse> getBrandingAsync(GetBrandingParams params) {
    return enqueuer.enqueueAsFuture(getBrandingCall(params));
  }

  /**
   * Builds a call that expects a branding JSON response.
   *
   * @param params parameters for the get branding request.
   * @return a call that yields a {@link PdfGateBrandingResponse} response.
   */
  public CallBranding getBrandingCall(GetBrandingParams params) {
    return new PdfGateBrandingCall(callBuilder.buildGetBrandingCall(params));
  }

  /**
   * Updates a branding and returns the updated branding metadata response.
   *
   * <p>Only the values that are set change. An empty string as the colour removes the
   * colour. The request is sent as JSON, or as multipart when a new logo is set. A
   * change to a branding applies to every envelope that uses it, including envelopes
   * that were already sent. The address of a replaced logo keeps working. The ending
   * of {@code logoUrl} follows the file type, so it changes when a PNG is replaced
   * with a JPG. The new image can take up to 10 minutes to appear.
   *
   * @param params parameters for the update branding request.
   * @return the updated branding metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateBrandingResponse updateBranding(UpdateBrandingParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(updateBrandingCall(params));
  }

  /**
   * Updates a branding asynchronously and returns the updated branding metadata
   * response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the update branding request.
   * @return a future that completes with the updated branding metadata.
   */
  public CompletableFuture<PdfGateBrandingResponse> updateBrandingAsync(
      UpdateBrandingParams params) {
    return enqueuer.enqueueAsFuture(updateBrandingCall(params));
  }

  /**
   * Builds a call that expects a branding JSON response.
   *
   * @param params parameters for the update branding request.
   * @return a call that yields a {@link PdfGateBrandingResponse} response.
   */
  public CallBranding updateBrandingCall(UpdateBrandingParams params) {
    return new PdfGateBrandingCall(callBuilder.buildUpdateBrandingCall(params));
  }

  /**
   * Deletes a branding.
   *
   * <p>Envelopes that use the branding show the PDFGate logo and colours again.
   *
   * @param params parameters for the delete branding request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteBranding(DeleteBrandingParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteBrandingCall(params));
  }

  /**
   * Deletes a branding asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete branding request.
   * @return a future that completes when the branding has been deleted.
   */
  public CompletableFuture<Void> deleteBrandingAsync(DeleteBrandingParams params) {
    return enqueuer.enqueueAsFuture(deleteBrandingCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete branding request.
   * @return a call that yields no content.
   */
  public CallVoid deleteBrandingCall(DeleteBrandingParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteBrandingCall(params));
  }

  /**
   * Creates a signing template from stored documents with fillable fields and returns
   * the signing template metadata response.
   *
   * <p>A signing template holds one or more documents with their fields and roles, and
   * is sent for signing more than once. The template gets its own copy of each source
   * document, so a later change or deletion of a source document does not change the
   * template. The roles of a template document come from the {@code role} of its
   * fields. A document whose fields have no role gets one role named
   * {@code Recipient 1}.
   *
   * @param params parameters for the create signing template request.
   * @return the created signing template metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateSigningTemplate createSigningTemplate(CreateSigningTemplateParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createSigningTemplateCall(params));
  }

  /**
   * Creates a signing template asynchronously and returns the signing template
   * metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create signing template request.
   * @return a future that completes with the created signing template metadata.
   */
  public CompletableFuture<PdfGateSigningTemplate> createSigningTemplateAsync(
      CreateSigningTemplateParams params) {
    return enqueuer.enqueueAsFuture(createSigningTemplateCall(params));
  }

  /**
   * Builds a call that expects a signing template JSON response.
   *
   * @param params parameters for the create signing template request.
   * @return a call that yields a {@link PdfGateSigningTemplate} response.
   */
  public CallSigningTemplate createSigningTemplateCall(CreateSigningTemplateParams params) {
    return new PdfGateSigningTemplateCall(callBuilder.buildCreateSigningTemplateCall(params));
  }

  /**
   * Lists the signing templates of the account and returns the first page of the
   * signing template list response.
   *
   * <p>The signing templates are returned newest first. Signing templates built in
   * the dashboard are returned too.
   *
   * @return the signing template list response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateSigningTemplateListResponse listSigningTemplates()
      throws IOException {
    return PdfGateCallExecutor.execute(listSigningTemplatesCall());
  }

  /**
   * Lists the signing templates of the account and returns the signing template list
   * response for the given page and limit.
   *
   * <p>The signing templates are returned newest first. Signing templates built in
   * the dashboard are returned too. The page starts from 1 and defaults to 1. The
   * limit is from 1 to 100 and defaults to 20.
   *
   * @param params parameters for the list signing templates request.
   * @return the signing template list response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateSigningTemplateListResponse listSigningTemplates(
      ListSigningTemplatesParams params) throws IOException {
    return PdfGateCallExecutor.execute(listSigningTemplatesCall(params));
  }

  /**
   * Lists the signing templates of the account asynchronously and returns the first
   * page of the signing template list response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @return a future that completes with the signing template list response.
   */
  public CompletableFuture<PdfGateSigningTemplateListResponse> listSigningTemplatesAsync() {
    return enqueuer.enqueueAsFuture(listSigningTemplatesCall());
  }

  /**
   * Lists the signing templates of the account asynchronously and returns the signing
   * template list response for the given page and limit.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the list signing templates request.
   * @return a future that completes with the signing template list response.
   */
  public CompletableFuture<PdfGateSigningTemplateListResponse> listSigningTemplatesAsync(
      ListSigningTemplatesParams params) {
    return enqueuer.enqueueAsFuture(listSigningTemplatesCall(params));
  }

  /**
   * Builds a call that expects a signing template list JSON response.
   *
   * @return a call that yields a {@link PdfGateSigningTemplateListResponse} response.
   */
  public CallSigningTemplateList listSigningTemplatesCall() {
    return new PdfGateSigningTemplateListCall(callBuilder.buildListSigningTemplatesCall(null));
  }

  /**
   * Builds a call that expects a signing template list JSON response.
   *
   * @param params parameters for the list signing templates request.
   * @return a call that yields a {@link PdfGateSigningTemplateListResponse} response.
   */
  public CallSigningTemplateList listSigningTemplatesCall(ListSigningTemplatesParams params) {
    return new PdfGateSigningTemplateListCall(
        callBuilder.buildListSigningTemplatesCall(params));
  }

  /**
   * Retrieves a signing template and returns the signing template metadata response,
   * with its documents, the roles of each document and the fields of each role.
   *
   * @param params parameters for the get signing template request.
   * @return the signing template metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateSigningTemplate getSigningTemplate(GetSigningTemplateParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getSigningTemplateCall(params));
  }

  /**
   * Retrieves a signing template asynchronously and returns the signing template
   * metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get signing template request.
   * @return a future that completes with the signing template metadata.
   */
  public CompletableFuture<PdfGateSigningTemplate> getSigningTemplateAsync(
      GetSigningTemplateParams params) {
    return enqueuer.enqueueAsFuture(getSigningTemplateCall(params));
  }

  /**
   * Builds a call that expects a signing template JSON response.
   *
   * @param params parameters for the get signing template request.
   * @return a call that yields a {@link PdfGateSigningTemplate} response.
   */
  public CallSigningTemplate getSigningTemplateCall(GetSigningTemplateParams params) {
    return new PdfGateSigningTemplateCall(callBuilder.buildGetSigningTemplateCall(params));
  }

  /**
   * Updates a signing template and returns the updated signing template metadata
   * response.
   *
   * <p>Only the values that are set change, and at least one of {@code name},
   * {@code metadata} and {@code documents} is needed. {@code metadata} replaces the
   * stored metadata as a whole. {@code documents} replaces every document of the
   * template with new copies, and each new document gets a new {@code documentId}.
   * Envelopes created before the update keep their own documents and their template
   * version.
   *
   * @param params parameters for the update signing template request.
   * @return the updated signing template metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateSigningTemplate updateSigningTemplate(UpdateSigningTemplateParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(updateSigningTemplateCall(params));
  }

  /**
   * Updates a signing template asynchronously and returns the updated signing
   * template metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the update signing template request.
   * @return a future that completes with the updated signing template metadata.
   */
  public CompletableFuture<PdfGateSigningTemplate> updateSigningTemplateAsync(
      UpdateSigningTemplateParams params) {
    return enqueuer.enqueueAsFuture(updateSigningTemplateCall(params));
  }

  /**
   * Builds a call that expects a signing template JSON response.
   *
   * @param params parameters for the update signing template request.
   * @return a call that yields a {@link PdfGateSigningTemplate} response.
   */
  public CallSigningTemplate updateSigningTemplateCall(UpdateSigningTemplateParams params) {
    return new PdfGateSigningTemplateCall(callBuilder.buildUpdateSigningTemplateCall(params));
  }

  /**
   * Deletes a signing template and the files of its documents.
   *
   * <p>Envelopes created from the template are not affected. Each one has its own
   * copy of the documents and keeps the ID and the version of the template.
   *
   * @param params parameters for the delete signing template request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteSigningTemplate(DeleteSigningTemplateParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteSigningTemplateCall(params));
  }

  /**
   * Deletes a signing template asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete signing template request.
   * @return a future that completes when the signing template has been deleted.
   */
  public CompletableFuture<Void> deleteSigningTemplateAsync(
      DeleteSigningTemplateParams params) {
    return enqueuer.enqueueAsFuture(deleteSigningTemplateCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete signing template request.
   * @return a call that yields no content.
   */
  public CallVoid deleteSigningTemplateCall(DeleteSigningTemplateParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteSigningTemplateCall(params));
  }

  /**
   * Creates an envelope from a signing template and returns the envelope metadata
   * response.
   *
   * <p>The parameters are the ones of {@link #createEnvelope(CreateEnvelopeParams)}
   * with one difference. A document is named with the {@code documentId} it has in
   * the template, in place of a {@code sourceDocumentId}. The request must include
   * every document of the template, each one once. Every recipient needs a
   * {@code role} of that document, and every role needs exactly one recipient. Use
   * {@link #getSigningTemplate(GetSigningTemplateParams)} to read the documents and
   * the roles.
   *
   * <p>The envelope gets its own copy of every document and is created in the
   * {@code created} status. Call {@link #sendEnvelope(SendEnvelopeParams)} to send
   * it. The returned envelope carries {@code template}, with the ID of the template
   * and the version it had when the envelope was created.
   *
   * @param params parameters for the create signing template envelope request.
   * @return the created envelope metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PDFGateEnvelope createSigningTemplateEnvelope(
      CreateSigningTemplateEnvelopeParams params) throws IOException {
    return PdfGateCallExecutor.execute(createSigningTemplateEnvelopeCall(params));
  }

  /**
   * Creates an envelope from a signing template asynchronously and returns the
   * envelope metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create signing template envelope request.
   * @return a future that completes with the created envelope metadata.
   */
  public CompletableFuture<PDFGateEnvelope> createSigningTemplateEnvelopeAsync(
      CreateSigningTemplateEnvelopeParams params) {
    return enqueuer.enqueueAsFuture(createSigningTemplateEnvelopeCall(params));
  }

  /**
   * Builds a call that expects an envelope JSON response.
   *
   * @param params parameters for the create signing template envelope request.
   * @return a call that yields a {@link PDFGateEnvelope} response.
   */
  public CallEnvelope createSigningTemplateEnvelopeCall(
      CreateSigningTemplateEnvelopeParams params) {
    return new PdfGateEnvelopeCall(
        callBuilder.buildCreateSigningTemplateEnvelopeCall(params));
  }

  /**
   * Creates a stored recipient and returns the recipient metadata response.
   *
   * <p>The email is stored lowercased and cannot be changed after creation. Emails
   * are not unique: every call creates a new recipient.
   *
   * @param params parameters for the create recipient request.
   * @return the created recipient metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientResponse createRecipient(CreateRecipientParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createRecipientCall(params));
  }

  /**
   * Creates a stored recipient asynchronously and returns the recipient metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create recipient request.
   * @return a future that completes with the created recipient metadata.
   */
  public CompletableFuture<PdfGateRecipientResponse> createRecipientAsync(
      CreateRecipientParams params) {
    return enqueuer.enqueueAsFuture(createRecipientCall(params));
  }

  /**
   * Builds a call that expects a recipient JSON response.
   *
   * @param params parameters for the create recipient request.
   * @return a call that yields a {@link PdfGateRecipientResponse} response.
   */
  public CallRecipient createRecipientCall(CreateRecipientParams params) {
    return new PdfGateRecipientCall(callBuilder.buildCreateRecipientCall(params));
  }

  /**
   * Lists stored recipients with the given email and returns the recipient list response.
   *
   * <p>The lookup is case-insensitive and returns matching recipients oldest first.
   *
   * @param params parameters for the list recipients request.
   * @return the recipient list response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientListResponse listRecipients(ListRecipientsParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(listRecipientsCall(params));
  }

  /**
   * Lists stored recipients asynchronously and returns the recipient list response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the list recipients request.
   * @return a future that completes with the recipient list response.
   */
  public CompletableFuture<PdfGateRecipientListResponse> listRecipientsAsync(
      ListRecipientsParams params) {
    return enqueuer.enqueueAsFuture(listRecipientsCall(params));
  }

  /**
   * Builds a call that expects a recipient list JSON response.
   *
   * @param params parameters for the list recipients request.
   * @return a call that yields a {@link PdfGateRecipientListResponse} response.
   */
  public CallRecipientList listRecipientsCall(ListRecipientsParams params) {
    return new PdfGateRecipientListCall(callBuilder.buildListRecipientsCall(params));
  }

  /**
   * Retrieves a stored recipient and returns the recipient metadata response.
   *
   * @param params parameters for the get recipient request.
   * @return the recipient metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientResponse getRecipient(GetRecipientParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getRecipientCall(params));
  }

  /**
   * Retrieves a stored recipient asynchronously and returns the recipient metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get recipient request.
   * @return a future that completes with the recipient metadata.
   */
  public CompletableFuture<PdfGateRecipientResponse> getRecipientAsync(GetRecipientParams params) {
    return enqueuer.enqueueAsFuture(getRecipientCall(params));
  }

  /**
   * Builds a call that expects a recipient JSON response.
   *
   * @param params parameters for the get recipient request.
   * @return a call that yields a {@link PdfGateRecipientResponse} response.
   */
  public CallRecipient getRecipientCall(GetRecipientParams params) {
    return new PdfGateRecipientCall(callBuilder.buildGetRecipientCall(params));
  }

  /**
   * Updates a stored recipient and returns the updated recipient metadata response.
   *
   * <p>Only the name and metadata can be changed; the email is immutable. Existing
   * envelopes are not affected: they keep the recipient name they were created with.
   *
   * @param params parameters for the update recipient request.
   * @return the updated recipient metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientResponse updateRecipient(UpdateRecipientParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(updateRecipientCall(params));
  }

  /**
   * Updates a stored recipient asynchronously and returns the updated recipient
   * metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the update recipient request.
   * @return a future that completes with the updated recipient metadata.
   */
  public CompletableFuture<PdfGateRecipientResponse> updateRecipientAsync(
      UpdateRecipientParams params) {
    return enqueuer.enqueueAsFuture(updateRecipientCall(params));
  }

  /**
   * Builds a call that expects a recipient JSON response.
   *
   * @param params parameters for the update recipient request.
   * @return a call that yields a {@link PdfGateRecipientResponse} response.
   */
  public CallRecipient updateRecipientCall(UpdateRecipientParams params) {
    return new PdfGateRecipientCall(callBuilder.buildUpdateRecipientCall(params));
  }

  /**
   * Deletes a stored recipient.
   *
   * <p>The record is kept with its personal data removed, so later reads return
   * 404 and a new envelope to the same address creates a fresh recipient.
   * Envelopes already sent are not affected. A recipient with an active stored
   * signature or a pending enrolment cannot be deleted: call
   * {@link #removeRecipientSignature(RemoveRecipientSignatureParams)} first.
   *
   * @param params parameters for the delete recipient request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteRecipient(DeleteRecipientParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteRecipientCall(params));
  }

  /**
   * Deletes a stored recipient asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete recipient request.
   * @return a future that completes when the recipient has been deleted.
   */
  public CompletableFuture<Void> deleteRecipientAsync(DeleteRecipientParams params) {
    return enqueuer.enqueueAsFuture(deleteRecipientCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete recipient request.
   * @return a call that yields no content.
   */
  public CallVoid deleteRecipientCall(DeleteRecipientParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteRecipientCall(params));
  }

  /**
   * Automatic signing: emails the recipient a link to store a reusable signature
   * and returns the recipient metadata response.
   *
   * <p>The recipient verifies their email with a one-time code, accepts the
   * authorization text and types, draws or uploads their signature. The link is
   * valid for 7 days; calling this again replaces a pending request. Once the
   * enrolment is complete the {@code recipient.signature.enrolled} webhook fires
   * and envelopes can set {@code autoSign} on this recipient. Rejected when the
   * recipient has no email or already has an active stored signature.
   *
   * @param params parameters for the request recipient signature request.
   * @return the recipient metadata with {@code signature.status} set to {@code pending}.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientResponse requestRecipientSignature(
      RequestRecipientSignatureParams params) throws IOException {
    return PdfGateCallExecutor.execute(requestRecipientSignatureCall(params));
  }

  /**
   * Automatic signing: emails the recipient a link to store a reusable signature
   * asynchronously and returns the recipient metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the request recipient signature request.
   * @return a future that completes with the recipient metadata.
   */
  public CompletableFuture<PdfGateRecipientResponse> requestRecipientSignatureAsync(
      RequestRecipientSignatureParams params) {
    return enqueuer.enqueueAsFuture(requestRecipientSignatureCall(params));
  }

  /**
   * Builds a call that expects a recipient JSON response.
   *
   * @param params parameters for the request recipient signature request.
   * @return a call that yields a {@link PdfGateRecipientResponse} response.
   */
  public CallRecipient requestRecipientSignatureCall(RequestRecipientSignatureParams params) {
    return new PdfGateRecipientCall(callBuilder.buildRequestRecipientSignatureCall(params));
  }

  /**
   * Automatic signing: removes the stored signature of a recipient, or cancels a
   * pending enrolment, and returns the recipient metadata response.
   *
   * <p>Envelopes already waiting on an automatic signature fall back to a signing
   * link emailed to the recipient. Removing an active signature fires the
   * {@code recipient.signature.revoked} webhook. Idempotent: a recipient without
   * a stored signature is returned unchanged.
   *
   * @param params parameters for the remove recipient signature request.
   * @return the recipient metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateRecipientResponse removeRecipientSignature(
      RemoveRecipientSignatureParams params) throws IOException {
    return PdfGateCallExecutor.execute(removeRecipientSignatureCall(params));
  }

  /**
   * Automatic signing: removes the stored signature of a recipient asynchronously
   * and returns the recipient metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the remove recipient signature request.
   * @return a future that completes with the recipient metadata.
   */
  public CompletableFuture<PdfGateRecipientResponse> removeRecipientSignatureAsync(
      RemoveRecipientSignatureParams params) {
    return enqueuer.enqueueAsFuture(removeRecipientSignatureCall(params));
  }

  /**
   * Builds a call that expects a recipient JSON response.
   *
   * @param params parameters for the remove recipient signature request.
   * @return a call that yields a {@link PdfGateRecipientResponse} response.
   */
  public CallRecipient removeRecipientSignatureCall(RemoveRecipientSignatureParams params) {
    return new PdfGateRecipientCall(callBuilder.buildRemoveRecipientSignatureCall(params));
  }

  /**
   * Extracts PDF form field data and returns the JSON response.
   *
   * <p>This SDK currently supports extraction by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the extract form data request.
   * @return the JSON response containing form field data.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public JsonObject extractPdfFormData(ExtractPdfFormDataParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(extractPdfFormDataCall(params));
  }

  /**
   * Extracts PDF form field data asynchronously and returns the JSON response.
   *
   * <p>This SDK currently supports extraction by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the extract form data request.
   * @return a future that completes with the JSON form data response.
   */
  public CompletableFuture<JsonObject> extractPdfFormDataAsync(ExtractPdfFormDataParams params) {
    return enqueuer.enqueueAsFuture(extractPdfFormDataCall(params));
  }

  /**
   * Builds a call that expects a JSON response containing form field data.
   *
   * <p>This SDK currently supports extraction by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the extract form data request.
   * @return a call that yields JSON form field data.
   */
  public CallJsonObject extractPdfFormDataCall(ExtractPdfFormDataParams params) {
    return new PdfGateJsonObjectCall(callBuilder.buildExtractPdfFormDataCall(params));
  }

  /**
   * Retrieves document metadata (and optionally a fresh pre-signed URL).
   *
   * @param params parameters for the get document request.
   * @return the document metadata response.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument getDocument(GetDocumentParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getDocumentCall(params));
  }

  /**
   * Retrieves document metadata asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get document request.
   * @return a future that completes with the document metadata.
   */
  public CompletableFuture<PdfGateDocument> getDocumentAsync(GetDocumentParams params) {
    return enqueuer.enqueueAsFuture(getDocumentCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * @param params parameters for the get document request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson getDocumentCall(GetDocumentParams params) {
    return new PdfGateJsonCall(callBuilder.buildGetDocumentCall(params));
  }

  /**
   * Retrieves a stored document file.
   *
   * <p>Accessing stored files requires enabling "Save files" in the PDFGate Dashboard settings.
   *
   * @param params parameters for the get file request.
   * @return the stored PDF bytes.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public byte[] getFile(GetFileParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getFileCall(params));
  }

  /**
   * Retrieves a stored document file asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get file request.
   * @return a future that completes with the stored PDF bytes.
   */
  public CompletableFuture<byte[]> getFileAsync(GetFileParams params) {
    return enqueuer.enqueueAsFuture(getFileCall(params));
  }

  /**
   * Builds a call that expects a raw bytes response.
   *
   * @param params parameters for the get file request.
   * @return a call that yields raw PDF bytes.
   */
  public CallFile getFileCall(GetFileParams params) {
    return new PdfGateFileCall(callBuilder.buildGetFileCall(params));
  }

  /**
   * Uploads a PDF file passing the file or through a URL pointing to the file and
   * returns a JSON document response.
   *
   * @param params parameters for the upload file request.
   * @return the uploaded document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument uploadFile(UploadFileParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(uploadFileCall(params));
  }

  /**
   * Uploads a PDF file passing the file or through a URL pointing to the file and
   * returns a JSON document response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the upload file request.
   * @return a future that completes with the uploaded document metadata.
   */
  public CompletableFuture<PdfGateDocument> uploadFileAsync(UploadFileParams params) {
    return enqueuer.enqueueAsFuture(uploadFileCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * @param params parameters for the upload file request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson uploadFileCall(UploadFileParams params) {
    return new PdfGateJsonCall(callBuilder.buildUploadFileCall(params));
  }

  /**
   * Adds interactive form fields to a PDF and returns a JSON document response.
   *
   * <p>This SDK currently supports adding fields by {@code documentId} only. To upload a file
   * directly, use {@link #uploadFile(UploadFileParams)} first and pass the resulting
   * document ID.
   *
   * @param params parameters for the add form fields request.
   * @return the resulting document metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateDocument addFormFields(AddFormFieldsParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(addFormFieldsCall(params));
  }

  /**
   * Adds interactive form fields to a PDF asynchronously and returns a JSON document response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the add form fields request.
   * @return a future that completes with the resulting document metadata.
   */
  public CompletableFuture<PdfGateDocument> addFormFieldsAsync(AddFormFieldsParams params) {
    return enqueuer.enqueueAsFuture(addFormFieldsCall(params));
  }

  /**
   * Builds a call that expects a JSON document response.
   *
   * @param params parameters for the add form fields request.
   * @return a call that yields a {@link PdfGateDocument} response.
   */
  public CallJson addFormFieldsCall(AddFormFieldsParams params) {
    return new PdfGateJsonCall(callBuilder.buildAddFormFieldsCall(params));
  }

  /**
   * Permanently deletes a stored document.
   *
   * <p>A document referenced by a draft or in-progress envelope cannot be deleted until those
   * envelopes are completed or expired.
   *
   * @param params parameters for the delete document request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteDocument(DeleteDocumentParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteDocumentCall(params));
  }

  /**
   * Permanently deletes a stored document asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete document request.
   * @return a future that completes when the document is deleted.
   */
  public CompletableFuture<Void> deleteDocumentAsync(DeleteDocumentParams params) {
    return enqueuer.enqueueAsFuture(deleteDocumentCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete document request.
   * @return a call that yields no content.
   */
  public CallVoid deleteDocumentCall(DeleteDocumentParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteDocumentCall(params));
  }

  /**
   * Registers a webhook endpoint and returns the webhook metadata response.
   *
   * <p>The response includes a {@code secret} (returned only once, at creation time) used to
   * verify webhook payloads via {@link PdfGateWebhooks#verifySignature(String, String, byte[])}.
   *
   * @param params parameters for the create webhook request.
   * @return the created webhook metadata, including the signing secret.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateWebhookResponse createWebhook(CreateWebhookParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(createWebhookCall(params));
  }

  /**
   * Registers a webhook endpoint asynchronously and returns the webhook metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the create webhook request.
   * @return a future that completes with the created webhook metadata.
   */
  public CompletableFuture<PdfGateWebhookResponse> createWebhookAsync(CreateWebhookParams params) {
    return enqueuer.enqueueAsFuture(createWebhookCall(params));
  }

  /**
   * Builds a call that expects a webhook JSON response.
   *
   * @param params parameters for the create webhook request.
   * @return a call that yields a {@link PdfGateWebhookResponse} response.
   */
  public CallWebhook createWebhookCall(CreateWebhookParams params) {
    return new PdfGateWebhookCall(callBuilder.buildCreateWebhookCall(params));
  }

  /**
   * Retrieves a webhook and returns the webhook metadata response.
   *
   * <p>The {@code secret} is not returned by this endpoint (only at creation time).
   *
   * @param params parameters for the get webhook request.
   * @return the webhook metadata.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public PdfGateWebhookResponse getWebhook(GetWebhookParams params)
      throws IOException {
    return PdfGateCallExecutor.execute(getWebhookCall(params));
  }

  /**
   * Retrieves a webhook asynchronously and returns the webhook metadata response.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the get webhook request.
   * @return a future that completes with the webhook metadata.
   */
  public CompletableFuture<PdfGateWebhookResponse> getWebhookAsync(GetWebhookParams params) {
    return enqueuer.enqueueAsFuture(getWebhookCall(params));
  }

  /**
   * Builds a call that expects a webhook JSON response.
   *
   * @param params parameters for the get webhook request.
   * @return a call that yields a {@link PdfGateWebhookResponse} response.
   */
  public CallWebhook getWebhookCall(GetWebhookParams params) {
    return new PdfGateWebhookCall(callBuilder.buildGetWebhookCall(params));
  }

  /**
   * Deletes a webhook.
   *
   * @param params parameters for the delete webhook request.
   * @throws PdfGateException when the request fails or the API returns a non-2xx response.
   */
  public void deleteWebhook(DeleteWebhookParams params)
      throws IOException {
    PdfGateCallExecutor.execute(deleteWebhookCall(params));
  }

  /**
   * Deletes a webhook asynchronously.
   *
   * <p>The returned future completes exceptionally with {@link PdfGateException} on errors.
   *
   * @param params parameters for the delete webhook request.
   * @return a future that completes when the webhook is deleted.
   */
  public CompletableFuture<Void> deleteWebhookAsync(DeleteWebhookParams params) {
    return enqueuer.enqueueAsFuture(deleteWebhookCall(params));
  }

  /**
   * Builds a call that expects an empty (no content) response.
   *
   * @param params parameters for the delete webhook request.
   * @return a call that yields no content.
   */
  public CallVoid deleteWebhookCall(DeleteWebhookParams params) {
    return new PdfGateVoidCall(callBuilder.buildDeleteWebhookCall(params));
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateDocument}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallJson call, PdfGateCallback<PdfGateDocument> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a bytes response call and returns the raw response bytes.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallFile call, PdfGateCallback<byte[]> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link JsonObject}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallJsonObject call, PdfGateCallback<JsonObject> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PDFGateEnvelope}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallEnvelope call, PdfGateCallback<PDFGateEnvelope> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateWebhookResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallWebhook call, PdfGateCallback<PdfGateWebhookResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateEmbedLinkResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallEmbedLink call, PdfGateCallback<PdfGateEmbedLinkResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateRecipientResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallRecipient call, PdfGateCallback<PdfGateRecipientResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateRecipientListResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallRecipientList call,
                      PdfGateCallback<PdfGateRecipientListResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateBrandingResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallBranding call, PdfGateCallback<PdfGateBrandingResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateBrandingListResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallBrandingList call,
                      PdfGateCallback<PdfGateBrandingListResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to {@link PdfGateSigningTemplate}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallSigningTemplate call,
                      PdfGateCallback<PdfGateSigningTemplate> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues a JSON response call and maps the response to
   * {@link PdfGateSigningTemplateListResponse}.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallSigningTemplateList call,
                      PdfGateCallback<PdfGateSigningTemplateListResponse> callback) {
    enqueuer.enqueue(call, callback);
  }

  /**
   * Enqueues an empty (no content) response call.
   *
   * @param call     the call to enqueue.
   * @param callback the callback for the response.
   */
  public void enqueue(CallVoid call, PdfGateCallback<Void> callback) {
    enqueuer.enqueue(call, callback);
  }

}
