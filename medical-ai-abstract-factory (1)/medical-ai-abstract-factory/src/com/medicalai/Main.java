package com.medicalai;

import com.medicalai.ui.MainWindow;

import javax.swing.*;

/**
 * Entry point for the AI-Assisted Medical Diagnosis System.
 *
 * Case study: an Abstract Factory produces families of AI-powered
 * diagnostic products (an image analyzer and a symptom evaluator) that
 * are consistent with a single medical specialty (Cardiology or
 * Neurology). The concrete products call the Groq LLM API to generate
 * real preliminary diagnostic reports.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the default look and feel if the system one is unavailable.
        }
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
