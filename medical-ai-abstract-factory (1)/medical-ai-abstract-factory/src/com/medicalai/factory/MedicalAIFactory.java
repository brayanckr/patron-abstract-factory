package com.medicalai.factory;

import com.medicalai.model.ImageAnalyzer;
import com.medicalai.model.SymptomEvaluator;

/**
 * Abstract Factory.
 * Declares the creation methods for a family of related AI diagnostic
 * products (image analyzer + symptom evaluator) that all belong to the
 * same medical specialty.
 *
 * Concrete factories (e.g. CardiologyAIFactory, NeurologyAIFactory) create
 * products that are configured with prompts and behavior specific to that
 * specialty, guaranteeing that the products produced by a single factory
 * are always consistent with one another.
 */
public interface MedicalAIFactory {

    /**
     * Creates the image analyzer product for this specialty's family.
     */
    ImageAnalyzer createImageAnalyzer();

    /**
     * Creates the symptom evaluator product for this specialty's family.
     */
    SymptomEvaluator createSymptomEvaluator();

    /**
     * Human readable name of the medical specialty this factory represents.
     */
    String getSpecialtyName();
}
