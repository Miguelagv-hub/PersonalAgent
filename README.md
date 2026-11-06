PersonalAgent 🤖

Una aplicación Android de organización personal y seguimiento de actividades desarrollada con Java y Android Studio.

A personal organization and activity-tracking Android application developed with Java and Android Studio.

🇪🇸 Español

📌 Sobre el proyecto

PersonalAgent es un proyecto personal de desarrollo de software creado para reunir en una única aplicación Android distintas funcionalidades relacionadas con la organización personal y el seguimiento de actividades.

El proyecto se centra en el desarrollo de aplicaciones móviles, la gestión de datos y la integración de diferentes funcionalidades para ofrecer una experiencia práctica y organizada.

✨ Funcionalidades

Gestión de tareas: Organización y administración de tareas personales.

Entrenamiento: Registro y organización de actividades relacionadas con el entrenamiento.

Descanso: Funcionalidades relacionadas con el descanso.

Estadísticas: Consulta de datos y seguimiento de la actividad personal.

Autenticación de usuarios: Funcionalidad de inicio de sesión.

Integración con Firebase: Soporte para la gestión de tareas familiares y funcionalidades en la nube, según la implementación disponible.

🛠️ Tecnologías utilizadas

Lenguaje de programación: Java

Entorno de desarrollo: Android Studio

Base de datos: SQLite

Servicios en la nube: Firebase

Control de versiones: Git y GitHub

🔒 Análisis de Seguridad y Mejoras Técnicas

Con el objetivo de mantener estándares de calidad y buenas prácticas de desarrollo seguro, se han identificado las siguientes áreas de mejora y riesgos potenciales:

Operaciones de Base de Datos en el Hilo Principal:

Riesgo: Consultar SQLite de forma síncrona en el hilo principal mediante DatabaseHelper puede provocar bloqueos o avisos de tipo ANR (Application Not Responding).

Mitigación: Migrar operaciones pesadas a hilos secundarios o tareas asíncronas.

Gestión de Credenciales:

Riesgo: Los flujos locales de autenticación (LoginActivity y RegisterActivity) carecen de cifrado avanzado para datos sensibles.

Mitigación: Integrar almacenamiento seguro para credenciales y hashes.

Validación de Entradas:

Riesgo: Posibles excepciones por referencias nulas ante formularios vacíos.

Mitigación: Reforzar controles de entrada en las pantallas.

🎯 Objetivos del proyecto

Mejorar las habilidades prácticas de programación en Java.

Adquirir experiencia en el desarrollo de aplicaciones Android.

Trabajar con persistencia de datos y gestión de bases de datos.

Integrar funcionalidades de una aplicación con servicios backend.

Aplicar conceptos de desarrollo de software en un proyecto personal práctico.

Recién graduado en Desarrollo de Aplicaciones Multiplataforma (DAM), interesado en Java, desarrollo Android, tecnologías backend y ciberseguridad.

🇬🇧 English

📌 About the Project

PersonalAgent is a personal software development project created to bring everyday organization and activity tracking into a single Android application.

The project focuses on Android development, data management, and the integration of different features to provide a practical and organized user experience.

✨ Features

Task Management: Organize and manage personal tasks.

Training: Track and organize training-related activities.

Rest: Include rest-related functionality.

Statistics: Review personal activity data.

User Authentication: Login functionality.

Firebase Integration: Support for family task management and cloud-based functionality, where implemented.

🛠️ Technologies

Programming Language: Java

Development Environment: Android Studio

Database: SQLite

Cloud Services: Firebase

Version Control: Git and GitHub

🔒 Security Analysis & Technical Improvements (Code Review)

To maintain high software engineering standards and demonstrate a proactive approach to application security, the following architectural growth areas and potential risks have been identified:

Main Thread Database Operations:

Risk: Performing synchronous SQLite queries via DatabaseHelper on the main UI thread can cause performance bottlenecks or Application Not Responding (ANR) warnings under heavy load.

Mitigation: Move data read/write tasks to background threads or implement asynchronous patterns.

Credential Management & Storage:

Risk: Local authentication flows (LoginActivity and RegisterActivity) lack encrypted local storage for sensitive user credentials.

Mitigation: Implement secure token storage or password hashing structures.

Null Safety & Validation:

Risk: Potential runtime exceptions (NullPointerException) when dealing with empty form inputs.

Mitigation: Add robust input validation safeguards across activities.

🎯 Project Goals

Improve practical Java programming skills.

Gain experience in Android application development.

Work with data persistence and database management.

Integrate application features and backend services.

Apply software development concepts to a real-world personal project.

👨‍💻 Author

Software Development graduate (DAM) interested in Java, Android development, backend technologies, and cybersecurity.

This project is part of my ongoing software development learning journey.

Este proyecto forma parte de mi proceso de aprendizaje y desarrollo continuo en programación.
