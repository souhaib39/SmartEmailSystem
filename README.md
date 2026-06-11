# access the application
# Backend API : http://localhost:9090



# Services:
|Service   |  Port   |     description             |
|----------|---------|-----------------------------|
|n8n       |5678     | workflow n8n automasi       |
|postgres  |5432     | PostgreSQL database         |
|springboot|9090     | Spring boot REST API        |

Groq API Key => Bearer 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

http://localhost:9090/swagger-ui/index.html#/

1. Stop and remove the Spring Boot container

-> docker compose stop springboot
-> docker compose rm -f springboot

2. Remove the Spring Boot image

-> docker rmi smartemailsystem-springboot

=> Whenever you make changes to your Java code or your Dockerfile and want to spin it back up fresh, you can combine the down, build, and up steps for just that one service in a single command:

-> docker compose up -d --build springboot

-> docker compose up -d --build

-> docker logs -f smartemailsystem-springboot-1


_____________________________________________________________________________________
ngrok http 9090 


