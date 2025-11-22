@echo off
mvn install && mvn verify && mvn validate && mvn spring-boot:run