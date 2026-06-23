@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-26.0.1"
cd /d "%~dp0tools\apache-tomcat-10.1.20"
bin\catalina.bat run
