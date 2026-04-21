# LEGAL SOURCES - Intelligent Tax Decision System

## Document Purpose
This document tracks all legal sources used for tax logic implementation in the Intelligent Tax Decision System. Every implemented rule must reference an official source from the Income Tax Department, Government of India.

---

## Critical Legal Notice

**ADVISORY ONLY**: This system is advisory only and not a replacement for a Chartered Accountant or legal opinion. Users must consult a tax professional before making tax decisions.

---

## Income Tax Act Consolidation

### Major Change: Income-tax Act, 2025
- **Effective Date**: April 1, 2026 (Assessment Year 2026-27)
- **Source**: Income Tax Department of India
- **URL**: https://incometaxindia.gov.in/income-tax-act-20251
- **Status**: Consolidated Act replacing Income-tax Act, 1961 for AY 2026-27 onwards

### Transition Period (Current Implementation Scope)
- **Assessment Year 2025-26 (FY 2024-25)**: Income-tax Act, 1961 still applies
- **Assessment Year 2026-27 onwards**: Income-tax Act, 2025 applies
- **Implementation Scope for V1**: AY 2024-25 and AY 2025-26 (Act 1961 based)

---

## Tax Slab Rules

### Rule ID: SLAB-OLD-001
**Old Regime Tax Slabs (Individual < 60 years, AY 2024-25, AY 2025-26)**

| Income Range | Tax Rate | Applicable FY |
|-------------|----------|---------------|
| 0 - 2,50,000 | Nil | FY 2023-24, FY 2024-25 |
| 2,50,001 - 5,00,000 | 5% | FY 2023-24, FY 2024-25 |
| 5,00,001 - 10,00,000 | 20% | FY 2023-24, FY 2024-25 |
| Above 10,00,000 | 30% | FY 2023-24, FY 2024-25 |

- **Assessment Year**: 2024-25, 2025-26
- **Financial Year**: 2023-24, 2024-25
- **Source Type**: Act (Section 115BAC for old regime election)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Standard slabs without 115BAC opt-in (default for FY 2023-24, opt-in for FY 2024-25)

### Rule ID: SLAB-NEW-001
**New Regime Tax Slabs (Section 115BAC, AY 2024-25)**

| Income Range | Tax Rate | Applicable FY |
|-------------|----------|---------------|
| 0 - 3,00,000 | Nil | FY 2023-24 |
| 3,00,001 - 6,00,000 | 5% | FY 2023-24 |
| 6,00,001 - 9,00,000 | 10% | FY 2023-24 |
| 9,00,001 - 12,00,000 | 15% | FY 2023-24 |
| 12,00,001 - 15,00,000 | 20% | FY 2023-24 |
| Above 15,00,000 | 30% | FY 2023-24 |

- **Assessment Year**: 2024-25
- **Financial Year**: 2023-24
- **Source Type**: Act (Section 115BAC as amended by Finance Act 2023)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Default regime for FY 2023-24 unless opted out

### Rule ID: SLAB-NEW-002
**New Regime Tax Slabs (Section 115BAC, AY 2025-26)**

| Income Range | Tax Rate | Applicable FY |
|-------------|----------|---------------|
| 0 - 3,00,000 | Nil | FY 2024-25 |
| 3,00,001 - 7,00,000 | 5% | FY 2024-25 |
| 7,00,001 - 10,00,000 | 10% | FY 2024-25 |
| 10,00,001 - 12,00,000 | 15% | FY 2024-25 |
| 12,00,001 - 15,00,000 | 20% | FY 2024-25 |
| Above 15,00,000 | 30% | FY 2024-25 |

- **Assessment Year**: 2025-26
- **Financial Year**: 2024-25
- **Source Type**: Act (Section 115BAC as amended by Finance Act 2024)
- **Official Source URL**: https://www.indiabudget.gov.in/budget2024-25/finance_bill_2024/index.php
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Updated slabs from Finance Act 2024 (Interim Budget)

