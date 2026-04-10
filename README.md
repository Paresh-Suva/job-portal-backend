# Job Portal Backend (Spring Boot)

## Overview

A backend system for a Job Portal that allows students to search and apply for jobs, while recruiters can post and manage job listings.

## Tech Stack

* Java 21
* Spring Boot
* Spring Security (JWT)
* Spring Data JPA (Hibernate)
* MySQL
* Lombok

## Features

* User Authentication (JWT-based)
* Role-based Access Control (STUDENT / RECRUITER)
* Job Management (CRUD + Pagination + Sorting)
* Job Search & Filtering
* Job Application System
* Saved Jobs (Bookmark feature)
* Job Recommendation System
* Global Exception Handling
* Standard API Response Structure
* Audit Fields (createdAt, updatedAt)
* Swagger API Documentation

## Security

* JWT Authentication
* BCrypt Password Encryption
* Role-based API access

## API Testing

* Tested using Postman
* Includes authentication, job flow, and application flow

## API Examples

* POST /api/auth/register
* POST /api/auth/login
* GET /api/jobs?page=0&size=5
* POST /api/applications/apply
