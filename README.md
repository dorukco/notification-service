# Notification Service

This repository contains the code for a notification service that supports multiple messaging platforms.

## Requirements

* JDK 21 or newer & Gradle for development.

## Running the application locally

* Tests: `./gradlew test`.
* Build: `./gradlew build`.
* Start the service locally: `./gradlew run`.

## Building the Docker image

* Run `./gradlew clean build` to build the application. 
* Run `docker build -t notification-service .` to build a docker image.
* Run `docker run -p 8080:8080 notification-service` to run the docker image.

### Technologies

This application is based on Ktor framework. The most notable ones are:

* [Ktor](https://ktor.io/)
* [Exposed](https://github.com/JetBrains/Exposed)
* [H2 Database](https://www.h2database.com/)
* [Koin](https://insert-koin.io/)
* [MockK](https://mockk.io/)