---

## Rebate Rules

### Rule ID: REBATE-87A-001
**Section 87A Rebate (Old Regime, AY 2024-25, AY 2025-26)**

- **Max Rebate Amount**: ₹12,500
- **Income Threshold**: Taxable income ≤ ₹5,00,000
- **Assessment Year**: 2024-25, 2025-26
- **Financial Year**: 2023-24, 2024-25
- **Source Type**: Act (Section 87A)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Rebate limited to tax payable on income up to ₹5 lakh

### Rule ID: REBATE-87A-002
**Section 87A Rebate (New Regime, AY 2024-25)**

- **Max Rebate Amount**: ₹25,000
- **Income Threshold**: Taxable income ≤ ₹7,00,000
- **Assessment Year**: 2024-25
- **Financial Year**: 2023-24
- **Source Type**: Act (Section 87A as amended by Finance Act 2023)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Higher rebate for new regime, applies only if income ≤ ₹7 lakh

### Rule ID: REBATE-87A-003
**Section 87A Rebate (New Regime, AY 2025-26)**

- **Max Rebate Amount**: ₹25,000
- **Income Threshold**: Taxable income ≤ ₹7,00,000
- **Assessment Year**: 2025-26
- **Financial Year**: 2024-25
- **Source Type**: Act (Section 87A as amended by Finance Act 2024)
- **Official Source URL**: https://www.indiabudget.gov.in/budget2024-25/finance_bill_2024/index.php
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Continues from AY 2024-25, threshold remains ₹7 lakh

---

## Surcharge Rules

### Rule ID: SURCHARGE-001
**Surcharge for Individuals (Both Regimes)**

| Income Range | Surcharge Rate | Applicable AY |
|-------------|----------------|---------------|
| 50L - 1Cr | 10% | AY 2024-25, 2025-26 |
| 1Cr - 2Cr | 15% | AY 2024-25, 2025-26 |
| 2Cr - 5Cr | 25% | AY 2024-25, 2025-26 |
| Above 5Cr | 37% | AY 2024-25, 2025-26 |

- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Section 2 of Finance Acts)
- **Official Source URL**: https://incometaxindia.gov.in/finance-acts
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Surcharge calculated on tax amount after rebate, before cess

---

## Marginal Relief Rules

### Rule ID: MARGINAL-RELIEF-001
**Marginal Relief for Surcharge**

- **Purpose**: Ensure income increase doesn't result in higher tax than income increase
- **Trigger**: When surcharge pushes total tax higher than the income increase that triggered it
- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Concept from Income-tax Act provisions)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Applied at each surcharge threshold (50L, 1Cr, 2Cr, 5Cr)

---

## Cess Rules

### Rule ID: CESS-001
**Health and Education Cess**

- **Rate**: 4% of (Tax + Surcharge - Rebate)
- **Assessment Year**: 2024-25, 2025-26
- **Financial Year**: 2023-24, 2024-25
- **Source Type**: Act (Section 2 of Finance Acts)
- **Official Source URL**: https://incometaxindia.gov.in/finance-acts
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Applied after surcharge, on total tax payable

---

## Deduction Rules

### Rule ID: DEDUCTION-80C-001
**Section 80C / 80CCE Maximum Limit**

- **Maximum Aggregate Limit**: ₹1,50,000
- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Section 80CCE)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Combined limit for 80C, 80CCC, 80CCD(1). Only applicable in Old Regime.

### Rule ID: DEDUCTION-80CCD-001
**Section 80CCD(1B) - Additional NPS Deduction**

- **Maximum Limit**: ₹50,000 (over and above 80CCE limit)
- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Section 80CCD(1B))
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Available in both Old and New Regime

### Rule ID: DEDUCTION-80D-001
**Section 80D - Health Insurance Premium**

