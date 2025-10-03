FROM openjdk:17-jdk-slim

# Définit le répertoire de travail dans l'image
WORKDIR /app

# Copie le fichier JAR de l'application depuis le répertoire cible vers l'image
# Vous devrez ajuster "target/*.jar" selon votre configuration (ex: build/libs/*.jar pour Gradle)
COPY target/*.jar app.jar

# Définit le point d'entrée pour exécuter l'application lorsque le conteneur démarre
ENTRYPOINT ["java", "-jar", "/app.jar"]