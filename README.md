# Real-Time Chat Application in Java

A minimal, production-grade real-time chat application written in Java. This project demonstrates key enterprise Java concepts: Maven, Servlets, JDBC, WebSockets, Java Collections, Multithreading, OOP design, and robust exception handling — packaged in a clean, self-contained architecture.

Designed for a junior Java developer interview showcase, prioritizing **correctness, code clarity, and architectural soundness** over bloat.

---

## 🛠️ Tech Stack & Key Choices
*   **Java 17** (LTS) - Leveraging modern syntax features.
*   **Maven** - Clean build and dependency management.
*   **Embedded Jetty 11** (via `jetty-maven-plugin`) - Servlet container + WebSocket runtime running out-of-the-box with a single command (no manual Tomcat setup or WAR deployment needed).
*   **SQLite** (via `sqlite-jdbc`) - Self-contained, file-based database requiring zero configuration or external setup.
*   **Jakarta WebSocket** (`@ServerEndpoint`) - Standard, framework-free WebSocket endpoint implementation.
*   **Vanilla HTML5 + Modern CSS + JS** - Clean dark-themed user interface, completely dependency-free, styled using CSS flexbox/grid and modern variables.

---

## 🏗️ Project Architecture & Design Patterns
1.  **Model-View-Controller (MVC) & Data Access Object (DAO)**
    *   `User` and `Message` are designed as plain data transfer classes (POJOs).
    *   Database CRUD logic is cleanly encapsulated in `UserDao` and `MessageDao`.
    *   No raw SQL queries or DB connections are leaked to the Servlet or WebSocket layers.
2.  **Thread Safety & Collections**
    *   WebSockets operate in a multithreaded environment. Active client sessions are tracked using a static `ConcurrentHashMap<String, Session>` (mapping username to WebSocket session).
    *   Broadcasting iterates over this concurrent collection safely without triggering `ConcurrentModificationException`.
3.  **Authentication & Handshake Context Sharing**
    *   HTTP Sessions and WebSocket contexts are separate. To bridge this, a custom `ServerEndpointConfig.Configurator` (`HttpSessionConfigurator`) extracts the username from the standard `HttpSession` during the initial handshake, storing it securely inside the WebSocket session’s properties.
    *   Access to the chat page (`chat.html`) is restricted using a standard `AuthFilter` checking HTTP Session validity.
4.  **Robust Exception Handling**
    *   Custom business-logic exceptions (`AuthException` and `InvalidMessageException`) are used to handle bad logins or oversized/empty messages.
    *   Exceptions are caught at the servlet/endpoint boundary to prevent raw stack traces from leaking to the frontend.
5.  **Secure Database Operations**
    *   All queries utilize `PreparedStatement` to protect against SQL Injection.
    *   `DBUtil` handles automated schema initialization from `schema.sql` on first database access.

---

## 📂 Directory Structure
```
realtime-chatroom/
├── pom.xml                        # Maven configuration
├── README.md                      # Project documentation
├── src/main/java/com/chatapp/
│   ├── model/
│   │   ├── User.java              # User data model
│   │   └── Message.java           # Message data model
│   ├── dao/
│   │   ├── UserDao.java           # Database logic for users
│   │   └── MessageDao.java        # Database logic for chat logs
│   ├── servlet/
│   │   ├── RegisterServlet.java   # User registration handler
│   │   ├── LoginServlet.java      # User login & session setup
│   │   ├── LogoutServlet.java     # Destroys sessions and redirects
│   │   ├── MessagesServlet.java   # Serves recent chat logs (JSON)
│   │   ├── UsernameServlet.java   # Returns active session username
│   │   └── AuthFilter.java        # Blocks unauthenticated access to chat
│   ├── websocket/
│   │   └── ChatEndpoint.java      # Handles WebSockets & broadcasts
│   ├── util/
│   │   ├── DBUtil.java            # SQLite connection helper & schema run
│   │   └── PasswordUtil.java      # MessageDigest SHA-256 password hashing
│   └── exception/
│       ├── AuthException.java     # Authentication exceptions
│       └── InvalidMessageException.java # Chat verification exceptions
├── src/main/resources/
│   └── schema.sql                 # SQLite schema declaration
└── src/main/webapp/
    ├── index.html                 # Login / Register forms page
    └── chat.html                  # Core chat interface & WebSocket client
```

---

## 🚀 Running the Application
### Prerequisites
*   Java 17 (JDK)
*   Maven

### Steps
1.  **Clone the Repository** and navigate to the project directory:
    ```bash
    git clone <your-repo-url>
    cd realtime-chatroom
    ```
2.  **Start the Server**:
    Run the following command in the project root:
    ```bash
    mvn jetty:run
    ```
    This will compile the project, run the SQLite database schema setup (`schema.sql` creates `chatapp.db`), and start the embedded Jetty web server on port `8080`.

3.  **Access the Application**:
    Open your browser and navigate to:
    ```
    http://localhost:8080/
    ```
    *   Open a **normal browser tab** to register and login as `UserA`.
    *   Open an **Incognito / Private tab** to register and login as `UserB`.
    *   Send messages and watch them sync in real time over WebSockets!
