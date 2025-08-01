# CSV Upload & Validation Application

A full-stack application built with Spring Boot (Java 21) backend and React frontend that allows users to upload CSV files for validation.

## Project Structure

```
PROJECT_ASSIGNMENT/
├── csv-upload-backend/          # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/csvupload/
│   │   │   │       ├── CsvUploadApplication.java
│   │   │   │       ├── controller/
│   │   │   │       │   └── CsvUploadController.java
│   │   │   │       └── service/
│   │   │   │           └── CsvValidationService.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   │       └── java/
│   │           └── com/example/csvupload/
│   │               └── CsvUploadControllerTest.java
│   └── pom.xml
├── csv-upload-frontend/         # React frontend
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── components/
│   │   │   └── CsvUploader.jsx
│   │   ├── api/
│   │   │   └── uploadApi.js
│   │   ├── App.jsx
│   │   └── index.js
│   └── package.json
└── README.md
```

## Features

### Backend (Spring Boot)
- **REST API**: POST `/api/upload-csv` endpoint for CSV file upload
- **CSV Validation**: Validates CSV files with Name and DateOfBirth columns
- **Error Handling**: Returns detailed row-wise validation errors
- **Java 21**: Uses modern Java features like `var` and enhanced syntax
- **Dependencies**: Spring Boot Web, Validation, Apache Commons CSV

### Frontend (React)
- **File Upload**: Drag-and-drop CSV file selection
- **Real-time Feedback**: Shows upload progress and validation results
- **Error Display**: Lists all validation errors with row numbers
- **Responsive Design**: Clean, user-friendly interface

## CSV Format Requirements

The CSV file must have:
1. **Header row** with columns: `Name` and `DateOfBirth`
2. **Name**: Cannot be empty
3. **DateOfBirth**: Must be in `yyyy-MM-dd` format (e.g., 1990-01-01)

### Example Valid CSV:
```csv
Name,DateOfBirth
John Doe,1990-01-01
Jane Smith,1985-05-15
Bob Johnson,1992-12-25
```

### Example Invalid CSV (will show errors):
```csv
Name,DateOfBirth
,1990-01-01
Jane Smith,invalid-date
Bob Johnson,1992/12/25
```

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Node.js 16+** and **npm**

## Running the Application

### 1. Start the Backend (Spring Boot)

```bash
# Navigate to backend directory
cd csv-upload-backend

# Install dependencies and run
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### 2. Start the Frontend (React)

```bash
# Navigate to frontend directory (in a new terminal)
cd csv-upload-frontend

# Install dependencies
npm install

# Start the development server
npm start
```

The frontend will start on `http://localhost:3000`

## API Documentation

### Upload CSV Endpoint

**POST** `/api/upload-csv`

**Request:**
- Content-Type: `multipart/form-data`
- Parameter: `file` (CSV file)

**Response Examples:**

**Success:**
```json
{
  "status": "success"
}
```

**Validation Errors:**
```json
{
  "status": "error",
  "errors": [
    {
      "row": 2,
      "message": "Name is missing"
    },
    {
      "row": 3,
      "message": "Invalid DateOfBirth format, expected yyyy-MM-dd"
    }
  ]
}
```

**File Error:**
```json
{
  "status": "error",
  "message": "CSV must contain 'Name' and 'DateOfBirth' columns"
}
```

## Testing

### Backend Tests
```bash
cd csv-upload-backend
mvn test
```

### Frontend Tests
```bash
cd csv-upload-frontend
npm test
```

## Configuration

### Backend Configuration (application.properties)
- Server port: 8080
- Max file size: 10MB
- CORS enabled for frontend

### Frontend Configuration (package.json)
- Proxy configured to backend: `http://localhost:8080`
- React Scripts for development

## Technology Stack

**Backend:**
- Java 21
- Spring Boot 3.2.1
- Spring Web
- Spring Validation
- Apache Commons CSV 1.10.0
- JUnit 5 (for testing)

**Frontend:**
- React 18.2.0
- Modern JavaScript (ES6+)
- Fetch API for HTTP requests
- CSS-in-JS for styling

## Development Notes

- The frontend uses a proxy configuration to avoid CORS issues during development
- The backend includes `@CrossOrigin` annotation for production deployment
- Error handling is implemented at both frontend and backend levels
- The application follows REST API best practices
- Modern Java 21 features are used throughout the backend code
