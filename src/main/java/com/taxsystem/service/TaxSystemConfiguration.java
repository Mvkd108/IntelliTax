/*
 * Copyright (c) 2026 Intelligent Tax Decision System
 * Licensed under the MIT License
 */
package com.taxsystem.service;

import com.taxsystem.decision.DecisionEngine;
import com.taxsystem.engine.CessCalculator;
import com.taxsystem.engine.DeductionEngine;
import com.taxsystem.engine.MarginalReliefCalculator;
import com.taxsystem.engine.ProgressiveTaxCalculator;
import com.taxsystem.engine.ProbabilityEngine;
import com.taxsystem.engine.RebateCalculator;
import com.taxsystem.engine.RegimeComparator;
import com.taxsystem.engine.RiskEngine;
import com.taxsystem.engine.SurchargeCalculator;
import com.taxsystem.engine.TaxCalculationEngine;
import com.taxsystem.rules.RulesProvider;
import com.taxsystem.rules.RulesProviderImpl;

/**
 * Configuration class for creating and wiring the Tax Decision System.
 * This class provides factory methods to create all engines and wire
 * dependencies to produce a fully configured {@link TaxDecisionService}.
 *
 * <p>This class follows the factory pattern and provides a centralized
 * location for dependency injection configuration. It ensures that:
 * <ul>
 *   <li>All engines are created once and reused (singleton-like behavior)</li>
 *   <li>Dependencies are properly wired between engines</li>
 *   <li>The service layer is properly configured with all engines</li>
 *   <li>Thread-safe components are used throughout</li>
 * </ul></p>
 *
 * <p>Usage:
 * <pre>
 * TaxSystemConfiguration config = new TaxSystemConfiguration();
 * TaxDecisionService service = config.createService();
 * </pre></p>
 *
 * <p><strong>Thread Safety:</strong> This class is thread-safe. All created
 * engines are stateless and can be shared across multiple threads. The
 * configuration object itself has no mutable state.</p>
 *
 * @author Intelligent Tax Decision System
 * @version 1.0.0
 * @since 2026-04-21
 * @see TaxDecisionService
 * @see TaxDecisionServiceImpl
 * @see DecisionEngine
 */
public class TaxSystemConfiguration {

    /**
     * Creates and returns a fully configured TaxDecisionService with all
     * engines properly initialized and wired.
     *
     * <p>This is the primary entry point for obtaining a ready-to-use
     * service instance. It creates:
     * <ul>
     *   <li>RulesProvider with default rules</li>
     *   <li>TaxCalculationEngine with all calculators</li>
     *   <li>DeductionEngine for deduction processing</li>
     *   <li>ProbabilityEngine for income analysis</li>
     *   <li>RiskEngine for risk assessment</li>
     *   <li>RegimeComparator for regime comparison</li>
     *   <li>DecisionEngine for final recommendations</li>
     *   <li>TaxDecisionServiceImpl as the main service</li>
     * </ul></p>
     *
     * @return a fully configured TaxDecisionService
     * @throws IllegalStateException if engine creation fails
     */
    public TaxDecisionService createService() {
        return createServiceWithProvider(new RulesProviderImpl());
    }

