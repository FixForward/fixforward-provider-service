# Internal Provider Matching Read Contract

This contract supports Matching Service R3.5. It is an internal, read-only service API.

## Endpoint
`GET /internal/v1/matching/providers?productCategoryId={uuid}&city={city}&state={state}&postalCode={postalCode}&availableAt={ISO-8601}`

Required OAuth2 scope: `matching.read`. It must be authorised by service identity scope, not provider-owner/admin roles. No customer/provider mutations are exposed.

## Response
```json
[{
  "providerId":"uuid",
  "providerName":"string",
  "active":true,
  "verificationStatus":"VERIFIED",
  "supportedProductCategoryIds":["uuid"],
  "serviceAreas":[{"city":"string","state":"string","postalCode":"string|null"}],
  "technicians":[{
    "technicianId":"uuid",
    "active":true,
    "skills":[{"name":"string","expertiseLevel":"BEGINNER|INTERMEDIATE|ADVANCED|EXPERT","yearsExperience":0}],
    "available":true,
    "availabilityCheckedAt":"ISO-8601"
  }],
  "feedback":{"averageRating":0.0,"reviewCount":0}
}]
```

## Data ownership and required work
- Provider and technician identity/active state, skills, service areas, verification and availability come from Provider Service's own persisted records.
- Add provider-supported product categories as a first-class provider-owned relationship; do not infer category support from technician skill text.
- Evaluate weekly availability and date-specific exceptions at `availableAt` using the provider's configured business timezone. Return the evaluation instant and timezone.
- Feedback is not currently owned by Provider Service. Until a trusted feedback source is integrated, return `feedback: null`; Matching Service must not invent a rating.
- Exclude or mark inactive providers/technicians consistently; never disclose owner email, phone, identity documents or private fields in this response.

## Security
- OAuth2 client-credentials token, validated by issuer/signature/expiry.
- Required authority: `SCOPE_matching.read`.
- Bounded request handling; no database access from Matching Service.
- Secrets are supplied from environment/secret manager only.

## Compatibility
This endpoint is additive and does not replace provider-owner APIs. The response schema is versioned by the `/v1` path.