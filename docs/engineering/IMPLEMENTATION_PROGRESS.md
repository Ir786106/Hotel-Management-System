# Phase 2 implementation progress

Baseline: published main `b97ccc47ef435f7e95b123e8b010b7a12e03a957`, 54/100 and HOLD. Development branch: `feature/phase-2-enterprise-modernization`.

## Active milestone — guest and financial integrity

- V003 adds a folio, receipt ledger, one invoice per settled stay and nightly invoice lines. Opening deposits are receipts, separate from later payments and issued totals. V001 and V002 retain their original contents.
- V005 records administrator-authorized, capped refunds for open folio credits, with original receipt reference, reason and idempotency key.
- V004 adds independent guest IDs and associates new guest visits with generated stay references. A check-in transaction writes the allocation, stay, guest link and opening folio together.
- Checkout collects recorded payments against the folio and requires exact settlement. The finance screen groups deposits, payments, issued invoices and open balances by currency.
- The development rules use the workstation's local date and a two-decimal folio currency selected with HMS_CURRENCY. The nightly rate is captured at arrival. Elapsed nights have a one-night minimum. A transfer does not reprice the folio.
- There is no automatic import of ambiguous historical guests, rates or deposits. Older stays lacking a folio require reconciliation before financial closure.

Run Maven verify or the Windows PowerShell smoke suite. To replay MySQL, run scripts/test-mysql-portable.ps1 with the verified MySQL archive and Maven toolchain, or run scripts/test-fixture.sh with Docker and Maven.

## Remaining phases

Implement the migration reconciliation workflow and approved policies for currency, business date, taxes, adjustments, post-checkout refunds and recognition. Continue with reservation amendments and operational rules, finer permissions, audit history, administration flows, remaining screens and reports. Repeat backup, accessibility, large-data and Windows installation checks. Public publication and binary release require owner approval.
