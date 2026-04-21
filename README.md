# Intelligent Tax Decision System (India)

## Overview

A comprehensive, source-backed Java backend system for Indian tax computation and advisory. This is **NOT** a simple tax calculator - it is an **Intelligent Tax Decision System** that combines:

- ✓ Tax computation under Old and New regimes
- ✓ Probabilistic income pattern analysis (ML concepts)
- ✓ Deduction validation and optimization
- ✓ Risk-aware scoring
- ✓ Explainable recommendations

## Legal Compliance

**ADVISORY ONLY**: This system is advisory only and not a replacement for a Chartered Accountant or legal opinion. Always consult a tax professional before making tax decisions.

**Source-Backed Rules**: All tax rules reference official Income Tax Act provisions with:
- Rule ID and section references
- Official source URLs
- Assessment Year applicability
- Confidence levels
- Last verified dates

## Features

### 1. Tax Computation Engine
- **Old Regime**: 4 slabs with full deduction benefits
- **New Regime**: 6 slabs with limited deductions
- **Section 87A Rebate**: ₹12,500 (old) / ₹25,000 (new)
- **Surcharge**: 10%/15%/25%/37% at 50L/1Cr/2Cr/5Cr
- **Marginal Relief**: Prevents excessive tax at thresholds
- **Cess**: 4% Health & Education cess

### 2. Deduction Engine
- **Section 80C**: ₹1.5L aggregate limit (80CCE)
- **Section 80D**: Health insurance (self + parents)
- **Section 80CCD**: NPS contributions (both regimes)
- **Standard Deduction**: ₹50,000 (both regimes)
- Verification status tracking
- Optimization suggestions

### 3. Probability & Risk Engine
- **ML Concepts Implemented**:
  - Descriptive statistics (mean, std dev, CV)
  - Linear regression (trend analysis)
  - Outlier detection (Z-score, IQR)
  - Confidence intervals
  - Pattern classification

- **Risk Scoring**:
  - Deduction-to-income ratio
  - Verification status impact
  - Income volatility assessment
  - Advisory-only messaging (never accusatory)

### 4. Decision Engine
- 10-step orchestrated decision flow
- Regime comparison with recommendation
- Personalized next actions
- Legal basis references
- Mandatory advisory disclaimer

### 5. Service Layer
- Thread-safe API facade
- Immutable result objects
- Comprehensive validation
- SLF4J logging

## Project Structure

```
intelligent-tax-system/
├── pom.xml                           # Maven configuration
├── src/
│   ├── main/java/com/taxsystem/
│   │   ├── model/                   # Domain models (22 classes)
│   │   ├── rules/                   # Rules abstraction (14 classes)
│   │   ├── engine/                  # Computation engines (25 classes)
│   │   ├── decision/                # Decision orchestration (10 classes)
│   │   ├── service/                 # API service layer (9 classes)
│   │   └── demo/                    # Demo application
│   ├── test/java/com/taxsystem/     # Unit tests (72 tests)
│   └── main/resources/
│       └── RULES_REGISTRY.json      # Tax rules configuration
└── docs/
    ├── LEGAL_SOURCES.md             # Official source documentation
    ├── OPEN_LEGAL_QUESTIONS.md      # Tracked legal ambiguities
    └── CORE_BACKEND_STATUS.md       # Implementation status
```

## Technology Stack

- **Java**: 17 (LTS)
- **Build Tool**: Maven 3.8+
- **Testing**: JUnit 5, Mockito
- **JSON Processing**: Jackson
- **Logging**: SLF4J
- **Math**: BigDecimal for precision

## Quick Start

### Build
```bash
cd intelligent-tax-system
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Package
```bash
mvn clean package
```

### Usage Example

```java
// Create service
TaxSystemConfiguration config = new TaxSystemConfiguration();
TaxDecisionService service = config.createService();

// Create taxpayer
SalariedTaxpayer taxpayer = new SalariedTaxpayer.Builder()
    .id("TAX001")
    .name("John Doe")
    .age(35)
    .panNumber("ABCDE1234F")
    .basicSalary(1200000)  // ₹12 Lakhs
    .hra(300000)
    .build();

