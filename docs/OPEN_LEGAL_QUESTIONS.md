# OPEN LEGAL QUESTIONS - Intelligent Tax Decision System

## Document Purpose
This document tracks all legal ambiguities and uncertainties encountered during implementation. No uncertain rule should be implemented without resolution.

---

## Question ID: Q001
**Topic**: Form 10-IEA Filing Deadline for AY 2024-25

**Question**: What is the exact deadline for filing Form 10-IEA to opt-out of new regime for AY 2024-25?

**Context**: The system needs to inform users about regime selection deadlines.

**Research Conducted**:
- Checked Income Tax Act provisions
- Checked Notification G.S.R. 308(E) dated 05.04.2023

**Current Understanding**: Form 10-IEA must be filed on or before the due date of filing return under Section 139(1).

**Uncertainty Level**: MEDIUM

**Required Resolution**: 
- Confirm exact due date applicability
- Verify if belated filing affects regime election

**Source Reference**: Section 115BAC(6), Notification G.S.R. 308(E)

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q002
**Topic**: Business Income Taxpayer Regime Lock-in

**Question**: Can a business income taxpayer with no business income in a given year opt-out of new regime?

**Context**: The system needs to handle taxpayers with business income history but no current business income.

**Research Conducted**:
- Section 115BAC(5) refers to taxpayers having business income
- Unclear if "having" refers to current year or historical

**Current Understanding**: Once opted in, business income taxpayers cannot opt-out in subsequent years IF they have business income.

**Uncertainty Level**: HIGH

**Required Resolution**:
- Clarify if "having business income" means current year or any year
- Determine rules for years with zero business income

**Source Reference**: Section 115BAC(5)

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q003
**Topic**: Marginal Relief Calculation Precision

**Question**: What is the exact mathematical formulation for marginal relief calculation at each surcharge threshold?

**Context**: The system needs to compute marginal relief accurately at 50L, 1Cr, 2Cr, and 5Cr thresholds.

**Research Conducted**:
- Found general description in various sources
- No explicit formula found in primary Act text

**Current Understanding**: Marginal relief = Tax with surcharge - (Tax at threshold + Income above threshold)

**Uncertainty Level**: MEDIUM

**Required Resolution**:
- Official formula or algorithm
- Handling of cess in marginal relief calculation

**Source Reference**: Finance Act provisions on surcharge

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q004
**Topic**: 80CCD(2) Employer Contribution in New Regime

**Question**: What is the exact limit for employer contribution to NPS under Section 80CCD(2) in new regime?

**Context**: Central Government employees get enhanced deduction, but limits for private sector need clarification.

**Research Conducted**:
- Section 80CCD(2) text reviewed
- Amendment history checked

**Current Understanding**:
- Private sector: Up to 10% of salary
- Central Government: Up to 14% of salary

**Uncertainty Level**: LOW

**Required Resolution**:
- Confirm if 14% applies to all government employees or only Central Government
- State government applicability

**Source Reference**: Section 80CCD(2) as amended

**Status**: IMPLEMENTED WITH NOTE - Verified for Central vs Private distinction

---

## Question ID: Q005
**Topic**: Section 80EEA - Housing Loan Interest (First-time Buyers)

**Question**: Is Section 80EEA (additional housing loan interest deduction) still applicable for AY 2024-25?

**Context**: The section had sunset clause in earlier Finance Acts.

**Research Conducted**:
- Sunset clause reviewed
- Extension notifications searched

**Current Understanding**: Section extended multiple times, currently uncertain status for AY 2024-25.

**Uncertainty Level**: HIGH

**Required Resolution**:
- Current applicability for AY 2024-25 and AY 2025-26
- Eligibility conditions

**Source Reference**: Section 80EEA and related notifications

**Status**: PENDING - MARKED AS NOT IMPLEMENTED IN V1

---

## Question ID: Q006
**Topic**: Agricultural Income and Tax Computation

**Question**: How should agricultural income be handled for tax computation purposes?

**Context**: Agricultural income is exempt but affects tax slab rate computation for non-agricultural income.

**Research Conducted**:
- Section 10(1) provides exemption
- Partial integration rules exist for high non-agricultural income

**Current Understanding**:
- If non-agricultural income > basic exemption + ₹2,50,000, partial integration applies
- Complex computation involving averaging

**Uncertainty Level**: HIGH

**Required Resolution**:
- Official partial integration formula
- Applicability thresholds

