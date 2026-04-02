# **Spring Boot \+ PostgreSQL Deployment Guide on [Render](https://dashboard.render.com/) Using Docker**

This document provides a complete step-by-step guide to deploy a Spring Boot application with PostgreSQL database on Render using Docker. It includes database setup, environment variables configuration, Dockerfile setup, application.yml configuration, and common error fixes.

## **1\. Prerequisites**

\- Spring Boot application working locally

\- PostgreSQL working locally

\- Project pushed to GitHub

\- Dockerfile included in project root

## **2\. Create PostgreSQL Database on Render**

Steps:

1\. Go to render.com

2\. Click New → PostgreSQL

3\. Provide database name

4\. Choose region (closest to users)

5\. Click Create Database

6\. Wait until status becomes Available

After creation, copy the following from the dashboard:  
\- Internal Database Host  
\- Database Name  
\- Username  
\- Password

## **3\. Convert Render Database URL to JDBC Format**

Render provides a database URL in this format:  
postgres://user:password@host:5432/database

This cannot be directly used in Spring Boot.

You must convert it into JDBC format:  
jdbc:postgresql://host:5432/database

Username and password must be set separately as environment variables.

## **4\. Correct Environment Variables on Render**

Go to Web Service → Environment and add:

DB\_URL \= jdbc:postgresql://HOST:5432/DATABASE

DB\_USER \= your\_database\_username

DB\_PASS \= your\_database\_password

## **5\. application.yml Configuration**

Use the following configuration in application.yml:

spring:  
  datasource:  
    url: ${DB\_URL}  
    username: ${DB\_USER}  
    password: ${DB\_PASS}  
    driver-class-name: org.postgresql.Driver

  jpa:  
    hibernate:  
      ddl-auto: update  
    database-platform: org.hibernate.dialect.PostgreSQLDialect  
    show-sql: true

server:  
  port: ${PORT:8080}

## **6\. Dockerfile (Multi-Stage Build)**

Use this production-ready Dockerfile:

\# Stage 1: Build  
FROM maven:3.9.6-eclipse-temurin-17 AS builder  
WORKDIR /app  
COPY pom.xml .  
RUN mvn dependency:go-offline  
COPY src ./src  
RUN mvn clean package \-DskipTests

\# Stage 2: Run  
FROM eclipse-temurin:17-jre  
WORKDIR /app  
COPY \--from=builder /app/target/\*.jar app.jar  
ENTRYPOINT \["java","-jar","app.jar"\]

## **7\. Deploy Web Service on Render**

1\. Click New → Web Service

2\. Connect GitHub repository

3\. Render detects Dockerfile automatically

4\. Add environment variables

5\. Click Deploy

## **8\. Common Errors and Solutions**

Error: Unable to determine Dialect without JDBC metadata

Cause: Missing or incorrect DB\_URL or environment variables.

Solution: Ensure JDBC URL is correct and dialect is specified.

Error: Driver org.postgresql.Driver claims to not accept jdbcUrl

Cause: Username and password embedded in JDBC URL.

Solution: Remove credentials from URL and set separately.

## **9\. Insights**

\- Difference between postgres:// URI and jdbc:postgresql:// format  
\- Importance of environment variables in cloud deployments

## **10\. Final Deployment Architecture**

GitHub Repository  
        ↓  
Render (Docker Build)  
        ↓  
Spring Boot Container  
        ↓  
Render PostgreSQL Database