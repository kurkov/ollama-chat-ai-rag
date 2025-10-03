# Ollama Chat AI with RAG

A Spring Boot application that provides a chat interface powered by Ollama's LLM with Retrieval-Augmented Generation (RAG) capabilities. The application allows you to process and query documents using natural language.

## Features

- **AI-Powered Chat**: Interactive chat interface using Ollama's language models
- **Document Processing**: Automatically processes and indexes documents from the `resources/files/` directory
- **Vector Search**: Utilizes pgvector for efficient similarity search
- **Streaming Responses**: Real-time response streaming for better user experience
- **Document Management**: Tracks processed documents to avoid reprocessing

## Prerequisites

- Docker and Docker Compose
- Java 25 or higher (only needed for development)
- Maven (only needed for development)

## Development Setup

### Prerequisites
- Docker Desktop (or Docker Engine) running
- Java 25 or higher
- Maven
- IntelliJ IDEA or your preferred Java IDE

### Step 1: Set up Ollama

1. Clone the repository:
   ```bash
   git clone https://github.com/kurkov/ollama-chat-ai-rag.git
   cd ollama-chat-ai-rag
   ```

2. Start only the Ollama container:
   ```bash
   docker-compose up -d ollama
   ```

3. Pull the required Ollama models:
   ```bash
   # Open a shell in the Ollama container
   docker exec -it ollama-chat-ai-rag-ollama-1 /bin/sh
   
   # Inside the container, pull the required models
   ollama pull llama3.2:1b
   ollama pull nomic-embed-text
   
   # Exit the container
   exit
   ```

4. Stop the Ollama container:
   ```bash
   docker stop ollama-chat-ai-rag-ollama-1
   ```

### Step 2: Run the Application

1. Open the project in your IDE (e.g., IntelliJ IDEA)
2. Run the application by executing `OllamaChatAiRagApplication` from your IDE
3. The application will be available at `http://localhost:8080`

## Adding Documents

1. Place your documents (PDF, DOCX, TXT, etc.) in the `src/main/resources/files/` directory
2. Rebuild and run the application by executing `OllamaChatAiRagApplication` from your IDE

> **Important Note on Performance**
> Document processing (splitting into chunks and adding them to the vector database) can be resource-intensive, especially for large files. This process may:
> - Consume significant CPU and memory resources
> - Take considerable time to complete
> - Potentially slow down your system
>
> **Recommendations:**
> - Start with smaller documents (under 10MB) if you have limited system resources
> - Monitor your system's resource usage during processing
> - Be patient as processing may take several minutes for larger documents

The application will automatically process and index the documents on startup.

## Usage

### API Endpoints

#### Stream Chat Response
```
GET /ask-stream?question=Your question here
```

**Example:**
```bash
curl "http://localhost:8080/ask-stream?question=What is the main topic of the document?"
```

**Response:**
Stream of text responses from the AI model.

### Adding Documents

1. Place your documents (PDF, DOCX, TXT, etc.) in the `src/main/resources/files/` directory
2. Restart the application
3. The application will automatically process and index the documents

## Configuration

### Environment Variables

You can override the following settings via environment variables:

- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_AI_OLLAMA_BASE-URL`: Ollama server URL (default: http://localhost:11434)
- `SPRING_AI_OLLAMA_CHAT_MODEL`: Chat model name (default: llama3.2:1b)
- `SPRING_AI_OLLAMA_EMBEDDING_MODEL`: Embedding model name (default: nomic-embed-text)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [Spring AI](https://spring.io/projects/spring-ai)
- [Ollama](https://ollama.ai/)
- [pgvector](https://github.com/pgvector/pgvector)
