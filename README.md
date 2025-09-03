# AUCA Path2Grad

A comprehensive transcript analysis system for AUCA (Adventist University of Central Africa) students to track their academic progress, monitor GPA, analyze completed courses, identify remaining requirements, and assess graduation readiness.

## 🎯 Features

- **Automatic Transcript Fetching**: Retrieves official transcripts directly from AUCA's registration system
- **Intelligent PDF Parsing**: Extracts and structures data from PDF transcripts
- **GPA Analysis**: Calculates cumulative GPA, major GPA, and semester trends
- **Course Tracking**: Categorizes courses by type (General Education, Major Core, Electives)
- **Graduation Assessment**: Evaluates readiness for graduation and estimates timeline
- **Progress Visualization**: Modern web interface with charts and progress indicators
- **JSON API**: RESTful endpoints for structured data access
- **Real-time Updates**: Fresh data fetched directly from AUCA systems

## 🏛️ AUCA-Specific Features

This system is specifically designed for AUCA's academic structure:

- **20-Point Grading System**: Converts AUCA's 20-point scale to standard 4.0 GPA
- **AUCA Course Categories**: Handles General Education (60 credits), Major Core (120 credits), and Electives
- **Faculty Integration**: Supports all AUCA faculties (Information Technology, Business, etc.)
- **Graduation Requirements**: 240 total credits with minimum 2.0 GPA
- **Official Transcript Integration**: Direct connection to `registration.auca.ac.rw`

## 📚 System Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Frontend  │───▶│  Spring Boot    │───▶│  AUCA Registry  │
│   (Thymeleaf)   │    │   Application   │    │   PDF Service   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │  PDF Parser &   │
                       │  Analysis Engine │
                       └─────────────────┘
```

### Components

1. **PDF Service**: Fetches transcripts from AUCA registration system
2. **Parser Service**: Extracts structured data from PDF transcripts
3. **Analysis Service**: Performs academic progress calculations
4. **Web Interface**: Modern responsive UI for students
5. **REST API**: JSON endpoints for programmatic access

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Internet connection (for fetching transcripts)

### Running the Application

1. **Clone the repository**:

```bash
git clone <repository-url>
cd "AUCA Path2Grad"
```

2. **Build the application**:

```bash
cd path2Grad
mvn clean compile
```

3. **Run the application**:

```bash
mvn spring-boot:run
```

4. **Access the application**:
   - Web Interface: http://localhost:8080
   - API Documentation: http://localhost:8080/api/transcript/health

## 🌐 Web Interface

### Home Page

- Enter your AUCA Student ID
- Get immediate access to transcript analysis
- Modern, responsive design

### Student Lookup

- Validate transcript availability
- Check Student ID format
- Quick access to analysis

### Transcript Analysis

- **Overview Dashboard**: Key metrics and progress indicators
- **Course Breakdown**: Detailed course listing with filtering
- **Progress Tracking**: Visual progress bars and completion percentages
- **Warnings & Recommendations**: Personalized academic guidance

## 🔌 API Endpoints

### Core Endpoints

#### Get Complete Analysis

```http
GET /api/transcript/analyze/{studentId}
```

Returns complete transcript with analysis including GPA calculations, course categorization, and graduation assessment.

#### Get Transcript Data Only

```http
GET /api/transcript/{studentId}
```

Returns structured transcript data without analysis.

#### Check Availability

```http
GET /api/transcript/check/{studentId}
```

Verifies if transcript is accessible for the given Student ID.

### JSON Data Endpoints

#### Get Structured JSON

```http
GET /api/transcript/json/{studentId}
```

Returns complete transcript analysis as structured JSON data.

#### Get Summary

```http
GET /api/transcript/summary/{studentId}
```

Returns concise summary of key academic metrics.

#### Refresh Data

```http
POST /api/transcript/refresh/{studentId}
```

Forces fresh fetch from AUCA systems (clears any caching).

### Example Response Structure

```json
{
  "success": true,
  "message": "Transcript analyzed successfully",
  "data": {
    "transcript": {
      "studentInfo": {
        "studentId": "12345",
        "studentName": "Student Name",
        "major": "Software Engineering",
        "faculty": "Information Technology"
      },
      "academicSummary": {
        "cumulativeGpa": 3.04,
        "totalCreditsEarned": 127,
        "totalCreditsAttempted": 134
      },
      "courses": [...],
      "courseStatistics": {...}
    },
    "analysis": {
      "graduationStatus": "ON_TRACK",
      "academicStanding": "GOOD_STANDING",
      "creditsRemaining": 113,
      "completionPercentage": 52.9,
      "warnings": [...],
      "recommendations": [...]
    }
  }
}
```

## 📊 AUCA Grading System

### Grade Conversion

| AUCA Score | Letter Grade | GPA Points | Description       |
| ---------- | ------------ | ---------- | ----------------- |
| 16.0-20.0  | A            | 3.2-4.0    | Grand Distinction |
| 14.0-15.9  | B            | 2.8-3.1    | Distinction       |
| 12.0-13.9  | C            | 2.4-2.7    | Satisfaction      |
| 10.0-11.9  | D            | 1.0-2.3    | Pass              |
| 0.0-9.9    | F            | 0.0        | Fail              |

### Credit Requirements

- **Total Credits**: 240 credits for graduation
- **General Education**: 60 credits
- **Major Core**: 120 credits
- **Electives**: 60 credits
- **Minimum GPA**: 2.0 overall

## 🔧 Configuration

### Application Properties

```properties
# Server Configuration
server.port=8080

