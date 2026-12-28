# Spring AI Customer Support Service

A Spring Boot REST service that generates customer support replies using LLMs through Spring AI. Requests are served by Grok, with automatic fallback to a secondary Grok model and then OpenAI when a provider call fails.

## Prerequisites

- Java 25
- Grok (xAI) API key
- OpenAI API key

## Configuration

| Environment variable | Required | Description |
|---|---|---|
| `GROK_API_KEY` | Yes | API key for Grok (xAI) |
| `OPENAI_API_KEY` | Yes | API key for OpenAI, used as the last fallback |

Models, base URL and temperature are configured in `src/main/resources/application.yaml`.

## Running locally

```bash
export GROK_API_KEY=<grok-api-key>
export OPENAI_API_KEY=<openai-api-key>

./gradlew bootRun
```

The service starts on `http://localhost:8080`.

## API

Both endpoints accept a required `provider` query parameter that selects where the fallback chain starts:

| Value | Fallback chain |
|---|---|
| `primary` | Grok model 1 → Grok model 2 → OpenAI |
| `secondary` | Grok model 2 → OpenAI |

### Generate a reply

`POST /api/v1/support/reply?provider={provider}`

**Request**

```bash
curl -X POST "http://localhost:8080/api/v1/support/reply?provider=primary" \
  -H "Content-Type: application/json" \
  -d '{
        "customerName": "Rahul",
        "complaint": "Mera order 50 minute late aaya aur khaana thanda tha",
        "tone": "polite"
      }'
```

**Response** `200 OK`

```json
{
  "reply": "Hi Rahul, I am an AI support agent and happy to help you. Sorry your order was 50 minutes late and the food was cold. Our customer support team will check for refunds.",
  "model": "grok-4.7",
  "inputTokens": 301,
  "outputTokens": 40,
  "finishReason": "STOP"
}
```

### Stream a reply

`POST /api/v1/support/reply/stream?provider={provider}`

**Request**

```bash
curl -N -X POST "http://localhost:8080/api/v1/support/reply/stream?provider=primary" \
  -H "Content-Type: application/json" \
  -d '{
        "customerName": "Rahul",
        "complaint": "Mera order 50 minute late aaya aur khaana thanda tha",
        "tone": "polite"
      }'
```

**Response** `200 OK`, `Content-Type: text/event-stream`

```text
...

data:  agent

data:  support

data:  AI

data:  an

data:  am

data:  I

data: ,

data:  Rahul

data: Hi
```

Each `data:` event carries one token. The client concatenates the tokens in order to build the full reply.

### Error responses

| Status | Cause |
|---|---|
| `400 Bad Request` | Invalid or missing `provider`, or a blank request field |
| `503 Service Unavailable` | All providers in the fallback chain failed |

Invalid `provider` and `503` errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details:

```json
{
  "title": "Service Unavailable",
  "status": 503,
  "detail": "We're facing some issue connecting you with our agents, please try again later"
}
```
