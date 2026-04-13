# 🌺 Odisha Tourism Enterprise App

A robust, full-stack tourism web application demonstrating dynamic routing algorithms, interactive client-side functionalities, and a secure Java scaling layer.

## 🚀 Features
- **Dynamic Haversine Booking Engine**: Calculates absolute geological distances (Lat/Lng) between 30 mapped districts to computationally derive personalized eco-tour pricing based on vehicle mode (Bus/Bike/Car).
- **Physical Ticket Exports**: Converts boarding passes natively into high-resolution downloadable PDF files.
- **Admin Command Module**: A secure override dashboard mapping out every global purchase across the server interface.
- **AI-Driven Contextual NLP**: A pure front-end client chatbot actively indexing database schemas to respond intelligently to district inquiries.
- **Live Open-Meteo Weather Tracking**: Injects dynamic temperature data based on geographic destinations.

## 🛠️ Technology Stack
- **Backend**: Spring Boot 3, Java 21, Spring Data JPA
- **Database**: SQLite (Configured to securely auto-seed on reboot via `DataLoader.java`)
- **Frontend**: Vanilla HTML5, CSS3, JavaScript (Glassmorphism & Responsive Flexbox layouts)
- **External Dependencies**: Leaflet.js (Map), html2pdf.js (Export Module)
- **Deployment Strategy**: Docker Engine via Render Cloud

## 🔧 Local Development Setup
**Prerequisites**: Java Development Kit (JDK) 21 installed.

1. **Clone the Repository**: Ensure you have checked out the code locally.
2. **Boot the Maven Wrapper**: Execute the core spring engine directly.
```bash
./mvnw clean install
./mvnw spring-boot:run
```
3. **Open the Client Layer**: Navigate automatically to `http://localhost:8080/`

## ☁️ Cloud Deployment (Render.com)
Because Render does not offer a native Java pipeline container out-of-the-box, this repository has been structured perfectly for a **Docker-native** deployment approach.
1. Create a "New Web Service" on Render.com and authorize your github repo.
2. Render will automatically detect the custom `render.yaml` configuration profile included within this repository and initiate it.
3. The platform will automatically extract and build from the packaged `Dockerfile`, executing maven commands securely in an Alpine remote container!

## 🔐 System Controls
`Default Admin Credentials`
Username: `admin`
Password: `admin`
"# odisha-tourism" 
