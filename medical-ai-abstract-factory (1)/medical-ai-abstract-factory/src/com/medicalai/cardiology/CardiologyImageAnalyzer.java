package com.medicalai.cardiology;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.model.ImageAnalyzer;

/**
 * Concrete Product.
 * Analyzes cardiac imaging studies (echocardiograms, chest X-rays,
 * coronary angiograms, cardiac MRI, etc.) using a Groq-hosted language
 * model configured with a cardiology-specific system prompt.
 */
public class CardiologyImageAnalyzer implements ImageAnalyzer {

    private static final String SYSTEM_PROMPT =
            "You are an AI clinical decision-support assistant specialized in CARDIOLOGY imaging. "
            + "You receive a textual description of a cardiac imaging study (e.g. echocardiogram, "
            + "chest X-ray, coronary angiogram, cardiac MRI or CT). Provide a concise, structured "
            + "preliminary report with: 1) Key findings, 2) Preliminary differential diagnosis "
            + "focused on cardiovascular conditions, 3) Suggested next steps. "
            + "Always state clearly that this is an AI-generated preliminary impression and NOT a "
            + "final medical diagnosis, and that it must be confirmed by a licensed cardiologist.";

    private final GroqApiClient groqApiClient;

    public CardiologyImageAnalyzer(GroqApiClient groqApiClient) {
        this.groqApiClient = groqApiClient;
    }

    @Override
    public String analyzeImage(String imageDescription) {
        String userPrompt = "Cardiac imaging study description:\n\n" + imageDescription;
        try {
            return groqApiClient.getCompletion(SYSTEM_PROMPT, userPrompt);
        } catch (Exception e) {
            return "Error while contacting the AI service: " + e.getMessage();
        }
    }
}
