#!/bin/bash

# Kotlin Spring Boot 프로젝트 구조 생성 스크립트

echo "🚀 Kotlin-FastAPI 연동 프로젝트 구조 생성 중..."

# 기본 디렉토리 생성
mkdir -p src/main/kotlin/com/example/demo
mkdir -p src/main/kotlin/com/example/demo/controller
mkdir -p src/main/kotlin/com/example/demo/service
mkdir -p src/main/resources/templates
mkdir -p src/main/resources/static

# Kotlin 파일 이동
echo "📦 Kotlin 파일 이동 중..."
mv KotlinFastApiDemoApplication.kt src/main/kotlin/com/example/demo/
mv WebController.kt src/main/kotlin/com/example/demo/controller/
mv FastApiService.kt src/main/kotlin/com/example/demo/service/

# HTML 템플릿 이동
echo "🎨 템플릿 파일 이동 중..."
mv index.html src/main/resources/templates/
mv patient-detail.html src/main/resources/templates/
mv assessment-scores.html src/main/resources/templates/

# 설정 파일 이동
echo "⚙️ 설정 파일 이동 중..."
mv application.yml src/main/resources/

# Gradle Wrapper 생성
echo "🔧 Gradle Wrapper 생성 중..."
cat > settings.gradle.kts << 'EOF'
rootProject.name = "kotlin-fastapi-demo"
EOF

cat > gradlew << 'EOF'
#!/bin/sh
# Gradle wrapper script placeholder
echo "Please use './gradlew bootRun' to run the application"
EOF

chmod +x gradlew

echo "✅ 프로젝트 구조 생성 완료!"
echo ""
echo "📂 프로젝트 구조:"
echo "kotlin-fastapi-demo/"
echo "├── build.gradle.kts"
echo "├── settings.gradle.kts"
echo "├── README.md"
echo "└── src/"
echo "    └── main/"
echo "        ├── kotlin/"
echo "        │   └── com/example/demo/"
echo "        │       ├── KotlinFastApiDemoApplication.kt"
echo "        │       ├── controller/"
echo "        │       │   └── WebController.kt"
echo "        │       └── service/"
echo "        │           └── FastApiService.kt"
echo "        └── resources/"
echo "            ├── application.yml"
echo "            └── templates/"
echo "                ├── index.html"
echo "                ├── patient-detail.html"
echo "                └── assessment-scores.html"
echo ""
echo "🚀 실행 방법:"
echo "1. FastAPI 서버 실행: cd ../api && uvicorn main:app --reload"
echo "2. Kotlin 서버 실행: ./gradlew bootRun"
echo "3. 브라우저 접속: http://localhost:8080"