**Source Reference**: Section 10(1), related computation rules

**Status**: PENDING - MARKED AS NOT IMPLEMENTED IN V1

---

## Question ID: Q007
**Topic**: Standard Deduction for Pensioners

**Question**: Can pensioners claim standard deduction of ₹50,000?

**Context**: Pension is taxable under "Salaries" head, but standard deduction applicability to pensioners is sometimes questioned.

**Research Conducted**:
- Section 16(ia) text reviewed
- CBDT clarifications reviewed

**Current Understanding**: Pensioners can claim standard deduction as pension is taxable under "Salaries".

**Uncertainty Level**: LOW

**Required Resolution**:
- Confirm official CBDT clarification if available

**Source Reference**: Section 16(ia), CBDT Circulars

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q008
**Topic**: Section 80TTA vs 80TTB for Senior Citizens

**Question**: Can senior citizens claim both 80TTA (savings interest) and 80TTB (deposit interest), or is 80TTB exclusive?

**Context**: 80TTB provides higher deduction for senior citizens on interest income.

**Research Conducted**:
- Section 80TTB text reviewed
- Section 80TTA exclusion clause reviewed

**Current Understanding**: 80TTB is exclusive - if claimed, 80TTA cannot be claimed for same interest.

**Uncertainty Level**: LOW

**Required Resolution**:
- Confirm mutual exclusivity
- Applicable interest types for each section

**Source Reference**: Section 80TTB(3)

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q009
**Topic**: Income from House Property - Self-Occupied Loss Set-off

**Question**: Can loss from self-occupied house property (interest deduction) be set-off against salary income? What is the limit?

**Context**: Interest on housing loan for self-occupied property is deductible up to ₹2,00,000.

**Research Conducted**:
- Section 24(b) reviewed
- Set-off rules under Section 71 reviewed

**Current Understanding**:
- Maximum loss set-off against other heads: ₹2,00,000 per year
- Unabsorbed loss can be carried forward for 8 years

**Uncertainty Level**: MEDIUM

**Required Resolution**:
- Confirm ₹2,00,000 limit
- Carry forward rules verification

**Source Reference**: Section 24(b), Section 71, Section 71B

**Status**: PENDING SOURCE VERIFICATION

---

## Question ID: Q010
**Topic**: Section 80GG - Rent Deduction for Non-Salaried

**Question**: What are the exact conditions and calculation for Section 80GG (rent paid deduction for those not receiving HRA)?

**Context**: Self-employed or those without HRA can claim rent deduction under 80GG.

**Research Conducted**:
- Section 80GG text reviewed
- Conditions: Not receiving HRA, no self-occupied property at work location

**Current Understanding**: Least of:
- ₹60,000 per year (₹5,000/month)
- Rent paid minus 10% of total income
- 25% of total income

**Uncertainty Level**: MEDIUM

**Required Resolution**:
- Confirm calculation formula
- "Total income" definition for this purpose

**Source Reference**: Section 80GG

**Status**: PENDING - MARKED AS NOT IMPLEMENTED IN V1

---

## Implementation Decision Log

| Question ID | Decision | Rationale | Date |
|-------------|----------|-----------|------|
| Q005 | NOT IMPLEMENTED | Sunset status uncertain, will not implement 80EEA in V1 | 2026-04-21 |
| Q006 | NOT IMPLEMENTED | Complex partial integration, beyond V1 scope | 2026-04-21 |
| Q010 | NOT IMPLEMENTED | Requires detailed income definition, postponed to V2 | 2026-04-21 |

---

## Resolution Workflow

1. **Identification**: Legal uncertainty identified during implementation
2. **Documentation**: Added to this file with Q number
3. **Research**: Attempt to resolve using official sources only
4. **Decision**:
   - If resolved: Update LEGAL_SOURCES.md, mark as RESOLVED
   - If cannot resolve: Mark as NOT IMPLEMENTED, remove from scope
   - If pending: Keep in OPEN state, revisit before release
5. **Review**: Quarterly review of all open questions

---

## Contact for Resolution

For questions requiring official clarification:
- **CBDT Helpline**: 1800 103 0025 / 1800 419 0025
- **Aaykar Sampark Kendra**: 0124-2438000
- **Email**: contactus@incometax.gov.in

---

**Document Version**: 1.0
**Last Updated**: 2026-04-21
**Total Open Questions**: 10
**Resolved**: 0
**Not Implemented**: 3
**Pending Verification**: 7
