# ABC StaffCare
### AI-Powered Hospital Employee Management and Policy Assistance Portal

ABC StaffCare is a web-based employee portal developed for ABC Multispeciality Hospital (demo project). It allows hospital employees to securely log in, view their profile, access announcements, and ask questions about hospital policies through an AI-powered assistant.

## Features

- **Employee Login:** Secure authentication using Spring Security.
- **Dashboard:** Employee home page after successful login.
- **Employee Profile:** View employee information.
- **Announcements:** View active hospital announcements.
- **AI Policy Assistant:** Ask questions about hospital policies using Retrieval-Augmented Generation (RAG).
- **Source References:** View document sources supporting AI-generated answers.
- **Secure Logout:** End the employee session securely.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| MySQL | Relational database |
| Flyway | Database migrations |
| Thymeleaf | Server-side UI |
| HTML, CSS, JavaScript | Frontend |
| Groq API | AI-generated responses |
| Ollama | Text embeddings |
| ChromaDB | Vector database for RAG |
| Maven | Build and dependency management |

## Application Architecture

1. Employee logs in using registered credentials.
2. Spring Security authenticates the employee.
3. Employee information and announcements are retrieved from MySQL.
4. When an employee asks a policy question, the RAG service retrieves relevant document content.
5. Ollama generates embeddings for document retrieval.
6. ChromaDB stores and searches document vectors.
7. Groq generates an answer using the retrieved context.
8. The assistant displays the answer and available source references.

## Project Structure

```text
src/
├── main/
│   ├── java/com/abcstaffcare/abc_staffcare/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── resources/
│       ├── db/migration/
│       ├── static/
│       ├── templates/
│       └── application.properties
└── test/
```

## Prerequisites

- Java 17
- MySQL 8
- Ollama
- Maven (or the included Maven wrapper)
- Groq API key
- ChromaDB

## Configuration

1. Create a MySQL database named `abc_staffcare`.
2. Configure the required environment variables.
3. Ensure MySQL, Ollama, and ChromaDB are available.
4. Make sure the required Ollama embedding model is installed.

Example PowerShell environment variables:

```powershell
$env:DB_PASSWORD="your_mysql_password"
$env:GROQ_API_KEY="your_groq_api_key"

$env:STAFFCARE_INITIAL_EMPLOYEE_EMAIL="employee@abcstaffcare.com"
$env:STAFFCARE_INITIAL_EMPLOYEE_NUMBER="ABC001"
$env:STAFFCARE_INITIAL_EMPLOYEE_NAME="Test Employee"
$env:STAFFCARE_INITIAL_EMPLOYEE_DESIGNATION="Staff Nurse"
$env:STAFFCARE_INITIAL_EMPLOYEE_PASSWORD="your_employee_password"
```

Optional employee department configuration:

```powershell
$env:STAFFCARE_INITIAL_EMPLOYEE_DEPARTMENT="Your Department"
```

Use your own credentials. Never commit actual passwords or API keys to GitHub.

## Run the Application

Open the project directory in the terminal and execute:

```powershell
.\mvnw.cmd spring-boot:run
```

Open your browser:

```text
http://localhost:8080
```

## Run Tests

```powershell
.\mvnw.cmd test
```

## Project Scope

This version focuses on the employee-facing portal. It includes employee authentication, profile access, announcements, and AI-powered policy assistance.

The hospital name and sample policy document are used for demonstration purposes. This project is not intended for production hospital use without further security, privacy, and deployment reviews.

## Author

**Thenmozhi**

ABC StaffCare – AI-Powered Hospital Employee Management and Policy Assistance Portal