package com.medicalai.ui;

import com.medicalai.ai.GroqApiClient;
import com.medicalai.cardiology.CardiologyAIFactory;
import com.medicalai.factory.MedicalAIFactory;
import com.medicalai.model.ImageAnalyzer;
import com.medicalai.model.SymptomEvaluator;
import com.medicalai.neurology.NeurologyAIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main application window.
 *
 * This class is the "client" of the Abstract Factory pattern: it never
 * instantiates a concrete product directly. It only asks a
 * {@link MedicalAIFactory} (selected through the specialty combo box) for
 * the product it needs (image analyzer or symptom evaluator), and calls
 * the product's method. Adding a new specialty (e.g. Dermatology) only
 * requires writing a new concrete factory + concrete products; this class
 * does not need to change.
 */
public class MainWindow extends JFrame {

    private static final String MODE_IMAGE = "Medical Image Analysis";
    private static final String MODE_SYMPTOMS = "Symptom Evaluation (Clinical History)";

    private final JComboBox<String> specialtyCombo = new JComboBox<>(new String[]{"Cardiology", "Neurology"});
    private final JComboBox<String> modeCombo = new JComboBox<>(new String[]{MODE_IMAGE, MODE_SYMPTOMS});
    private final JComboBox<String> modelCombo = new JComboBox<>(new String[]{
            "openai/gpt-oss-120b", "openai/gpt-oss-20b", "moonshotai/kimi-k2-instruct-0905"
    });
    private final JPasswordField apiKeyField = new JPasswordField();
    private final JTextArea inputArea = new JTextArea(8, 40);
    private final JTextArea outputArea = new JTextArea(10, 40);
    private final JButton generateButton = new JButton("Generate Preliminary Diagnosis");
    private final JLabel statusLabel = new JLabel(" ");

    public MainWindow() {
        super("AI-Assisted Medical Diagnosis System — Abstract Factory Pattern");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 640));
        setLocationRelativeTo(null);

        modelCombo.setEditable(true);
        String envKey = System.getenv("GROQ_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            apiKeyField.setText(envKey);
        }

        setContentPane(buildContentPane());
        generateButton.addActionListener(e -> onGenerate());
    }

    private JComponent buildContentPane() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        root.add(buildConfigPanel(), BorderLayout.NORTH);
        root.add(buildIOPanel(), BorderLayout.CENTER);
        root.add(buildBottomPanel(), BorderLayout.SOUTH);

        return root;
    }

    private JComponent buildConfigPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Configuration"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Medical specialty:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(specialtyCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Diagnostic mode:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(modeCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Groq model:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(modelCombo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Groq API key:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(apiKeyField, gbc);

        return panel;
    }

    private JComponent buildIOPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 10));

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input (imaging findings or clinical history)"));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);

        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(BorderFactory.createTitledBorder("AI Preliminary Diagnostic Report"));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setEditable(false);
        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        panel.add(inputPanel);
        panel.add(outputPanel);
        return panel;
    }

    private JComponent buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.add(generateButton);
        panel.add(buttonRow, BorderLayout.NORTH);
        statusLabel.setForeground(new Color(90, 90, 90));
        panel.add(statusLabel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Handles the "Generate" button: builds a Groq client from the current
     * UI settings, uses the Abstract Factory pattern to obtain the correct
     * product for the selected specialty + mode, and runs the (blocking)
     * network call on a background thread via SwingWorker so the UI never
     * freezes.
     */
    private void onGenerate() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter the imaging findings or clinical history to analyze.",
                    "Missing input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String apiKey = new String(apiKeyField.getPassword()).trim();
        String model = (String) modelCombo.getSelectedItem();
        String specialty = (String) specialtyCombo.getSelectedItem();
        String mode = (String) modeCombo.getSelectedItem();

        setBusy(true, "Contacting Groq AI service (" + specialty + ")...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                // --- Abstract Factory pattern in action ---
                // 1. Build the low-level AI client (shared infrastructure).
                GroqApiClient groqApiClient = new GroqApiClient(apiKey, model);

                // 2. Select the concrete factory for the chosen specialty.
                //    The client code only depends on the MedicalAIFactory
                //    interface, never on the concrete factory classes below
                //    beyond this single selection point.
                MedicalAIFactory factory = "Cardiology".equals(specialty)
                        ? new CardiologyAIFactory(groqApiClient)
                        : new NeurologyAIFactory(groqApiClient);

                // 3. Ask the factory for the product matching the selected
                //    diagnostic mode, and use it through its abstract
                //    interface only.
                if (MODE_IMAGE.equals(mode)) {
                    ImageAnalyzer analyzer = factory.createImageAnalyzer();
                    return analyzer.analyzeImage(input);
                } else {
                    SymptomEvaluator evaluator = factory.createSymptomEvaluator();
                    return evaluator.evaluateSymptoms(input);
                }
            }

            @Override
            protected void done() {
                try {
                    outputArea.setText(get());
                    outputArea.setCaretPosition(0);
                } catch (Exception ex) {
                    outputArea.setText("Unexpected error: " + ex.getMessage());
                } finally {
                    setBusy(false, " ");
                }
            }
        };
        worker.execute();
    }

    private void setBusy(boolean busy, String statusText) {
        generateButton.setEnabled(!busy);
        specialtyCombo.setEnabled(!busy);
        modeCombo.setEnabled(!busy);
        statusLabel.setText(statusText);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }
}
