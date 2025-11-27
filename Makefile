.PHONY: build test run coverage docker-up docker-down clean

build:
	./mvnw clean package

test:
	./mvnw test

run:
	./mvnw spring-boot:run

coverage:
	./mvnw test jacoco:report

docker-up:
	docker compose up --build -d

docker-down:
	docker compose down -v

clean:
	./mvnw clean