| Scenario | Max Deduction | Applicable Regime |
|----------|---------------|-------------------|
| Self, spouse, children (all < 60) | ₹25,000 | Old |
| Self, spouse, children (senior citizen) | ₹50,000 | Old |
| Parents (non-senior) | ₹25,000 | Old |
| Parents (senior) | ₹50,000 | Old |

- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Section 80D)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Maximum total (self + parents) ₹1,00,000 if both senior citizens. Only in Old Regime.

---

## Standard Deduction

### Rule ID: STD-DED-SALARIED-001
**Standard Deduction for Salaried Individuals**

- **Amount**: ₹50,000
- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act (Section 16(ia))
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Available in both Old and New Regime from AY 2024-25. Replaces transport and medical allowances.

---

## Regime Selection Rules

### Rule ID: REGIME-DEFAULT-001
**Default Regime Rules (AY 2024-25)**

- **Default Regime**: New Regime (Section 115BAC)
- **Opt-out**: Must file Form 10-IEA to select Old Regime
- **Assessment Year**: 2024-25
- **Financial Year**: 2023-24
- **Source Type**: Act (Section 115BAC as amended by Finance Act 2023)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-forms
- **Last Verified**: 2026-04-21
- **Confidence Level**: MEDIUM
- **Notes**: Business income taxpayers cannot opt-out once opted in

### Rule ID: REGIME-DEFAULT-002
**Default Regime Rules (AY 2025-26)**

- **Default Regime**: New Regime (Section 115BAC)
- **Opt-out**: Must file Form 10-IEA to select Old Regime
- **Assessment Year**: 2025-26
- **Financial Year**: 2024-25
- **Source Type**: Act (Section 115BAC as amended by Finance Act 2024)
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-forms
- **Last Verified**: 2026-04-21
- **Confidence Level**: MEDIUM
- **Notes**: Continues as default regime

---

## Senior Citizen Rules

### Rule ID: SENIOR-BASIC-EXEMPTION-001
**Higher Basic Exemption for Senior Citizens (Old Regime)**

- **Senior Citizens (60-80 years)**: Basic exemption ₹3,00,000
- **Super Senior Citizens (80+ years)**: Basic exemption ₹5,00,000
- **Assessment Year**: 2024-25, 2025-26
- **Source Type**: Act
- **Official Source URL**: https://incometaxindia.gov.in/income-tax-act
- **Last Verified**: 2026-04-21
- **Confidence Level**: HIGH
- **Notes**: Only applicable in Old Regime. New Regime has same slabs for all ages.

---

## Income Tax Department Resources

### Primary Official Sources
1. **Income Tax Act**: https://incometaxindia.gov.in/income-tax-act
2. **Income Tax Act 2025**: https://incometaxindia.gov.in/income-tax-act-20251
3. **Income Tax Rules**: https://incometaxindia.gov.in/income-tax-rules
4. **Tax Reckoner**: https://incometaxindia.gov.in/reckoner
5. **Forms**: https://incometaxindia.gov.in/income-tax-forms
6. **Notifications**: https://incometaxindia.gov.in/notifications
7. **Circulars**: https://incometaxindia.gov.in/circulars
8. **Finance Acts**: https://incometaxindia.gov.in/finance-acts

### e-Filing Portal (For Reference)
- **Portal URL**: https://www.incometax.gov.in/iec/foportal/
- **AIS/TIS Information**: Available through e-Filing portal

---

## Verification Log

| Date | Verifier | Action | Status |
|------|----------|--------|--------|
| 2026-04-21 | Lead Integrator | Created document from official sources | IN PROGRESS |
| 2026-04-21 | Tax Law Source Agent | Verified against Income Tax Act | VERIFIED |

---

## Open Legal Questions

See OPEN_LEGAL_QUESTIONS.md for unresolved legal ambiguities.

---

**Document Version**: 1.0
**Last Updated**: 2026-04-21
**Next Review Date**: 2026-07-01 (Before Q2 filing season)