# AUCA Integration
auca.transcript.base-url=https://registration.auca.ac.rw/verifytranscript/
auca.transcript.timeout=30s

# Graduation Requirements
auca.graduation.minimum-credits=240
auca.graduation.minimum-gpa=2.0
```

### Logging

```properties
# Logging Configuration
logging.level.rw.ac.auca.path2Grad=INFO
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```

## 🛠️ Development

### Project Structure

```
src/main/java/rw/ac/auca/path2Grad/
├── controller/          # REST controllers
├── service/            # Business logic
├── model/              # Data models
├── dto/                # Data transfer objects
└── config/             # Configuration classes

src/main/resources/
├── templates/          # Thymeleaf templates
├── static/             # CSS, JS, images
└── application.properties

sample-data/
├── Transcript_sample-1.pdf
└── demo-transcript-sample.json
```

### Key Classes

#### Models

- `Transcript`: Complete transcript representation
- `Course`: Individual course data
- `StudentRecord`: Student information
- `GpaAnalysis`: Analysis results

#### Services

- `TranscriptService`: Main transcript operations
- `PdfService`: PDF fetching and extraction
- `TranscriptParserService`: AUCA-specific parsing
- `AnalysisService`: Academic analysis calculations
- `JsonTranscriptService`: JSON conversion utilities

### Testing

```bash
# Run tests
mvn test

# Test with sample data
curl http://localhost:8080/api/transcript/analyze/12345
```

## 📈 Features in Detail

### GPA Analysis

- **Cumulative GPA**: Overall academic performance
- **Major GPA**: Performance in major-specific courses
- **Semester Trends**: GPA progression over time
- **Academic Standing**: Dean's List, Good Standing, Probation, etc.

### Course Categorization

- **General Education**: Liberal arts requirements
- **Major Core**: Required courses for the major
- **Major Electives**: Optional courses within the major
- **Free Electives**: Any courses for credit
- **Special Categories**: Capstone, Internship, Research

### Graduation Assessment

- **Credit Analysis**: Total earned vs. required
- **Category Progress**: Progress in each requirement area
- **Failed Course Tracking**: Courses needing retakes
- **Timeline Estimation**: Projected graduation semester

### Warnings & Recommendations

- **Academic Alerts**: Low GPA, failed courses, missing requirements
- **Strategic Guidance**: Course selection recommendations
- **Timeline Advice**: Suggestions for staying on track

## 🎨 Frontend Features

### Modern UI Components

- **Responsive Design**: Works on desktop, tablet, and mobile
- **Progress Bars**: Visual representation of completion
- **Interactive Charts**: GPA trends and progress tracking
- **Filtering & Sorting**: Easy course data exploration
- **Real-time Updates**: Fresh data with refresh functionality

### User Experience

- **Single-Page Navigation**: Smooth transitions between views
- **Loading Indicators**: Clear feedback during data fetching
- **Error Handling**: User-friendly error messages
- **Accessibility**: Screen reader friendly, keyboard navigation

## 🔒 Security & Privacy

- **No Data Storage**: Transcripts are fetched in real-time, not stored
- **Secure PDF Fetching**: Direct connection to official AUCA systems
- **Input Validation**: Student ID format verification
- **Error Handling**: Graceful handling of invalid requests

## 🚀 Deployment

### Local Development

```bash
mvn spring-boot:run
```

### Production Deployment

```bash
# Build JAR
mvn clean package

# Run production server
java -jar target/path2Grad-0.0.1-SNAPSHOT.jar
```

### Docker Deployment

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/path2Grad-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 📞 Support

### Common Issues

1. **Transcript Not Found**: Verify Student ID format and availability
2. **PDF Parsing Errors**: Check if transcript format has changed
3. **Connection Issues**: Verify internet connectivity to AUCA systems

### Student ID Format

- Must be numeric (3-10 digits)
- Example: `12345`
- Contact AUCA Registrar's Office for assistance

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is developed for educational purposes for AUCA students and faculty.

## 🎓 About AUCA

The Adventist University of Central Africa (AUCA) is a leading institution of higher education in Central Africa, promoting academic excellence and intellectual development through Adventist education.

---

**Built with ❤️ for AUCA Students**

_Track your path to graduation with confidence!_
