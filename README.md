# AI Chat Socket Server

A simple Kotlin-based TCP socket server that provides an AI chatbot interface via OpenRouter API with command-line interaction.

## Features

- TCP socket server on port 5001 with password authentication
- Simple command-line interface: `/start`, `/stop`, `/exit`
- AI chat integration via OpenRouter API using Google Gemini Flash
- Environment-based API key configuration
- Multi-client support with thread-based concurrency
- Easy to deploy on VPS

## Requirements

- Java 17 or higher
- OpenRouter API key (free tier available)

## Setup

1. Clone the repository
2. Set up environment variables (copy `.env.example` to `.env` and fill in your OpenRouter API key):

```bash
cp .env.example .env
```

Edit `.env` file with your OpenRouter API key:
```
OPENROUTER_API_KEY=your_openrouter_api_key_here
```

**Note:** The server password is currently hardcoded in `AIChatApp.kt` (line 33: `val password = "yourpassword123"`). Change this value in the source code before deployment.

3. Build the application:

```bash
./gradlew shadowJar
```

This will create `build/libs/ai-chat-app.jar` (standalone executable JAR)

## Running the Application

### Using the built JAR:

```bash
# Set environment variables and run
export OPENROUTER_API_KEY=your_key
export AUTH_USERNAME=admin
export AUTH_PASSWORD=password123
export SERVER_PORT=8080
java -jar build/libs/ai-chat-app.jar
```

### Using Docker (optional):

```dockerfile
FROM openjdk:17-alpine
COPY build/libs/ai-chat-app.jar /app/
WORKDIR /app
CMD ["java", "-jar", "ai-chat-app.jar"]
```

## API Usage

### 1. Login

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

Response:
```json
{"token": "token_1234567890_admin"}
```

### 2. Start Chat Session

```bash
curl -X POST http://localhost:8080/command \
  -H "Authorization: Bearer token_1234567890_admin" \
  -H "Content-Type: application/json" \
  -d '{"command": "/start"}'
```

### 3. Send Message to AI

```bash
curl -X POST http://localhost:8080/chat \
  -H "Authorization: Bearer token_1234567890_admin" \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello, how are you?"}'
```

### 4. Stop Chat Session

```bash
curl -X POST http://localhost:8080/command \
  -H "Authorization: Bearer token_1234567890_admin" \
  -H "Content-Type: application/json" \
  -d '{"command": "/stop"}'
```

### 5. Logout

```bash
curl -X POST http://localhost:8080/command \
  -H "Authorization: Bearer token_1234567890_admin" \
  -H "Content-Type: application/json" \
  -d '{"command": "/logout"}'
```

## Health Check

```bash
curl http://localhost:8080/health
```

## Deployment on VPS

1. Copy the JAR file to your VPS
2. Set up environment variables (use systemd service or docker)
3. Run the application:

```bash
java -jar ai-chat-app.jar
```

### Systemd Service Example:

Create `/etc/systemd/system/ai-chat.service`:

```ini
[Unit]
Description=AI Chat Service
After=network.target

[Service]
Type=simple
User=youruser
Environment="OPENROUTER_API_KEY=your_key"
Environment="AUTH_USERNAME=admin"
Environment="AUTH_PASSWORD=your_secure_password"
Environment="SERVER_PORT=8080"
WorkingDirectory=/path/to/app
ExecStart=/usr/bin/java -jar ai-chat-app.jar
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

Then enable and start:
```bash
sudo systemctl daemon-reload
sudo systemctl enable ai-chat
sudo systemctl start ai-chat
```

## Security Notes

- Change default username and password before deployment
- Use HTTPS in production (consider using nginx as reverse proxy with SSL)
- The bearer tokens are simple and stored in memory (not persistent across restarts)
- Consider implementing rate limiting for production use

## License

MIT