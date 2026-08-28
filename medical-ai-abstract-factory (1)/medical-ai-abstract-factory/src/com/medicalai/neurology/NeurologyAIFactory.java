package com.medicalai.neurology;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.factory.MedicalAIFactory;
import com.medicalai.model.ImageAnalyzer;
import com.medicalai.model.SymptomEvaluator;

/**
 * Concrete Factory.
 * Creates the full family of AI diagnostic products specialized in
 * NEUROLOGY: an image analyzer and a symptom evaluator, both backed by
 * the same underlying Groq client but configured with neurology-specific
 * prompts.
 */
public class NeurologyAIFactory implements MedicalAIFactory {

    private final GroqApiClient groqApiClient;

    public NeurologyAIFactory(GroqApiClient groqApiClient) {
        this.groqApiClient = groqApiClient;
    }

    @Override
    public ImageAnalyzer createImageAnalyzer() {
        return new NeurologyImageAnalyzer(groqApiClient);
    }

    @Override
    public SymptomEvaluator createSymptomEvaluator() {
        return new NeurologySymptomEvaluator(groqApiClient);
    }

    @Override
    public String getSpecialtyName() {
        return "Neurology";
    }
}