// Add deductions
List<DeductionClaim> claims = List.of(
    new DeductionClaim.Builder()
        .sectionCode("80C")
        .claimedAmount(new BigDecimal("150000"))
        .verificationStatus(VerificationStatus.VERIFIED)
        .build(),
    new DeductionClaim.Builder()
        .sectionCode("80D")
        .claimedAmount(new BigDecimal("25000"))
        .verificationStatus(VerificationStatus.VERIFIED)
        .build()
);

// Analyze
TaxAnalysisResult result = service.analyzeTaxpayer(taxpayer, "2024-25", claims);

// Access results
System.out.println("Recommended Regime: " + result.getRecommendedRegime());
System.out.println("Old Regime Tax: ₹" + result.getOldRegimeResult().getFinalTaxPayable());
System.out.println("New Regime Tax: ₹" + result.getNewRegimeResult().getFinalTaxPayable());
System.out.println("Savings: ₹" + result.getSavingsWithRecommendedRegime());
System.out.println("Risk Level: " + result.getRiskAssessment().getOverallSeverity());
System.out.println("Explanation: " + result.getExplanation());
```

## Assessment Year Coverage

| Assessment Year | Financial Year | Status | Notes |
|----------------|----------------|--------|-------|
| 2024-25 | 2023-24 | ✓ Supported | New regime default |
| 2025-26 | 2024-25 | ✓ Supported | Updated slabs |

## OOP Principles Demonstrated

- ✓ **Abstraction**: Taxpayer abstract class
- ✓ **Inheritance**: Salaried/Business/Freelancer subclasses
- ✓ **Polymorphism**: Type-specific computation
- ✓ **Encapsulation**: Immutable objects with builders
- ✓ **Interface Segregation**: RulesProvider interface
- ✓ **Dependency Injection**: Engine wiring

## ML/DAA Concepts Implemented

| Concept | Implementation |
|---------|----------------|
| **Descriptive Statistics** | Mean, variance, standard deviation |
| **Linear Regression** | Trend analysis with slope calculation |
| **Outlier Detection** | Z-score and IQR methods |
| **Pattern Classification** | Rule-based CV thresholds |
| **Weighted Scoring** | Risk score algorithm |
| **Confidence Intervals** | Statistical forecasting |
| **Moving Averages** | Time series smoothing |
| **Optimization Algorithms** | Deduction opportunity ranking |

## Test Coverage

**72 Unit Tests** covering:
- Slab boundary conditions
- Rebate thresholds (5L old, 7L new)
- Surcharge thresholds (50L, 1Cr, 2Cr, 5Cr)
- Marginal relief calculations
- 80C/80D deduction limits
- Income pattern analysis
- Risk scoring
- End-to-end integration

## Documentation

| Document | Purpose |
|----------|---------|
| `LEGAL_SOURCES.md` | Official source references for all rules |
| `OPEN_LEGAL_QUESTIONS.md` | Tracked legal ambiguities |
| `CORE_BACKEND_STATUS.md` | Implementation status and metrics |
| `RULES_REGISTRY.json` | Structured tax rules |

## Limitations & Scope

### What Is Implemented
- Individual taxpayers (Salaried, Freelancer, Business)
- Old and New regime computation
- Core deductions (80C, 80D, 80CCD, Standard Deduction)
- Income pattern analysis
- Risk assessment
- Explainable recommendations

### What Is NOT Implemented
- HRA, LTA calculations (planned for V2)
- Capital Gains taxation (planned for V2)
- House Property income (planned for V2)
- Agricultural income (complex integration)
- OCR/Document parsing (out of scope)
- UI/Frontend (separate deliverable)
- Filing automation (advisory only)

## Official Sources

All tax rules reference official sources:
- **Income Tax Department**: https://incometaxindia.gov.in
- **Income Tax Act, 1961/2025**
- **Finance Acts 2023, 2024**
- **Official Notifications and Circulars**

## License & Disclaimer

**This system is advisory only and not a replacement for professional tax advice.**

Tax laws are subject to frequent amendments. Consult a qualified Chartered Accountant or tax professional before making tax decisions or filing returns.

The official Income Tax Department website should be consulted for authoritative information.

---

**Version**: 1.0.0  
**Last Updated**: 2026-04-21  
**Assessment Year**: 2024-25, 2025-26
