# ✈️ TripFactory AI - Voice Travel Planner & Digital Stylist

![Java](https://img.shields.io/badge/Java-21%2B-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green) ![AI Powered](https://img.shields.io/badge/AI-Gemini%20%7C%20Llama%20%7C%20BRIA-blueviolet) ![License](https://img.shields.io/badge/License-MIT-blue)

**TripFactory** is a next-generation travel planning application that transforms voice commands into detailed itineraries. Beyond simple planning, it acts as a **Intelligent Travel Guardian** and **Digital Fashion Stylist**, using a multi-model AI architecture to handle logistics, safety, packing, fashion advice, and photorealistic visualization.

---

## 📑 Table of Contents
- [Features](#-features)
- [System Architecture](#-system-architecture)
- [Tech Stack](#-tech-stack)
- [Prerequisites](#-prerequisites)
- [Installation & Setup](#-installation--setup)
- [Configuration](#-configuration)
- [Usage Guide](#-usage-guide)
- [API Reference](#-api-reference)
- [Future Roadmap](#-future-roadmap)

---

## 🚀 Features

### 1. 🎤 Voice-to-Plan Engine
* Utilizes **Web Speech API** to capture natural language requests (e.g., *"Plan a 5-day romantic trip to Paris in December"*).
* Instantly converts speech to text and processes intent.

### 2. 🗺️ AI Itinerary Generator (Google Gemini)
* Generates comprehensive day-by-day itineraries including activities, budget estimates, and hidden gems.
* Fetches high-quality location images dynamically via **Pexels API**.

### 3. 🛡️ Trip Guardian & Smart Packing (Google Gemini)
* Analyzes the destination for specific **Safety Advisories** and **Local Laws**.
* Generates a weather-aware packing list (e.g., warns about severe cold or specific cultural dress codes).

### 4. 👗 AI Fashion Stylist (Groq / Llama-3)
* **Vibe-Based Styling:** Suggests outfits for every traveler for every day based on the location vibe (e.g., "Temple = Modest", "Club = Chic") and social context.
* **Weather-Agnostic Logic:** Focuses purely on style and occasion to ensure fashion-forward advice.
* **Ultra-Fast Inference:** Powered by Llama-3-70b on Groq LPUs.

### 5. 🎨 Photorealistic Outfit Visualization (BRIA AI)
* **Generative AI Visualization:** Users can click "Visualize This Look" to generate a high-resolution, photorealistic image of the suggested outfit.
* **Context-Aware:** Renders the specific traveler type wearing the specific outfit at the specific location mentioned in the itinerary.

---

## 🏗 System Architecture

The application follows a modular Microservices-like architecture within a Spring Boot Monolith.

### High-Level Flow
```mermaid
flowchart TD
    %% Frontend Layer
    subgraph Frontend [Frontend: src/main/resources/static/index.html]
        UI["User Interface<br/>(HTML/CSS/JS)"]
        Mic["Microphone Input<br/>(Web Speech API)"]
        TextInput[Text Input]
        LocalStorage["Local Storage<br/>(Cache: Itinerary, Attire)"]
    end

    %% Controller Layer
    subgraph Controllers [Backend Controllers]
        IC["ItineraryController.java<br/>(REST Endpoints)"]
        ImgC["ImageController.java<br/>(REST Endpoints)"]
    end

    %% Service Layer
    subgraph Services [Backend Services]
        AiS["AiService.java<br/>(Gemini Integration)"]
        PLG["PackingListGenerator.java<br/>(Logic + Gemini)"]
        AS["AttireService.java<br/>(Orchestration)"]
        GS["GroqService.java<br/>(Llama-3 Integration)"]
        BS["BriaService.java<br/>(Image Gen Integration)"]
    end

    %% External APIs
    subgraph ExternalAPIs [External AI Providers]
        GeminiAPI[Google Gemini API]
        GroqAPI["Groq API<br/>(Llama-3-70b)"]
        BriaAPI["BRIA AI API<br/>(Image Generation)"]
        PexelsAPI["Pexels API<br/>(Location Images)"]
    end

    %% FLOWS
    
    %% 1. Itinerary Flow
    Mic -->|Voice to Text| UI
    TextInput -->|Raw Text| UI
    UI -->|POST /generate-itinerary| IC
    IC -->|Prompt Construction| AiS
    AiS -->|JSON Request| GeminiAPI
    GeminiAPI -->|JSON Response| AiS
    AiS -->|Return Itinerary| IC
    IC -->|Return JSON| UI
    UI -->|Fetch Location Image| PexelsAPI

    %% 2. Packing List Flow
    UI -->|POST /generate-packing-list| IC
    IC -->|Trip Context| PLG
    PLG -->|Context + Weather Prompt| AiS
    AiS -->|Request| GeminiAPI
    GeminiAPI -->|Packing JSON| AiS
    AiS -->|Return List| PLG
    PLG -->|Return JSON| IC
    IC -->|Return JSON| UI

    %% 3. Attire Flow
    UI -->|POST /suggest-attire| IC
    IC -->|Trip Data| AS
    AS -->|Format Prompt| GS
    GS -->|"Request (No Weather)"| GroqAPI
    GroqAPI -->|Attire JSON| GS
    GS -->|Clean JSON| AS
    AS -->|Return JSON| IC
    IC -->|Return JSON| UI
    
    %% 4. Visualization Flow
    UI -->|POST /visualize-outfit| ImgC
    ImgC -->|"Prompt: Person + Outfit + Loc"| BS
    BS -->|Async Poll Request| BriaAPI
    BriaAPI -->|Image URL| BS
    BS -->|Return URL| ImgC
    ImgC -->|Return URL| UI
```

# TripFactory Voice Planner 🧳🎤🤖

## 🧠 Core Services

- **AiService**: Handles heavy logic and reasoning (Gemini)
- **GroqService**: Handles high-speed JSON generation for styling (Llama-3)
- **BriaService**: Handles asynchronous image generation polling (BRIA)
- **PackingListGenerator**: Specialized logic for safety and compliance

---

## 🛠 Tech Stack

### Backend
- **Language**: Java 17+
- **Framework**: Spring Boot 3.x (Web, DevTools)
- **Build Tool**: Maven
- **HTTP Client**: `java.net.http.HttpClient` (Native)
- **JSON Processing**: Jackson

### Frontend
- **Core**: HTML5, CSS3 (Modern Glassmorphism), JavaScript (ES6+)
- **Icons**: FontAwesome 6
- **Fonts**: Google Fonts (Inter, Poppins)
- **Local Storage**: Used for caching itineraries and attire to save API credits

### AI & External APIs
- **Reasoning Engine**: Google Gemini Pro
- **Fast Inference Engine**: Groq (Llama-3-70b-versatile)
- **Image Generation**: BRIA AI v2 (FIBO Model)
- **Stock Images**: Pexels API

---

## 📋 Prerequisites

Before running the application, ensure you have:

- Java Development Kit (JDK) 17 or higher installed
- Maven installed (or use the included `mvnw` wrapper)
- API Keys for the following services:
  - Google AI Studio (Gemini)
  - Groq Cloud
  - BRIA AI
  - Pexels

---

## ⚡ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/tripfactory-voice-planner.git
cd tripfactory-voice-planner
```

2. Configure API Keys
```
Open src/main/resources/application.properties and add your keys:
```

spring.application.name=voice-planner

# AI Provider Keys
```
tripfactory.ai.key=YOUR_GEMINI_API_KEY
tripfactory.groq.key=YOUR_GROQ_API_KEY
tripfactory.bria.key=YOUR_BRIA_API_KEY
```

Note: Pexels API Key is currently configured in index.html as the variable PEXELS_API_KEY.

3. Build the Project
```
./mvnw clean install
```
5. Run the Application
```
./mvnw spring-boot:run
```

7. Access the App

Open your browser and navigate to:
```
http://localhost:8080
```
📖 Usage Guide
🗺️ Plan a Trip

- Click the Microphone icon and say:
- "Plan a 3-day trip to Tokyo for a couple."

Or type it manually in the input box

- Wait for the itinerary to generate (approx. 5–10 seconds)

### 🎒 Generate Packing List

- Scroll down and click "Generate Smart Packing List"

- Review safety warnings, essential documents, and weather-appropriate gear

### 👗 Get Fashion Advice

- Click "Open AI Stylist"

- The AI generates specific outfits for each traveler for every day based on activities

### 🖼️ Visualize Outfits

- Inside any Attire Card, click "Visualize This Look"

- Wait for BRIA AI to generate a photorealistic image of that person in that location

📡 API Reference (Internal)
```
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | /generate-itinerary | Accepts text, returns JSON itinerary via Gemini |
| POST   | /generate-packing-list | Accepts itinerary JSON, returns packing/safety JSON via Gemini |
| POST   | /suggest-attire | Accepts itinerary JSON, returns outfit JSON via Groq/Llama-3 |
| POST   | /visualize-outfit | Accepts `{ traveler, outfit, location }`, returns Image URL via BRIA |

```
### 🔮 Future Roadmap

 - **User Accounts**: Save trips to a database (MySQL/PostgreSQL)

 - **PDF Export**: Download the entire plan + packing list as a PDF

 - **Flight Integration**: Real-time flight pricing (Skyscanner API)

 - **Collaborative Planning**: Share links with friends to edit trips together

###🤝 Contributing

Contributions are welcome!

Fork the repository

Create your feature branch
```
git checkout -b feature/AmazingFeature
```

Commit your changes

```
git commit -m 'Add some AmazingFeature'
```

Push to the branch
```
git push origin feature/AmazingFeature
```

Open a Pull Request
