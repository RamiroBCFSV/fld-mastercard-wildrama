@echo off
setlocal
set "SCRIPT_DIR=%~dp0"
set "MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT %MAVEN_OPTS%"
call "%SCRIPT_DIR%.tools\apache-maven-3.9.9\bin\mvn.cmd" %*

