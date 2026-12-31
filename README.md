# PDFGate's official Java SDK

[![Maven Central](https://img.shields.io/badge/maven--central-v1.0.0-blue)](https://mvnrepository.com/artifact/com.pdfgate/pdfgate)
[![JavaDoc](http://img.shields.io/badge/javadoc-reference-blue.svg)](https://pdfgate.github.io/pdfgate-sdk-java)
[![Build Status](https://github.com/pdfgate/pdfgate-sdk-java/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/pdfgate/pdfgate-sdk-java/actions?query=branch%3Amain)

PDFGate lets you generate, process, and secure PDFs via a simple API:

- HTML or URL to PDF
- Fillable forms
- Create signing envelopes
- Get signing envelopes
- Send signing envelopes
- Embedded signing inside your own application
- Manage stored recipients
- Flatten, compress, watermark, protect PDFs
- Extract PDF form data
- Upload PDF files

📘 Documentation: https://pdfgate.com/documentation<br>
🔑 Dashboard & API keys: https://dashboard.pdfgate.com

## Table of Contents

- [Installation](#installation)
- [Quick start](#quick-start)
- [Sync & Async](#sync--async)
- [Responses](#responses)
- [Examples](#examples)
- [Webhooks](#webhooks)
- [Development](#development)
- [Support](#support)
- [License](#license)

# Installation

## Requirements

We support LTS versions of the JDK. Currently, that's Java versions:

8 (1.8)
11
17
21
25

### Gradle users

Add this dependency to your project's build file:

```groovy
implementation "com.pdfgate:pdfgate:1.0.0"
```

### Maven users

Add this dependency to your project's POM:

```xml

<dependency>
    <groupId>com.pdfgate</groupId>
    <artifactId>pdfgate</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Others

If you are not using Gradle or Maven, you will need to manually install the following JARs:

1. The PDFGate JAR:

- Download the latest release version
  from [Maven Central](https://repo1.maven.org/maven2/com/pdfgate/pdfgate/1.0.0/pdfgate-1.0.0.jar)
- Current release version: 1.0.0

2. Google Gson:

- The PDFGate JAR builds and tests with Gson version 2.11.0
- Download from [Maven Central](https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar)
- We recommend using the same version of Gson if possible to guarantee compatibility, but you should be able to use any
  stable version of Gson that is 2.11.0 or newer

3. OkHttp:

- The PDFGate JAR builds and tests with OkHttp version 4.12.0
- Download
  from [Maven Central](https://repo1.maven.org/maven2/com/squareup/code/okhttp3/okhttp/4.12.0/okhttp-4.12.0.jar)
- We recommend using the same version of OkHttp if possible to guarantee compatibility, but you should be able to use
  any stable version of Gson that is 2.11.0 or newer

To use these JARs:

1. Download the JARs from the links provided above
2. Add the JARs to your project's classpath

# Quick start

```java
import com.pdfgate.GeneratePdfParams;
import com.pdfgate.GetFileParams;
import com.pdfgate.PdfGate;
import com.pdfgate.PdfGateDocument;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PdfGateExample {
  static void main(String[] args) {
    String apiKey = "test_123";
    PdfGate client = new PdfGate(apiKey);

    try {
      GeneratePdfParams params = GeneratePdfParams.builder()
          .html("<html><body><h1>Hello, PDFGate!</h1></body></html>")
          .build();

      PdfGateDocument document = client.generatePdf(params);

      Path filePath = Paths.get("output.pdf");
      byte[] fileBytes = client.getFile(GetFileParams.builder()
          .documentId(document.getId())
          .build());
      Files.write(filePath, fileBytes);
    } catch (IOException e) {
      System.err.println("Error writing to file: " + e.getMessage());
    }
  }
}
```

# Sync & Async & Callbacks

The public API offers three ways to use any of the endpoints:

- sync: `PdfGate.generatePdf`
- async with futures: `PdfGate.generatePdfAsync`
- async with callbacks: `PdfGate.generatePdfCall`

### Sync

The method without any suffix is regular synchronous code, the call will return the result from the API:

```java
PdfGateDocument document = client.generatePdf(params);
```

### Async with futures

The method with an `Async` suffix allows you to work asynchronously with `CompletableFuture`s:

```java
import java.util.concurrent.CompletableFuture;

CompletableFuture<PdfGateDocument> pdfFileFuture = client.generatePdfAsync(params);
```

## Async with callbacks

Finally, the method with a `Call` suffix allows you to work with `Callback`s:

```java
CallJson call = client.generatePdfCall(params);

client.enqueue(call, new PdfGateCallback<>() {
  @Override
  public void onSuccess(okhttp3.Call call, PdfGateDocument value) {
    // success code
  }

  @Override
  public void onFailure(okhttp3.Call call, Throwable t) {
    // failure code
  }
});
```

# Responses

Most document-processing endpoints return a `PdfGateDocument` containing metadata including the `id`
and optional `fileUrl` when `preSignedUrlExpiresIn` is provided. To download the file bytes, call
`getFile` with the document id.

Envelope operations such as `createEnvelope`, `getEnvelope`, `sendEnvelope`, `voidEnvelope`, and
`changeEnvelopeRecipient` return a `PDFGateEnvelope`, which includes the envelope `id`, envelope
status, per-document recipient state, timestamps, and optional metadata.

`createEmbedLink` returns a `PdfGateEmbedLinkResponse` with the embedded signing `url` and its
`expiresAt` timestamp. Recipient directory methods `createRecipient`, `getRecipient`,
`updateRecipient`, `requestRecipientSignature`, and `removeRecipientSignature` return a
`PdfGateRecipientResponse`; `listRecipients` returns a `PdfGateRecipientListResponse` wrapping the
matching recipients.

Branding methods `createBranding`, `getBranding`, and `updateBranding` return a
`PdfGateBrandingResponse`; `listBrandings` returns a `PdfGateBrandingListResponse` wrapping the
brandings of the account, and `deleteBranding` returns no content.

Signing template methods `createSigningTemplate`, `getSigningTemplate`, and `updateSigningTemplate`
return a `PdfGateSigningTemplate`; `listSigningTemplates` returns a
`PdfGateSigningTemplateListResponse` with the signing templates of the page and the pagination,
`createSigningTemplateEnvelope` returns a `PDFGateEnvelope`, and `deleteSigningTemplate` returns no
content.

`deleteDocument`, `deleteEnvelope`, `deleteRecipient`, and `deleteWebhook` return no content. Webhook management methods
`createWebhook` and `getWebhook` return a `PdfGateWebhookResponse`.

Every method has an async counterpart returning a `CompletableFuture` (e.g. `addFormFieldsAsync`,
`deleteDocumentAsync`, `createWebhookAsync`) and a `...Call` builder for custom execution.

# Examples

## Generate PDF

```java
GeneratePdfParams params = GeneratePdfParams.builder()
    .html("<h1>Hello from PDFGate!</h1>")
    .build();

PdfGateDocument document = client.generatePdf(params);
```

## Get document metadata

```java
GetDocumentParams params = GetDocumentParams.builder()
    .documentId(documentId)
    .build();

PdfGateDocument document = client.getDocument(params);
```

## Download a stored PDF file

```java
GetFileParams params = GetFileParams.builder()
    .documentId(documentId)
    .build();

byte[] fileContent = client.getFile(params);
Files.write(Paths.get("output.pdf"), fileContent);
```

## Upload a PDF file

```java
byte[] fileBytes = Files.readAllBytes(Paths.get("input.pdf"));

UploadFileParams uploadParams = UploadFileParams.builder()
    .file(new FileParam("input.pdf", fileBytes, "application/pdf"))
    .build();

PdfGateDocument uploadedDocument = client.uploadFile(uploadParams);
```

If you already have a public URL to a PDF, omit `file` and use `url` instead:

```java
UploadFileParams uploadParams = UploadFileParams.builder()
    .url("https://example.com/input.pdf")
    .build();

PdfGateDocument uploadedDocument = client.uploadFile(uploadParams);
```

## Flatten a PDF (make form-fields non-editable)

```java
FlattenPdfParams flattenParams = FlattenPdfParams.builder()
    .documentId(documentId)
    // Optional: flatten only these fields and leave the rest interactive.
    // Omit fieldNames to flatten the whole document.
    .fieldNames(List.of("signature", "date"))
    .build();

PdfGateDocument flattenedDocument = client.flattenPdf(flattenParams);
```

## Add form fields to a PDF

```java
AddFormFieldsParams params = AddFormFieldsParams.builder()
    .documentId(documentId)
    // Customize placeholder fields detected in the PDF, keyed by field name.
    .fieldOverrides(Map.of(
        "signature", FieldOverride.builder().role("signer").optional(false).build()))
    // Or place fields at explicit positions on a given page.
    .fields(List.of(
        ManualFormField.builder()
            .name("signed_on")
            .type(DocumentFieldType.DATE)
            .page(1)
            .x(100.0)
            .y(650.0)
            .width(160)
            .height(24)
            .build()))
    .build();

PdfGateDocument document = client.addFormFields(params);
```

## Delete a stored document

```java
client.deleteDocument(DeleteDocumentParams.builder()
    .documentId(documentId)
    .build());
```

A document referenced by a draft or in-progress envelope cannot be deleted until those envelopes are
completed or expired.

## Manage webhooks

```java
// Create a webhook. The returned secret is shown only once — store it now.
PdfGateWebhookResponse webhook = client.createWebhook(CreateWebhookParams.builder()
    .url("https://example.com/pdfgate-callback")
    .eventTypes(List.of(
        WebhookEventType.ENVELOPE_COMPLETED,
        WebhookEventType.ENVELOPE_SENT))
    .description("Production signing events")
    .build());

// Retrieve a webhook (the secret is not returned here).
PdfGateWebhookResponse fetched = client.getWebhook(GetWebhookParams.builder()
    .id(webhook.getId())
    .build());

// Delete a webhook.
client.deleteWebhook(DeleteWebhookParams.builder()
    .id(webhook.getId())
    .build());
```

The subscribable events are exposed via `WebhookEventType`: `ENVELOPE_SENT`, `ENVELOPE_COMPLETED`,
`ENVELOPE_EXPIRED`, `ENVELOPE_VOIDED`, `ENVELOPE_DELETED`, `ENVELOPE_RECIPIENT_SIGNED`,
`ENVELOPE_RECIPIENT_ACTIVATED` (it became a recipient's turn to sign on a document with a signing
order), `ENVELOPE_RECIPIENT_CHANGED` (a recipient who had not signed was replaced with another
recipient on a document), `ENVELOPE_DOCUMENT_COMPLETED`, `RECIPIENT_SIGNATURE_ENROLLED`, and
`RECIPIENT_SIGNATURE_REVOKED`. The webhook URL must be publicly accessible (localhost is not
supported).

## Compress a PDF

```java
CompressPdfParams compressParams = CompressPdfParams.builder()
    .documentId(documentId)
    .build();

PdfGateDocument compressedDocument = client.compressPdf(compressParams);
```

## Watermark a PDF

```java
byte[] watermarkImage = Files.readAllBytes(Paths.get("watermark.jpg"));

WatermarkPdfParams watermarkParams = WatermarkPdfParams.builder()
    .documentId(documentId)
    .type(WatermarkPdfParams.WatermarkType.IMAGE)
    .watermark(new FileParam("watermark.jpg", watermarkImage, "image/jpeg"))
    .build();

PdfGateDocument watermarkedPdf = client.watermarkPdf(watermarkParams);
```

For a text watermark you can upload a custom font file (TTF/OTF), which overrides the built-in
`font`:

```java
byte[] font = Files.readAllBytes(Paths.get("custom.ttf"));

WatermarkPdfParams watermarkParams = WatermarkPdfParams.builder()
    .documentId(documentId)
    .type(WatermarkPdfParams.WatermarkType.TEXT)
    .text("Confidential")
    .fontFile(new FileParam("custom.ttf", font, "font/ttf"))
    .rotate(30.0)
    .opacity(0.3)
    .build();

PdfGateDocument watermarkedPdf = client.watermarkPdf(watermarkParams);
```

## Protect (encrypt) a PDF

```java
ProtectPdfParams protectParams = ProtectPdfParams.builder()
    .documentId(documentId)
    .userPassword(UUID.randomUUID().toString())
    .ownerPassword(UUID.randomUUID().toString())
    .build();

PdfGateDocument protectedDocument = client.protectPdf(protectParams);
```

## Create an envelope

```java
CreateEnvelopeParams params = CreateEnvelopeParams.builder()
    .requesterName("John Doe")
    .documents(Collections.singletonList(
        EnvelopeDocument.builder()
            .sourceDocumentId(documentId)
            .name("Employment Agreement")
            .recipients(Arrays.asList(
                EnvelopeRecipient.builder()
                    .email("anna@example.com")
                    .name("Anna Smith")
                    .signingOrder(1)
                    .build(),
                EnvelopeRecipient.builder()
                    .email("bob@example.com")
                    .name("Bob Jones")
                    .signingOrder(2)
                    .build()
            ))
            .build()
    ))
    .metadata(Collections.singletonMap("customerId", "cus_123"))
    .build();

PDFGateEnvelope envelope = client.createEnvelope(params);
```

`signingOrder` is optional: set it on every recipient of a document (or on none) to make them sign
one after another, each recipient being emailed their signing link once everyone with a lower value
has signed; recipients with the same value can sign in parallel, and without it all recipients can
sign immediately.

Automatic signing is optional:

- `autoSign` applies the stored signature of the referenced recipient on their behalf when their
  turn to sign comes, with no signing session or email. Requires `recipientId` pointing to a
  recipient with an active stored signature (see [Automatic signing](#automatic-signing)) and cannot
  be combined with `embedded`. Every required field of the recipient must already have a value
  before the document is sent, except signature and auto-filled date fields.
- `sendSignedCopy` controls whether the recipient is emailed the signed document when the document
  completes. Defaults to `true` for recipients who sign through the emailed signing link and
  `false` for embedded and automatic signing recipients.

## Set the email subject and message, and add viewers

The signature request email can carry your own subject and message. Set `requestSubject` and
`requestNote` on the envelope for every recipient, or on a recipient for that recipient only. A
value on a recipient overrides the envelope's value and the default subject or text. The reminder
emails use the same subject with `Reminder:` in front, and the same message.

```java
CreateEnvelopeParams params = CreateEnvelopeParams.builder()
    .requesterName("John Doe")
    .requestSubject("Please sign {{documentName}}")
    .requestNote("Hi {{recipientName}},\n{{requesterName}} asks you to sign before Friday.")
    .viewers(Collections.singletonList(
        EnvelopeViewer.builder()
            .email("legal@example.com")
            .name("Legal Team")
            .build()
    ))
    .documents(Collections.singletonList(
        EnvelopeDocument.builder()
            .sourceDocumentId(documentId)
            .name("Employment Agreement")
            .recipients(Arrays.asList(
                EnvelopeRecipient.builder()
                    .email("anna@example.com")
                    .name("Anna Smith")
                    .build(),
                EnvelopeRecipient.builder()
                    .email("mark@example.com")
                    .name("Mark Jones")
                    .requestSubject("Your countersignature is needed")
                    .requestNote("Mark, please countersign after Anna.")
                    .build()
            ))
            .build()
    ))
    .build();

PDFGateEnvelope envelope = client.createEnvelope(params);

System.out.println(envelope.getViewers().get().get(0).getEmail());
```

- `requestSubject` is one line of up to 200 characters. `requestNote` is plain text of up to 2,000
  characters and keeps its line breaks.
- The placeholders `{{documentName}}`, `{{recipientName}}` and `{{requesterName}}` are replaced
  with the real values when the email is sent. Any other placeholder is refused.
- `viewers` are up to 10 people who do not sign. Each viewer gets an email when a document of the
  envelope is completed, with a link to the signed documents and their audit logs. A viewer cannot
  be a recipient of the envelope, and viewers cannot be changed after the envelope is created. The
  link is returned by `getPreviewLink()` on each viewer once a document is completed.

## Get an envelope

```java
GetEnvelopeParams params = GetEnvelopeParams.builder()
    .id(envelopeId)
    .build();

PDFGateEnvelope envelope = client.getEnvelope(params);
```

## Send an envelope

```java
SendEnvelopeParams params = SendEnvelopeParams.builder()
    .id(envelopeId)
    .build();

PDFGateEnvelope envelope = client.sendEnvelope(params);
```

## Void an envelope

Cancel an envelope in `created` or `in_progress` status. Recipients who have not signed are
notified by email and their signing links stop working; documents already signed by all
recipients are not affected. The optional reason is visible to recipients.

```java
PDFGateEnvelope voided = client.voidEnvelope(VoidEnvelopeParams.builder()
    .id(envelopeId)
    .reason("Contract terms changed") // optional, visible to recipients
    .build());
```

## Delete an envelope

Permanently delete an envelope and the files it produced (signed documents and audit logs).
Recipient data is anonymized and recipients lose access; source documents are not deleted. Only
envelopes in `draft`, `completed`, `expired`, or `voided` status can be deleted — void an active
envelope first.

```java
client.deleteEnvelope(DeleteEnvelopeParams.builder()
    .id(envelopeId)
    .build());
```

## Embedded signing

Embedded recipients sign inside your own application through an embed link and receive no emails
from PDFGate. Mark the recipient as `embedded` when creating the envelope, send the envelope, then
create an embed link when the signer is ready.

Each recipient is given either as `email` and `name` or as the `recipientId` of a stored recipient
(see [Manage recipients](#manage-recipients)) — never both.

```java
// 1. Create an envelope with an embedded recipient.
CreateEnvelopeParams createParams = CreateEnvelopeParams.builder()
    .requesterName("John Doe")
    .documents(Collections.singletonList(
        EnvelopeDocument.builder()
            .sourceDocumentId(documentId)
            .name("Employment Agreement")
            .recipients(Collections.singletonList(
                EnvelopeRecipient.builder()
                    .email("anna@example.com")
                    .name("Anna Smith")
                    .embedded(true) // no emails; signing happens in your app
                    .build()
            ))
            .build()
    ))
    .build();

PDFGateEnvelope envelope = client.createEnvelope(createParams);

// 2. Send the envelope. Embedded recipients are not emailed.
client.sendEnvelope(SendEnvelopeParams.builder()
    .id(envelope.getId())
    .build());

// 3. Create an embed link when the signer is ready. The envelope must be
// in_progress, and the link expires after 10 minutes — one link per signing session.
EnvelopeDocumentResponse document = envelope.getDocuments().get(0);
EnvelopeRecipientResponse recipient = document.getRecipients().get(0);

PdfGateEmbedLinkResponse embedLink = client.createEmbedLink(CreateEmbedLinkParams.builder()
    .id(envelope.getId())
    .documentId(document.getSourceDocumentId())
    .recipientId(recipient.getRecipientId().get())
    .returnUrl("https://example.com/signing-done?session=abc")
    .build());

// 4. Load embedLink.getUrl() in an iframe in your application.
```

When the signing session ends, the iframe redirects to `returnUrl` with `event`
(`signing_complete`, `voided`, `expired`, or `not_found`), `envelopeId`, `documentId`, and
`recipientId` appended as query parameters. Existing query parameters on `returnUrl` are preserved.

## Change an envelope recipient

Replace a recipient who has not signed with another recipient, on an envelope in `created` or
`in_progress` status. A recipient who has signed a document cannot be changed on that document. The
new recipient is an existing recipient and must be different from the one being replaced, so create
a new person with `createRecipient` first. The new recipient keeps the role, fields and signing
order of the previous one.

```java
PdfGateRecipientResponse newRecipient = client.createRecipient(CreateRecipientParams.builder()
    .email("maria@example.com")
    .name("Maria Jones")
    .build());

PDFGateEnvelope envelope = client.changeEnvelopeRecipient(ChangeEnvelopeRecipientParams.builder()
    .id(envelopeId)
    .recipientId(recipientId) // the recipient to replace
    .newRecipientId(newRecipient.getId())
    .documentIds(Collections.singletonList(documentId)) // optional
    .build());

System.out.println(envelope.getDocuments().get(0).getRecipients().get(0).getRecipientId().get());
```

Without `documentIds` the change applies to every document of the envelope that the recipient has
not signed. The change applies to all of the documents or to none. An embedded recipient stays
embedded, and embed links created before the change stop working, so always create a new link with
`createEmbedLink` and the `recipientId` of the new recipient. Each changed document triggers the
`envelope.recipient.changed` webhook event with `sourceDocumentId`, `newRecipientId` and
`previousRecipientId`.

## Branding

A branding is a logo and an optional colour. An envelope with a branding shows them in its signing
emails, on its signing page and in its audit log, in place of the PDFGate logo and colours.

```java
byte[] logo = Files.readAllBytes(Paths.get("logo.png"));

PdfGateBrandingResponse branding = client.createBranding(CreateBrandingParams.builder()
    .name("Acme Corp")
    .logo(new FileParam("logo.png", logo))
    .primaryColor("#0055d4") // optional
    .isDefault(true) // optional
    .metadata(Collections.singletonMap("brand", "acme")) // optional
    .build());

PDFGateEnvelope envelope = client.createEnvelope(CreateEnvelopeParams.builder()
    .requesterName("John Doe")
    .brandingId(branding.getId())
    .documents(Collections.singletonList(
        EnvelopeDocument.builder()
            .sourceDocumentId(documentId)
            .name("Employment Agreement")
            .recipients(Collections.singletonList(
                EnvelopeRecipient.builder()
                    .email("anna@example.com")
                    .name("Anna Smith")
                    .build()
            ))
            .build()
    ))
    .build());

PdfGateBrandingListResponse brandings = client.listBrandings();
PdfGateBrandingResponse fetched = client.getBranding(GetBrandingParams.builder()
    .id(branding.getId())
    .build());

// Only the values you set change. Set a new `logo` to replace the image.
PdfGateBrandingResponse updated = client.updateBranding(UpdateBrandingParams.builder()
    .id(branding.getId())
    .name("Acme")
    .primaryColor("") // an empty string removes the colour
    .build());

client.deleteBranding(DeleteBrandingParams.builder()
    .id(branding.getId())
    .build());
```

- The logo must be a PNG or JPG file of 200 KB or less. Its width and its height can be up to 2000
  pixels each.
- `primaryColor` is a hex value such as `#0055d4` and must be dark enough for white text.
- The default branding is used for every envelope that is created without a `brandingId`. Call
  `.noBranding(true)` on `CreateEnvelopeParams.builder()` to create an envelope with no branding.
  It sends `"brandingId": null` and wins over a `brandingId`.
- A change to a branding applies to every envelope that uses it, including envelopes that were
  already sent. The address of a replaced logo keeps working. The ending of `logoUrl` follows the
  file type, so it changes when a PNG is replaced with a JPG. The new image can take up to 10
  minutes to appear. When a branding is deleted, those envelopes show the PDFGate logo and colours
  again.

## Signing templates

A signing template holds one or more documents with their fillable fields and roles, and is sent
for signing more than once. You create the template once from stored documents and create an
envelope from it for each set of recipients.

```java
PdfGateSigningTemplate template = client.createSigningTemplate(
    CreateSigningTemplateParams.builder()
        .name("Employment contract")
        .documents(Collections.singletonList(
            SigningTemplateDocument.builder()
                .sourceDocumentId(documentId)
                .name("Contract")
                .build()
        ))
        .metadata(Collections.singletonMap("department", "hr")) // optional
        .build());

// Each document lists its roles, and each role lists its fields.
SigningTemplateDocumentResponse document = template.getDocuments().get(0);
System.out.println(document.getDocumentId());
for (SigningTemplateRoleResponse role : document.getRoles()) {
  System.out.println(role.getName());
}

PDFGateEnvelope envelope = client.createSigningTemplateEnvelope(
    CreateSigningTemplateEnvelopeParams.builder()
        .id(template.getId())
        .requesterName("John Doe")
        .documents(Collections.singletonList(
            SigningTemplateEnvelopeDocument.builder()
                .documentId(document.getDocumentId())
                .recipients(Arrays.asList(
                    EnvelopeRecipient.builder()
                        .role("employee")
                        .email("anna@example.com")
                        .name("Anna Smith")
                        .build(),
                    EnvelopeRecipient.builder()
                        .role("manager")
                        .email("john@example.com")
                        .name("John Doe")
                        .build()
                ))
                .build()
        ))
        .build());
System.out.println(envelope.getTemplate().get().getVersion()); // 1

client.sendEnvelope(SendEnvelopeParams.builder().id(envelope.getId()).build());

PdfGateSigningTemplateListResponse list = client.listSigningTemplates(
    ListSigningTemplatesParams.builder().page(1).limit(20).build());
PdfGateSigningTemplate fetched = client.getSigningTemplate(GetSigningTemplateParams.builder()
    .id(template.getId())
    .build());

// Only the values you set change. `documents` replaces every document of the template.
PdfGateSigningTemplate updated = client.updateSigningTemplate(
    UpdateSigningTemplateParams.builder()
        .id(template.getId())
        .name("Employment contract 2026")
        .build());

client.deleteSigningTemplate(DeleteSigningTemplateParams.builder()
    .id(template.getId())
    .build());
```

- A source document must be a stored document with fillable fields. The template gets its own
  copy, so a later change or deletion of the source document does not change the template.
- The roles of a template document come from the `role` of its fields. A document whose fields have
  no role gets one role named `Recipient 1`.
- `createSigningTemplateEnvelope` takes the parameters of `createEnvelope`, with each document
  named by the `documentId` it has in the template. The request must include every document of the
  template, each recipient needs a `role` of its document, and every role needs exactly one
  recipient.
- The envelope gets its own copy of every document and is created in the `created` status, so it is
  sent with `sendEnvelope`. Its `getTemplate()` holds the ID of the template and the version it had
  when the envelope was created. It is empty on an envelope that was not created from a signing
  template.
- The version goes up by one when an envelope is created after the documents, the roles or the
  fields of the template changed. A template has no version until its first envelope, so
  `getVersion()` is empty.
- `listSigningTemplates()` without parameters returns the first page of 20. `getSigningTemplates()`
  holds the signing templates of the page, newest first, and `getPagination()` holds the page, the
  limit and the totals.
- Signing templates built in the dashboard are returned by these methods too.

## Manage recipients

Store recipients once and reuse them across envelopes by passing their `recipientId` instead of
`email` and `name`. Emails are not unique — every `createRecipient` call creates a new recipient —
and the email is stored lowercased and cannot be changed afterwards.

```java
// Create a stored recipient.
PdfGateRecipientResponse recipient = client.createRecipient(CreateRecipientParams.builder()
    .email("anna@example.com")
    .name("Anna Smith")
    .metadata(Collections.singletonMap("customerId", "cus_123"))
    .build());

// List stored recipients by email (case-insensitive, oldest first).
PdfGateRecipientListResponse recipients = client.listRecipients(ListRecipientsParams.builder()
    .email("anna@example.com")
    .build());

// Retrieve a stored recipient.
PdfGateRecipientResponse fetched = client.getRecipient(GetRecipientParams.builder()
    .id(recipient.getId())
    .build());

// Update a stored recipient (email is immutable). Existing envelopes are not
// affected: they keep the recipient name they were created with.
PdfGateRecipientResponse updated = client.updateRecipient(UpdateRecipientParams.builder()
    .id(recipient.getId())
    .name("Anna Smith-Jones")
    .build());

// Delete a stored recipient.
client.deleteRecipient(DeleteRecipientParams.builder()
    .id(recipient.getId())
    .build());
```

Deleting a recipient removes its personal data from the directory; envelopes already sent are not
affected. A recipient with an active stored signature or a pending enrolment cannot be deleted until
the signature is removed.

To use a stored recipient in an envelope, pass its id instead of `email` and `name`:

```java
EnvelopeRecipient.builder()
    .recipientId(recipient.getId())
    .build();
```

## Automatic signing

A recipient can store a reusable signature once, and later envelopes apply it on their behalf with
no signing session. Request the enrolment, and PDFGate emails the recipient a link where they verify
their email with a one-time code, accept the authorization text and type, draw or upload their
signature. The link is valid for 7 days.

```java
PdfGateRecipientResponse pending = client.requestRecipientSignature(
    RequestRecipientSignatureParams.builder()
        .id(recipient.getId())
        .build());
System.out.println(pending.getSignature().get().getStatus()); // PENDING

// Once the recipient completes the enrolment (webhook event
// `recipient.signature.enrolled`), the signature is active.
PdfGateRecipientResponse enrolled = client.getRecipient(GetRecipientParams.builder()
    .id(recipient.getId())
    .build());
PdfGateRecipientStoredSignature signature = enrolled.getSignature().get();
System.out.println(signature.getStatus()); // ACTIVE
System.out.println(signature.getImage().orElse(null)); // PNG data URL

// Sign automatically: the recipient is signed at send, or when their turn
// in the signing order comes. No signing email is sent.
PDFGateEnvelope envelope = client.createEnvelope(CreateEnvelopeParams.builder()
    .requesterName("HR")
    .documents(Collections.singletonList(
        EnvelopeDocument.builder()
            .sourceDocumentId(documentId)
            .name("Employment Agreement")
            .recipients(Arrays.asList(
                EnvelopeRecipient.builder()
                    .email("anna@example.com")
                    .name("Anna Smith")
                    .role("employee")
                    .signingOrder(1)
                    .build(),
                EnvelopeRecipient.builder()
                    .recipientId(recipient.getId())
                    .role("ceo")
                    .signingOrder(2)
                    .autoSign(true)
                    .build()
            ))
            .build()
    ))
    .build());

// Remove the stored signature or cancel a pending enrolment.
client.removeRecipientSignature(RemoveRecipientSignatureParams.builder()
    .id(recipient.getId())
    .build());
```

The `PdfGateRecipientStoredSignature` returned by `getSignature()` carries `getStatus()`
(`StoredSignatureStatus.PENDING`, `ACTIVE` or `REVOKED`), `getRequestedAt()`,
`getAdoptionMethod()` (`SignatureAdoptionMethod.TYPE_SIGNATURE`, `DRAW_SIGNATURE` or
`UPLOAD_SIGNATURE`), `getEnrolledAt()`, `getRevokedAt()`, `getLastUsedAt()` and `getUseCount()`.
The `getImage()` data URL is returned by `getRecipient` only while the signature is active.
Removing an active signature fires the `recipient.signature.revoked` webhook event, and envelopes
already waiting on it fall back to a signing link emailed to the recipient. The audit log records
every automatic signature with the enrolment details.

## Verify a webhook signature

```java
byte[] rawPayload = requestBodyBytes;
String signatureHeader = request.getHeader("x-pdfgate-signature");

PdfGateWebhooks.verifySignature("whsecret_123", signatureHeader, rawPayload);
```

## Extract PDF form fields values

```java
String htmlForm = "<form>"
    + "<input type='text' name='first_name' value='John'/>"
    + "<input type='text' name='last_name' value='Doe'/>"
    + "</form>";

GeneratePdfParams generateParams = GeneratePdfParams.builder()
    .html(htmlForm)
    .enableFormFields(true)
    .build();

PdfGateDocument document = client.generatePdf(generateParams);
String documentId = document.getId();

ExtractPdfFormDataParams extractParams = ExtractPdfFormDataParams.builder()
    .documentId(documentId)
    .build();

JsonObject response = client.extractPdfFormData(extractParams);
```

# Webhooks

Each webhook request includes an `x-pdfgate-signature` header. Verify this header against the raw
request body to confirm the request came from PDFGate and was not modified in transit.

Use `PdfGateWebhooks.verifySignature(...)` with your webhook secret, the header value, and the raw
request payload exactly as received. Verification succeeds if at least one `v1` signature in the
header matches the expected HMAC-SHA256 digest and the timestamp is within 5 minutes.

```java
import com.pdfgate.PdfGateWebhookVerificationException;
import com.pdfgate.PdfGateWebhooks;

try {
  PdfGateWebhooks.verifySignature(webhookSecret, signatureHeader, rawPayload);
  // process webhook
} catch (PdfGateWebhookVerificationException e) {
  // reject webhook
}
```

# Development

## Formattin & Linting

The project uses [checkstyle](https://checkstyle.sourceforge.io) with the Google checks. You
can find the XML in the repo root.

## Tests

Integration tests:

```sh
./gradlew test --tests "com.pdfgate.PdfGateTest"
```

Acceptance tests hit the PDFGate API so they are slower, and require an API key that is expected to be set as an env var
named `PDFGATE_API_KEY`. You can set it on your Bash/zsh/fish profile or inline as in:

```sh
PDFGATE_API_KEY="test_123" ./gradlew test --tests "com.pdfgate.PdfGateAcceptanceTest"
```

# Support

📧 Email: support@pdfgate.com<br>
📘 Docs: https://pdfgate.com/documentation

## License

`pdfgate-sdk-java` is distributed under the terms of the [MIT](https://spdx.org/licenses/MIT.html) license.
