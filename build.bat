@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
where javac >nul 2>nul
if errorlevel 1 (
    echo JDK 17 이상을 설치하고 PATH에 bin 폴더를 추가하세요.
    exit /b 1
)
if not exist lib\ojdbc17.jar (
    echo lib\ojdbc17.jar 파일이 필요합니다.
    exit /b 1
)
if not exist out mkdir out
if not exist build mkdir build
javac --release 17 -encoding UTF-8 -cp "lib\ojdbc17.jar" -sourcepath src -d out src\cafe\CafeApplication.java
if errorlevel 1 exit /b 1
jar cfm JavaTermProject.jar manifest.mf -C out .
if errorlevel 1 exit /b 1
echo 빌드 완료: JavaTermProject.jar
