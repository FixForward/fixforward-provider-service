# Internal Provider Matching Read Contract

This contract supports Matching Service R3.5. It is a read-only API restricted to trusted service identities.

## Endpoint
`GET /internal/v1/matching/providers?productCategoryId={uuid}&city={city}&state={state}&postalCode={postalCode}&availableAt={ISO-8601}`

Required OAuth2 authority: `SCOPE_matching.read`. The endpoint is authorised by service identity scope, not provider-owner/admin roles. No customer/provider mutations are exposed.

## Response
The response contains provider ID/name, active and verification state, explicitly configured supported product category IDs, service areas, and technician IDs with active state, skills, expertise, experience, availability, evaluation instant and configured IANA timezone. `feedback` is always `null` until a trusted feedback source is integrated.

The response does not expose owner email, phone, identity documents, technician contact details or other private fields.

## Data ownership and evaluation
- Provider and technician identity/active state, skills, service areas, verification and availability come from Provider Service's persisted records.
- Provider-supported product categories are stored in the first-class `provider_supported_product_categories` relationship. Product category identifiers are external Product Service IDs; no cross-service database foreign key is created.
- Candidate providers must have the requested category and an active service area matching city/state. A service area with no postal code covers the requested postal codes; otherwise the postal code must match when supplied.
- Weekly availability is evaluated using ISO weekday and local time in the technician's configured IANA timezone.
- A date-specific `UNAVAILABLE` exception overrides the weekly schedule. `CUSTOM_HOURS` replaces the weekly schedule for that date.
- Missing or invalid timezone/schedule data fails closed as unavailable.
- Feedback is not currently owned by Provider Service. Matching must not infer or invent a rating.

## Security
OAuth2 client-credentials tokens must be validated by the configured JWT decoder and contain the `matching.read` scope in `scope` or `scp`. The endpoint requires `SCOPE_matching.read`. Secrets are supplied from environment/secret manager only.

## Compatibility
This endpoint is additive and does not replace provider-owner APIs. The response schema is versioned by the `/v1` path.
