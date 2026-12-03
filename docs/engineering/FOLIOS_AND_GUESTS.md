# Phase 2 folios and guest identities

```mermaid
erDiagram
    GUEST_PROFILE ||--o{ GUEST_STAY : links
    CUSTOMER ||--o| GUEST_STAY : retains_compatible_key
    CUSTOMER ||--o| STAY_FOLIO : owns
    STAY_FOLIO ||--o{ FOLIO_RECEIPT : records
    FOLIO_RECEIPT ||--o{ FOLIO_REFUND : credits
    STAY_FOLIO ||--o| STAY_INVOICE : settles
    STAY_INVOICE ||--|{ INVOICE_NIGHT : itemizes
```

New check-ins generate a stay number independently of the normalized issuing country, document type and document reference. The operator must use a consistent issuing-country name and document type to identify a return visit. Existing stay keys and source columns are retained. Historical document mappings require explicit reconciliation. Limit database access to identity tables and apply a reviewed retention policy before production.

## Money and dates

- New stays capture one nightly rate at check-in. Later room-price edits and transfers leave it intact. The nightly charge is the captured rate multiplied by the number of local-date nights elapsed, with a one-night minimum. The property timezone and date-rollover policy require operational approval.
- Folios record a two-decimal development currency via HMS_CURRENCY, which defaults to USD. Set an approved currency before any operational use. Grouped summaries keep separate currencies separate. The application uses BigDecimal and rejects input that requires rounding.
- Check-in receipts record deposits. Front-desk staff record subsequent externally received payments with stable references. Duplicate submissions with matching data reuse the recorded entry. An inconsistent repeat fails.
- Administration can record an already returned payment against its original receipt and the remaining credit on an open folio. The appended refund records the administrator, reason and external reference. The application caps the amount and does not process money with a payment provider.
- Checkout revalidates an exact-zero balance. In one transaction it issues a unique numbered invoice and nightly lines, closes the stay, and releases the room as dirty. Charges, receipts, refunds and issued totals are separate. Issued totals are not evidence of accounting recognition or taxable revenue.

Historical stays with no folio cannot be settled automatically. V003 through V005 add tables without guessing historical rates, payment receipts or identity associations. Use the [database guide](DATABASE.md) for synthetic setup.

## Release limits

Variable nightly rates, taxes, discounts, service charges, post-checkout corrections, invoice printing, receipt printing, expenses, formal reconciliation periods and multi-currency rules remain open. The refund path only handles open-folio credits. Review database grants to constrain direct changes to financial tables. Application append-only behavior does not protect against privileged database edits.
