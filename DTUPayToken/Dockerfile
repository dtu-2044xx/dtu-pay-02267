# @author Miklos (s240069)
FROM eclipse-temurin:21
COPY target/lib /usr/src/lib
COPY target/DTUPayToken-1.0.0.jar /usr/src/
WORKDIR /usr/src/
CMD ["java", "-Xmx32m", "-jar", "DTUPayToken-1.0.0.jar" ]
