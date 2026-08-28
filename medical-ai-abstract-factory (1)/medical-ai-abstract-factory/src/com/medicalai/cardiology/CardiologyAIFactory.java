package com.medicalai.cardiology;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.factory.MedicalAIFactory;
import com.medicalai.model.ImageAnalyzer;
import com.medicalai.model.SymptomEvaluator;

/**
 * Concrete Factory.
 * Creates the full family of AI diagnostic products specialized in
 * CARDIOLOGY: an image analyzer and a symptom evaluator, both backed by
 * the same underlying Groq client but configured with cardiology-specific
 * prompts.
 */
public class CardiologyAIFactory implements MedicalAIFactory {

    private final GroqApiClient groqApiClient;

    public CardiologyAIFactory(GroqApiClient groqApiClient) {
        this.groqApiClient = groqApiClient;
    }

    @Override
    public ImageAnalyzer createImageAnalyzer() {
        return new CardiologyImageAnalyzer(groqApiClient);
    }

    @Override
    public SymptomEvaluator createSymptomEvaluator() {
        return new CardiologySymptomEvaluator(groqApiClient);
    }

    @Override
    public String getSpecialtyName() {
        return "Cardiology";
    }
}
