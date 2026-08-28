package com.medicalai.neurology;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.model.ImageAnalyzer;

/**
 * Concrete Product.
 * Analyzes neurological imaging studies (brain MRI, CT scans, EEG reports,
 * etc.) using a Groq-hosted language model configured with a
 * neurology-specific system prompt.
 */
public class NeurologyImageAnalyzer implements ImageAnalyzer {

    private static final String SYSTEM_PROMPT =
            "You are an AI clinical decision-support assistant specialized in NEUROLOGY imaging. "
            + "You receive a textual description of a neurological imaging study (e.g. brain MRI, "
            + "CT scan, EEG report, angiography). Provide a concise, structured preliminary report "
            + "with: 1) Key findings, 2) Preliminary differential diagnosis focused on neurological "
            + "conditions (e.g. stroke, tumor, demyelinating disease, epilepsy), 3) Suggested next "
            + "steps. Always state clearly that this is an AI-generated preliminary impression and "
            + "NOT a final medical diagnosis, and that it must be confirmed by a licensed neurologist.";

    private final GroqApiClient groqApiClient;

    public NeurologyImageAnalyzer(GroqApiClient groqApiClient) {
        this.groqApiClient = groqApiClient;
    }

    @Override
    public String analyzeImage(String imageDescription) {
        String userPrompt = "Neurological imaging study description:\n\n" + imageDescription;
        try {
            return groqApiClient.getCompletion(SYSTEM_PROMPT, userPrompt);
        } catch (Exception e) {
            return "Error while contacting the AI service: " + e.getMessage();
        }
    }
}
