# Autonomous Insurance Claims Processing Agent

A Spring Boot application that processes FNOL (First Notice of Loss) documents by extracting key fields using Google Gemini AI, validating mandatory information, and routing claims to the appropriate workflow.

## Architecture

```
PDF/TXT Upload → Text Extraction (PDFBox) → Field Extraction (Gemini Flash) → Validation → Routing → JSON Result
```

### Components

| Component | Responsibility |
|-----------|---------------|
| `PdfExtractionService` | Extracts raw text from PDF (via PDFBox) and TXT files |
| `GeminiFieldExtractionService` | Sends text to Gemini 2.0 Flash API with a structured prompt; parses JSON response into `ExtractedFields` |
| `ValidationService` | Checks all mandatory fields (configurable list) for presence |
| `RoutingService` | Applies priority-based routing rules to determine claim workflow |
| `ClaimsOrchestrationService` | Orchestrates the full pipeline end-to-end |

### Routing Rules (Priority Order)

| Priority | Condition | Route |
|----------|-----------|-------|
| 1 (highest) | Description contains fraud keywords (fraud, inconsistent, staged, etc.) | Investigation Flag |
| 2 | Claim type is injury-related | Specialist Queue |
| 3 | Any mandatory field is missing | Manual Review |
| 4 | Estimated damage < $25,000 (configurable) | Fast-track |
| Default | Damage above threshold, no other flags | Manual Review |

## Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Google Gemini API Key** — Get one from [Google AI Studio](https://aistudio.google.com/apikey)

## Setup & Run

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd synapx-assessment
   ```

2. **Set your Gemini API key**
   ```bash
   export GEMINI_API_KEY=your_api_key_here
   ```

3. **Build and run**
   ```bash
   mvn clean package -DskipTests
   mvn spring-boot:run
   ```

4. **Open the web UI**

   Navigate to [http://localhost:8080](http://localhost:8080)

## Usage

### Web UI

- Visit `http://localhost:8080` to upload FNOL documents via the browser
- Download sample documents from the UI to test different routing scenarios
- View color-coded routing decisions, extracted fields, and raw JSON output

### REST API

```bash
curl -X POST -F "file=@sample-fnol/fnol-fasttrack-minor-fender-bender.txt" \
  http://localhost:8080/api/claims/process
```

### Response Format

```json
{
  "extractedFields": {
    "policyInfo": {
      "policyNumber": "AUTO-2025-78432",
      "policyholderName": "Sarah M. Johnson",
      "effectiveDates": "01/01/2025 - 12/31/2025"
    },
    "incidentInfo": {
      "date": "01/10/2025",
      "time": "3:45 PM",
      "location": "Parking lot of Westfield Mall, 456 Commerce Blvd, Springfield, IL 62704",
      "description": "While backing out of a parking space..."
    },
    "involvedParties": { ... },
    "assetDetails": { ... },
    "claimType": "collision",
    "attachments": "Photos of damage (3), parking lot surveillance screenshot",
    "initialEstimate": "4500.00"
  },
  "missingFields": [],
  "recommendedRoute": "Fast-track",
  "reasoning": "Estimated damage $4,500.00 is below the $25,000 fast-track threshold..."
}
```

## Sample FNOL Documents

Four test documents are included in `sample-fnol/`:

| File | Scenario | Expected Route |
|------|----------|---------------|
| `fnol-fasttrack-minor-fender-bender.txt` | All fields present, $4,500 damage | Fast-track |
| `fnol-manual-review-missing-fields.txt` | Missing time, contact details, VIN | Manual Review |
| `fnol-investigation-fraud-flag.txt` | "inconsistent" and "staged" in description | Investigation Flag |
| `fnol-specialist-injury-claim.txt` | Claim type = injury | Specialist Queue |

## Configuration

All routing rules are configurable in `src/main/resources/application.yml`:

```yaml
claims:
  routing:
    fast-track-threshold: 25000    # Dollar threshold for fast-track
    fraud-keywords:                # Keywords that trigger investigation
      - fraud
      - inconsistent
      - staged
    specialist-claim-types:        # Claim types routed to specialists
      - injury
      - bodily injury
  mandatory-fields:                # Fields required for complete processing
    - policyNumber
    - policyholderName
    # ... etc
```

## Running Tests

```bash
mvn test
```

16 unit tests covering validation and routing logic.

## Tech Stack

- **Java 17** + **Spring Boot 3.4**
- **Apache PDFBox 3.0** — PDF text extraction
- **Google Gemini 2.0 Flash** — AI-powered field extraction with structured JSON output
- **Spring WebFlux WebClient** — Non-blocking HTTP client for Gemini API
- **Thymeleaf** + **Bootstrap 5** — Server-side rendered web UI
- **JUnit 5** — Unit testing
