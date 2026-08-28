# AI-Assisted Medical Diagnosis System — Abstract Factory Pattern

Academic exercise: applying the **Abstract Factory** design pattern to a
case study of an AI-assisted medical diagnosis system, integrated with a
real LLM (via the **Groq API**) and a complete Java Swing user interface.

## 1. Case study

A clinical software application generates preliminary diagnoses,
differentiated by medical specialty. Two families of AI-powered products
exist:

- **Image Analyzer** — processes descriptions of medical imaging studies
  (X-rays, MRIs, CT scans, EEGs, etc.).
- **Symptom Evaluator** — processes free-text clinical history / patient
  symptoms.

Each medical specialty (Cardiology, Neurology) needs its **own
consistent, specialty-tuned version** of both products — same product
family, different implementation per specialty. This is exactly the
problem the Abstract Factory pattern solves.

## 2. Pattern mapping

| GoF role                | Class in this project                                              |
|--------------------------|---------------------------------------------------------------------|
| Abstract Product A       | `com.medicalai.model.ImageAnalyzer`                                 |
| Abstract Product B       | `com.medicalai.model.SymptomEvaluator`                              |
| Abstract Factory         | `com.medicalai.factory.MedicalAIFactory`                            |
| Concrete Product A1 / B1 | `CardiologyImageAnalyzer` / `CardiologySymptomEvaluator`             |
| Concrete Product A2 / B2 | `NeurologyImageAnalyzer` / `NeurologySymptomEvaluator`               |
| Concrete Factory 1       | `com.medicalai.cardiology.CardiologyAIFactory`                       |
| Concrete Factory 2       | `com.medicalai.neurology.NeurologyAIFactory`                         |
| Client                   | `com.medicalai.ui.MainWindow` (only depends on `MedicalAIFactory`)  |

The client (`MainWindow`) never instantiates `CardiologyImageAnalyzer` or
`NeurologyImageAnalyzer` directly. It only holds a reference to a
`MedicalAIFactory` and calls `createImageAnalyzer()` /
`createSymptomEvaluator()`. To add a new specialty (e.g. Dermatology) you
only need to add a new concrete factory + two concrete products — no
change is required in the client code. This is the *Open/Closed
Principle* benefit the pattern provides.

## 3. Where the real AI comes in

`com.medicalai.ai.GroqApiClient` calls the Groq chat completions endpoint
(`https://api.groq.com/openai/v1/chat/completions`, OpenAI-compatible
format) using only the standard JDK `java.net.http.HttpClient` — no
external dependencies were used, so the project builds with nothing but
a JDK. A small hand-written `JsonParser` (also dependency-free) builds
the request body and parses the response.

Each concrete product (e.g. `CardiologyImageAnalyzer`) wraps the same
`GroqApiClient` with a **specialty-specific system prompt**, so the model
behaves like a cardiology assistant or a neurology assistant depending on
which factory created it.

## 4. Requirements

- JDK 17 or newer (tested with JDK 21).
- A free Groq API key: https://console.groq.com/keys
- Internet access from the machine that runs the app (to reach
  `api.groq.com`).

## 5. How to build and run

```bash
chmod +x build.sh run.sh
./build.sh     # compiles everything into bin/ and packages dist/medical-ai-diagnosis.jar
./run.sh       # launches the Swing GUI
```

Or manually:

```bash
find src -name "*.java" > sources.txt
javac -d bin -encoding UTF-8 @sources.txt
java -cp bin com.medicalai.Main
```

You can also export `GROQ_API_KEY` as an environment variable before
launching; the GUI will pre-fill the API key field with it:

```bash
export GROQ_API_KEY="your-key-here"
./run.sh
```

## 6. Using the application

1. Select the **medical specialty** (Cardiology or Neurology) — this
   selects the concrete factory.
2. Select the **diagnostic mode** — image analysis or symptom evaluation
   — this selects which product the factory creates.
3. Pick a **Groq model** (the combo box is editable; defaults are
   `openai/gpt-oss-120b`, `openai/gpt-oss-20b` and
   `moonshotai/kimi-k2-instruct-0905`. Groq deprecates and adds models
   frequently — check https://console.groq.com/docs/models for the
   current list of available model ids if you get a `model_not_found`
   error).
4. Paste your **Groq API key**.
5. Type the imaging findings or the patient's clinical history into the
   input box and click **Generate Preliminary Diagnosis**. The call runs
   on a background thread (`SwingWorker`), so the UI stays responsive
   while waiting for the AI response.

## 7. Project structure

```
src/com/medicalai/
├── Main.java                      # entry point
├── model/
│   ├── ImageAnalyzer.java         # abstract product
│   └── SymptomEvaluator.java      # abstract product
├── factory/
│   └── MedicalAIFactory.java      # abstract factory
├── cardiology/
│   ├── CardiologyImageAnalyzer.java
│   ├── CardiologySymptomEvaluator.java
│   └── CardiologyAIFactory.java   # concrete factory
├── neurology/
│   ├── NeurologyImageAnalyzer.java
│   ├── NeurologySymptomEvaluator.java
│   └── NeurologyAIFactory.java    # concrete factory
├── ai/
│   ├── GroqApiClient.java         # Groq HTTP client
│   └── JsonParser.java            # minimal dependency-free JSON parser
└── ui/
    └── MainWindow.java            # Swing GUI (the pattern's "client")
```

## 8. Important disclaimer

This is an **educational exercise** to demonstrate a software design
pattern. It is **not a certified medical device** and must never be used
for real clinical decision-making. Every AI-generated report explicitly
states that it is a preliminary, non-final impression that must be
confirmed by a licensed physician.