    /**
     * Creates a TaxDecisionService with a custom RulesProvider.
     * This allows for custom rule implementations or test doubles.
     *
     * @param rulesProvider the rules provider to use (cannot be null)
     * @return a fully configured TaxDecisionService
     * @throws IllegalArgumentException if rulesProvider is null
     * @throws IllegalStateException if engine creation fails
     */
    public TaxDecisionService createServiceWithProvider(RulesProvider rulesProvider) {
        if (rulesProvider == null) {
            throw new IllegalArgumentException("RulesProvider cannot be null");
        }

        try {
            // Create all engines in dependency order
            RulesProvider provider = rulesProvider;

            // Create calculation helpers
            ProgressiveTaxCalculator progressiveCalculator = new ProgressiveTaxCalculator();
            RebateCalculator rebateCalculator = new RebateCalculator();
            SurchargeCalculator surchargeCalculator = new SurchargeCalculator();
            MarginalReliefCalculator marginalReliefCalculator = new MarginalReliefCalculator();
            CessCalculator cessCalculator = new CessCalculator();

            // Create main calculation engine
            TaxCalculationEngine taxEngine = new TaxCalculationEngine(provider);

            // Create deduction engine
            DeductionEngine deductionEngine = new DeductionEngine(provider);

            // Create analysis engines
            ProbabilityEngine probabilityEngine = new ProbabilityEngine();
            RiskEngine riskEngine = new RiskEngine();

            // Create regime comparator
            RegimeComparator regimeComparator = new RegimeComparator(taxEngine);

            // Create decision engine (orchestrator)
            DecisionEngine decisionEngine = new DecisionEngine(
                taxEngine,
                deductionEngine,
                probabilityEngine,
                riskEngine
            );

            // Create and return the service implementation
            return new TaxDecisionServiceImpl(
                decisionEngine,
                taxEngine,
                deductionEngine,
                probabilityEngine,
                riskEngine,
                regimeComparator,
                provider
            );

        } catch (Exception e) {
            throw new IllegalStateException("Failed to create TaxDecisionService: " + e.getMessage(), e);
        }
    }

    /**
     * Creates a TaxDecisionService configured for testing with mock engines.
     * This method allows injection of test doubles for unit testing.
     *
     * <p>All parameters are optional - if null is passed, a default implementation
     * will be created.</p>
     *
     * @param decisionEngine    the decision engine (or null for default)
     * @param taxEngine         the tax engine (or null for default)
     * @param deductionEngine   the deduction engine (or null for default)
     * @param probabilityEngine the probability engine (or null for default)
     * @param riskEngine        the risk engine (or null for default)
     * @param regimeComparator  the regime comparator (or null for default)
     * @param rulesProvider     the rules provider (or null for default)
     * @return a TaxDecisionService with the specified (or default) engines
     */
    public TaxDecisionService createTestService(
            DecisionEngine decisionEngine,
            TaxCalculationEngine taxEngine,
            DeductionEngine deductionEngine,
            ProbabilityEngine probabilityEngine,
            RiskEngine riskEngine,
            RegimeComparator regimeComparator,
            RulesProvider rulesProvider) {

        RulesProvider provider = rulesProvider != null ? rulesProvider : new RulesProviderImpl();

        TaxCalculationEngine tax = taxEngine != null ? taxEngine : new TaxCalculationEngine(provider);
        DeductionEngine deduction = deductionEngine != null ? deductionEngine : new DeductionEngine(provider);
        ProbabilityEngine probability = probabilityEngine != null ? probabilityEngine : new ProbabilityEngine();
        RiskEngine risk = riskEngine != null ? riskEngine : new RiskEngine();
        RegimeComparator comparator = regimeComparator != null ? regimeComparator : new RegimeComparator(tax);
        DecisionEngine decision = decisionEngine != null ? decisionEngine :
            new DecisionEngine(tax, deduction, probability, risk);

        return new TaxDecisionServiceImpl(decision, tax, deduction, probability, risk, comparator, provider);
    }

    /**
     * Returns the system version identifier.
     *
     * @return the version string
     */
    public String getSystemVersion() {
        return TaxAnalysisResult.CURRENT_SYSTEM_VERSION;
    }

    /**
     * Returns a description of the configured components.
     *
     * @return configuration description
     */
    public String getConfigurationDescription() {
        return """
            Tax System Configuration:
            - TaxCalculationEngine: Computes tax under both regimes
            - DeductionEngine: Processes and validates deductions
            - ProbabilityEngine: Analyzes income patterns
            - RiskEngine: Assesses compliance risk
            - RegimeComparator: Compares regime outcomes
            - DecisionEngine: Generates final recommendations
            - TaxDecisionService: Main service facade
            All components are stateless and thread-safe.
            """;
    }
}
