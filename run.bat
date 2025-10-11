@echo off
REM Compile all Java files in the src/ directory with required JARs
javac -cp ".;libs/jakarta.mail-api-2.1.3.jar;libs/jakarta.activation-api-2.1.3.jar;libs/jakarta.mail-2.0.1.jar;libs/mysql-connector-j-9.4.0.jar" *.java

REM Run the main class (replace WelcomePage with your main class)
java -cp ".;libs/jakarta.mail-api-2.1.3.jar;libs/jakarta.activation-api-2.1.3.jar;libs/jakarta.mail-2.0.1.jar;libs/mysql-connector-j-9.4.0.jar" welcomepage

pause
