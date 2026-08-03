# Audible — Audio-Based E-Commerce Web Application

Audible is a full-stack, secure, and responsive audio-based e-commerce web application that enables users to browse, search, purchase, and stream audiobooks in real-time. Built with a React & TypeScript frontend and a Java Spring Boot backend, it provides a comprehensive end-to-end user experience, from catalog discovery to secure credit card processing and immediate library addition for playback.

---

## 🚀 Key Features

*   **User Authentication & Security**: Complete user registration and login utilizing secure JWT-based tokens and role-based access control.
*   **Audiobook Catalog & Search**: Browse, filter, and search through a dynamic database of audiobooks, complete with detail pages showing book descriptors and metadata.
*   **Persistent Shopping Cart**: A seamless add-to-cart, modify quantity, and checkout flow.
*   **Secure Payment Integration**: Implemented advanced security measures including credit card tokenization checks, format validation (CVV checks), and frontend/backend idempotency controls to prevent double-billing.
*   **User Library & Audio Streaming**: Purchased audiobooks are immediately added to the user's library, unlocking a built-in media player for web-based streaming.

---

## 🛠️ Tech Stack

### Backend
*   **Language & Framework**: Java, Spring Boot
*   **Security**: Spring Security, JWT (JSON Web Tokens)
*   **Database & ORM**: MySQL, Spring Data JPA, Hibernate
*   **Testing**: JUnit, Mockito, Postman

### Frontend
*   **Language & Framework**: React (Single Page Application), TypeScript
*   **Styling**: Tailwind CSS
*   **State Management**: Redux Toolkit (for Auth and Cart state)

---

## 📁 Repository Structure

```text
├── audible-backend/     # Spring Boot application (REST APIs)
├── audible-frontend/    # React TypeScript application (UI)
└── .gitignore           # Multi-project workspace Git configuration
```

---

## ⚙️ Getting Started

### Prerequisites
*   **Java JDK 17** or higher
*   **Node.js v18** or higher
*   **MySQL Server**

---

### Backend Setup (`audible-backend`)

1.  Navigate to the backend directory:
    ```bash
    cd audible-backend
    ```
2.  Configure your MySQL database connection in `src/main/resources/application.properties`:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/audible_db
    spring.datasource.username=YOUR_MYSQL_USERNAME
    spring.datasource.password=YOUR_MYSQL_PASSWORD
    ```
3.  Build and run the Spring Boot application:
    ```bash
    ./mvnw spring-boot:run
    ```

---

### Frontend Setup (`audible-frontend`)

1.  Navigate to the frontend directory:
    ```bash
    cd audible-frontend
    ```
2.  Install dependencies:
    ```bash
    npm install
    ```
3.  Start the local development server:
    ```bash
    npm run dev
    ```
    The application will run on `http://localhost:5173` (or the port specified in terminal).

---

## 🔒 Security Best Practices Implemented

*   **Sensitive Data Protection**: Excluded credentials, IDE configurations, and `node_modules` from Git tracking using workspace-level `.gitignore` rules.
*   **Payment Guardrails**: Strictly validated payment payloads on the backend (expiration date checks, CVV regex pattern verification) and handled transaction locking on the frontend to avoid race conditions.
