# OpenTriviaQuiz

A **full-stack trivia application** that lets users answer 10 random questions fetched from the Open Trivia API.
Built with **Java Spring Boot** (backend) and **React + TypeScript** (frontend).

---

## Backend Setup

### Requirements

* Java 17+
* Maven

### Steps

1. Navigate to the backend folder:

   ```bash
   cd opentrivia-backend
   ```
2. Run the application:

   ```bash
   mvn spring-boot:run
   ```

   Or run the main class `OpentriviaApplication.java` from your IDE.

---

## Frontend Setup

### Requirements

* Node.js 18+
* npm or yarn

### Steps

1. Navigate to the frontend folder:

   ```bash
   cd opentrivia-frontend
   ```
2. Install dependencies:

   ```bash
   npm install
   ```
3. Start the development server:

   ```bash
   npm run dev
   ```
4. Open [http://localhost:5173](http://localhost:5173) in your browser.

---

## Usage

* Click **Start Quiz** to fetch 10 trivia questions.
* Select your answers and click **Submit Answers**.
* After submission, your score is displayed.
* Click **New Quiz** to retry with a fresh set of questions.

---

## Notes

* Make sure the backend is running before starting the frontend.
* The frontend communicates with the backend via HTTP requests.
