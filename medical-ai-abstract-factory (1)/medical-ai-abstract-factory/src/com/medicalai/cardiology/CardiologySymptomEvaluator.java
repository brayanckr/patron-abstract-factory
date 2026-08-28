package com.medicalai.cardiology;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.model.SymptomEvaluator;

/**
 * Concrete Product.
 * Evaluates a patient's clinical history / symptoms from a CARDIOLOGY
 * perspective using a Groq-hosted language model configured with a
 * cardiology-specific system prompt.
 */
public class CardiologySymptomEvaluator implements SymptomEvaluator {

    private static final String SYSTEM_PROMPT =
            "You are an AI clinical decision-support assistant specialized in CARDIOLOGY. "
            + "You receive a patient's reported symptoms and clinical history in free text. "
            + "Provide a concise, structured preliminary assessment with: 1) Relevant cardiac "
            + "risk factors identified, 2) Preliminary differential diagnosis focused on "
            + "cardiovascular conditions (e.g. coronary artery disease, arrhythmia, heart failure, "
            + "valvular disease), 3) Recommended urgency level and next diagnostic steps. "
            + "Always state clearly that this is an AI-generated preliminary impression and NOT a "
            + "final medical diagnosis, and that it must be confirmed by a licensed cardiologist.";

    private final GroqApiClient groqApiClient;

    public CardiologySymptomEvaluator(GroqApiClient groqApiClient) {
        this.groqApiClient = groqApiClient;
    }

    @Override
    public String evaluateSymptoms(String clinicalHistory) {
        String userPrompt = "Patient clinical history / symptoms:\n\n" + clinicalHistory;
        try {
            return groqApiClient.getCompletion(SYSTEM_PROMPT, userPrompt);
        } catch (Exception e) {
            return "Error while contacting the AI service: " + e.getMessage();
        }
    }
}
