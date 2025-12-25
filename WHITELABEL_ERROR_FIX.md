# 🔧 Whitelabel Error Page 해결 가이드

## ❌ 발생한 에러

```
Whitelabel Error Page
This application has no explicit mapping for /error
There was an unexpected error (type=Internal Server Error, status=500)
```

## 🎯 원인

Spring Boot가 템플릿 파일(HTML)을 찾지 못하고 있습니다. 이는 보통:
1. 빌드가 제대로 안 됨
2. 클래스패스에 리소스가 포함되지 않음
3. Thymeleaf 설정 문제

## ✅ 해결 방법

### 방법 1: Android Studio에서 Rebuild (가장 확실함)

1. **메뉴에서:**
   ```
   Build → Clean Project
   ```
   (빌드 결과물 삭제)

2. **잠시 대기 후:**
   ```
   Build → Rebuild Project
   ```
   (전체 프로젝트 재빌드)

3. **서버 재실행:**
   - 기존 실행 중인 서버 중지 (⏹️ Stop 버튼)
   - ▶️ Run 버튼으로 다시 시작

### 방법 2: Gradle Tool Window 사용

1. **Gradle Tool Window 열기:**
   - 오른쪽 사이드바의 **Gradle** 클릭
   - 또는 `View` → `Tool Windows` → `Gradle`

2. **Clean 실행:**
   ```
   kotlin-fastapi-demo
   └─ Tasks
      └─ build
         └─ clean (더블클릭)
   ```

3. **Build 실행:**
   ```
   kotlin-fastapi-demo
   └─ Tasks
      └─ build
         └─ build (더블클릭)
   ```

4. **BootRun 실행:**
   ```
   kotlin-fastapi-demo
   └─ Tasks
      └─ application
         └─ bootRun (더블클릭)
   ```

### 방법 3: 터미널 사용

Android Studio 하단의 **Terminal** 탭에서:

```bash
# 1. Clean
./gradlew clean

# 2. Build
./gradlew build

# 3. Run
./gradlew bootRun
```

### 방법 4: build 폴더 직접 삭제 (강력한 방법)

```bash
# Terminal에서
rm -rf build .gradle
./gradlew clean build
./gradlew bootRun
```

## 🔍 확인 사항

### 1. 서버 로그 확인

정상적으로 시작되면 다음과 같은 로그가 보여야 합니다:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.3.5)

...
2025-12-25 17:20:00.000  INFO 12345 --- [main] o.s.b.w.e.tomcat.TomcatWebServer  : Tomcat started on port 8080
2025-12-25 17:20:00.000  INFO 12345 --- [main] c.e.d.KotlinFastApiDemoApplicationKt     : Started KotlinFastApiDemoApplicationKt in 2.5 seconds
```

### 2. 빌드 결과 확인

빌드 후 다음 파일이 있어야 합니다:

```
build/
├── classes/
│   └── kotlin/
│       └── main/
│           └── com/example/demo/
└── resources/
    └── main/
        ├── application.yml
        └── templates/
            ├── index.html
            ├── patient-detail.html
            └── assessment-scores.html
```

확인 방법:
```bash
ls -la build/resources/main/templates/
```

### 3. 브라우저 접속 테스트

```
http://localhost:8080
```

정상이면 환자 목록 페이지가 표시됩니다.

## 🐛 여전히 500 에러가 발생한다면?

### 원인 1: FastAPI 서버가 실행되지 않음

**증상:**
```
Internal Server Error (500)
또는
Connection refused
```

**해결:**
```bash
# 별도 터미널에서 FastAPI 실행
cd /path/to/your/api
uvicorn main:app --reload --port 8000
```

**확인:**
```
http://localhost:8000/docs
```

### 원인 2: 포트 충돌

**증상:**
```
Port 8080 already in use
```

**해결:**
```bash
# Mac/Linux
lsof -ti:8080 | xargs kill -9

# 또는 application.yml에서 포트 변경
server:
  port: 8081
```

### 원인 3: JDK 버전 문제

**확인:**
```bash
java -version
# 출력: version "17.x.x" 확인
```

**설정:**
```
Android Studio → Settings → Build Tools → Gradle
→ Gradle JVM → Embedded JDK 선택
```

## 📊 에러 로그 상세 확인

Android Studio의 **Run** 탭에서 전체 에러 로그를 확인하세요:

```
2025-12-25 17:18:50.123 ERROR 12345 --- [nio-8080-exec-1] o.a.c.c.C.[.[.[/].[dispatcherServlet]    : Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception
...
```

**주의 깊게 볼 부분:**
- `Caused by:` 로 시작하는 라인
- `TemplateInputException`
- `FileNotFoundException`

## 🎯 빠른 체크리스트

- [ ] `Build → Rebuild Project` 실행
- [ ] `build/resources/main/templates/` 폴더에 HTML 파일 있는지 확인
- [ ] FastAPI 서버 실행 중인지 확인 (포트 8000)
- [ ] 포트 8080이 사용 가능한지 확인
- [ ] JDK 17 (Embedded JDK) 사용 중인지 확인
- [ ] 서버 재시작

## 💡 최종 해결 방법 (가장 확실함)

```bash
# 1. 모든 서버 중지
# Android Studio에서 ⏹️ Stop 버튼

# 2. Terminal에서
cd /path/to/kotlin-fastapi-demo
rm -rf build .gradle
./gradlew clean
./gradlew build

# 3. Android Studio에서
# Build → Rebuild Project

# 4. ▶️ Run 버튼으로 재시작

# 5. 브라우저에서 확인
# http://localhost:8080
```

## 📞 여전히 안 된다면?

에러 로그의 **전체 스택 트레이스**를 확인해주세요:

```
Run 탭에서 에러 메시지 전체 복사
→ 정확한 원인 파악 가능
```

일반적인 패턴:
- `TemplateInputException` → 템플릿 파일 못 찾음
- `Connection refused` → FastAPI 서버 안 켜짐
- `ClassNotFoundException` → 빌드 문제

---

**대부분의 경우 "Build → Rebuild Project"로 해결됩니다!** 🎉
