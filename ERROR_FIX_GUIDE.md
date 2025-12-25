# 🔧 Gradle 에러 해결 가이드

## ❌ 발생한 에러

```
Failed to notify dependency resolution listener.
'java.util.Set org.gradle.api.artifacts.LenientConfiguration.getArtifacts(org.gradle.api.specs.Spec)'
```

## 🎯 원인

이 에러는 **Gradle 버전**과 **Spring Boot 플러그인 버전** 간의 호환성 문제입니다.

- 이전 설정: Gradle 7.x + Spring Boot 3.2.0 + Kotlin 1.9.21
- 호환성 문제 발생!

## ✅ 해결 방법

### 방법 1: 업데이트된 build.gradle.kts 사용 (권장)

프로젝트에 이미 수정된 파일이 포함되어 있습니다!

**변경 사항:**
- Spring Boot: `3.2.0` → `3.3.5`
- Kotlin: `1.9.21` → `2.0.21`
- Gradle: `8.5` 사용
- dependency-management: `1.1.4` → `1.1.6`

### 방법 2: IntelliJ IDEA에서 자동 해결

1. IntelliJ에서 프로젝트 열기
2. 오른쪽 상단의 **"Load Gradle Changes"** 버튼 클릭
3. 또는 `View` → `Tool Windows` → `Gradle` → 🔄 새로고침

### 방법 3: 터미널에서 Gradle 캐시 클리어

```bash
# 프로젝트 디렉토리에서
./gradlew clean
./gradlew build --refresh-dependencies
```

### 방법 4: Gradle Wrapper 재생성

```bash
# Gradle이 시스템에 설치되어 있다면
gradle wrapper --gradle-version 8.5

# 그 다음
./gradlew clean build
```

## 🚀 실행 방법 (에러 해결 후)

### IntelliJ IDEA (권장)

1. `File` → `Open` → `kotlin-fastapi-demo` 폴더 선택
2. Gradle 빌드 자동 시작 (시간 소요 가능)
3. 빌드 완료 후 `KotlinFastApiDemoApplication.kt` 실행
4. ▶️ 버튼 클릭 또는 `Shift + F10`

### 터미널

```bash
# Gradle Wrapper 실행 권한
chmod +x gradlew

# 서버 실행
./gradlew bootRun
```

## 📋 버전 호환성 표

| Gradle | Spring Boot | Kotlin | 호환성 |
|--------|-------------|--------|--------|
| 7.x    | 3.2.0       | 1.9.x  | ❌ 문제 발생 |
| 8.5+   | 3.3.x       | 2.0.x  | ✅ 정상 작동 |
| 8.10+  | 3.4.x       | 2.0.x  | ✅ 최신 |

## 🔍 여전히 에러가 발생한다면?

### 1. JDK 버전 확인

```bash
java -version
# 출력: Java 17 이상이어야 함
```

IntelliJ에서 JDK 설정:
1. `File` → `Project Structure` (Ctrl+Alt+Shift+S)
2. `Project` → `SDK` → JDK 17 이상 선택
3. `Gradle` → `Gradle JVM` → Project SDK 사용

### 2. Gradle 데몬 재시작

```bash
./gradlew --stop
./gradlew clean build
```

### 3. IntelliJ 캐시 클리어

1. `File` → `Invalidate Caches...`
2. `Invalidate and Restart` 클릭

### 4. .gradle 폴더 삭제

```bash
# 프로젝트 디렉토리에서
rm -rf .gradle
rm -rf build
./gradlew clean build
```

## 💡 빠른 해결책 (최종 수단)

만약 계속 에러가 발생한다면, 다음 방법을 시도하세요:

### build.gradle.kts 최소 버전

```kotlin
plugins {
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.spring") version "2.0.21"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
}
```

## ✅ 성공 확인

서버가 정상적으로 시작되면 다음과 같은 로그가 표시됩니다:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.3.5)

2024-12-25 12:00:00.000  INFO 12345 --- [           main] c.e.d.KotlinFastApiDemoApplicationKt     : Starting KotlinFastApiDemoApplication
...
2024-12-25 12:00:05.000  INFO 12345 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080
```

그 다음 브라우저에서 접속:
```
http://localhost:8080
```

## 📞 추가 도움

위의 모든 방법을 시도해도 해결되지 않는다면:

1. **JDK 재설치**: AdoptOpenJDK 17 또는 Oracle JDK 17
2. **IntelliJ 업데이트**: 최신 버전 사용
3. **Gradle 수동 설치**: 
   ```bash
   # macOS
   brew install gradle
   
   # Linux
   sdk install gradle 8.5
   ```

## 🎉 성공!

에러가 해결되고 서버가 정상 작동하면:
1. FastAPI 서버 실행 (Port 8000)
2. Kotlin 서버 실행 (Port 8080)
3. `http://localhost:8080` 접속
4. 환자 목록이 표시되면 성공! 🎊

---

**Happy Coding! 🚀**
