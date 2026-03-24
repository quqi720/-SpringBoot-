@echo off
echo Starting Multi-source Information Aggregation Platform...
echo.

echo 1. Checking environment...
where java >nul 2>nul
if errorlevel 1 (
    echo Error: Java not found, please install JDK 8+
    pause
    exit /b 1
)

where node >nul 2>nul
if errorlevel 1 (
    echo Error: Node.js not found, please install Node.js 16+
    pause
    exit /b 1
)

echo Environment check passed
echo.

echo 2. Cleaning ports...
taskkill /F /IM java.exe 2>nul
taskkill /F /IM node.exe 2>nul
ping -n 3 127.0.0.1 >nul
echo Ports cleaned
echo.

echo 3. Checking MySQL database...
echo Note: Please ensure MySQL service is running on port 3306
echo Database: info_aggregation
echo Username: root
echo Password: 123456
echo.
echo If database doesn't exist, system will create it automatically
echo.

echo 4. Starting backend service...
if exist "backend\target\info-aggregation-platform-1.0.0.jar" (
    echo Found compiled jar, starting directly...
    start "Backend Service" cmd /k "cd /d backend && echo Starting backend... && java -jar target\info-aggregation-platform-1.0.0.jar"
) else (
    echo Compiling and starting backend...
    start "Backend Compile" cmd /k "cd /d backend && echo Compiling... && mvn clean package -DskipTests && echo Compilation done, starting service... && java -jar target\info-aggregation-platform-1.0.0.jar"
)

echo Waiting for backend to start... (30 seconds)
ping -n 31 127.0.0.1 >nul
echo Backend service started
echo.

echo 5. Starting frontend service...
echo Starting Vue development server...
start "Frontend Service" cmd /k "cd /d frontend && echo Starting dev server... && npm run dev"

echo Waiting for frontend to start... (20 seconds)
ping -n 21 127.0.0.1 >nul
echo Frontend service started
echo.

echo 6. Opening browser...
start http://localhost:3000

echo ========================================
echo Startup Complete!
echo ========================================
echo.
echo Access URL: http://localhost:3000
echo.
echo MySQL Database Configuration:
echo   Port: 3306
echo   Database: info_aggregation
echo   Username: root
echo   Password: 123456
echo.
echo Demo Accounts:
echo   Admin: admin / admin123
echo   Student1: student1 / student123
echo   Student2: student2 / student123
echo.
echo If pages don't load, wait 1-2 minutes and refresh
echo.
echo Press any key to exit...
pause >nul