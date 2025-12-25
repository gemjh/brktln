# 🤖 Android Studio에서 실행하기

## 📌 개요

이 프로젝트는 **Android Studio**에서 Kotlin Spring Boot 서버를 실행하는 방법을 안내합니다.

> **참고:** Android Studio는 주로 안드로이드 앱 개발에 사용되지만, Kotlin JVM 프로젝트도 실행 가능합니다!

## 🚀 실행 방법

### 1단계: 프로젝트 열기

1. **Android Studio** 실행
2. `File` → `Open`
3. `kotlin-fastapi-demo` 폴더 선택
4. `OK` 클릭

### 2단계: Gradle Sync

프로젝트를 열면 자동으로 Gradle Sync가 시작됩니다.

```
🔄 Gradle Sync in Progress...
```

**처음 실행 시 시간이 걸릴 수 있습니다 (약 2-5분)**
- Gradle 다운로드
- 의존성 다운로드
- 프로젝트 인덱싱

### 3단계: JDK 설정 확인

1. `File` → `Project Structure` (Ctrl+Alt+Shift+S)
2. `Project` 탭 선택
3. `SDK` → **JDK 17** 선택 (없으면 다운로드)
4. `OK` 클릭

### 4단계: Run Configuration 생성

#### 방법 A: 자동 생성 (권장)

1. `src/main/kotlin/com/example/demo/KotlinFastApiDemoApplication.kt` 파일 열기
2. `main()` 함수 옆의 ▶️ 초록색 버튼 클릭
3. `Run 'KotlinFastApiDemo...'` 선택

#### 방법 B: 수동 생성

1. 상단 툴바에서 `Add Configuration...` 클릭
2. `+` 버튼 → `Application` 선택
3. 설정:
   ```
   Name: KotlinFastApiDemo
   Main class: com.example.demo.KotlinFastApiDemoApplicationKt
   Use classpath of module: kotlin-fastapi-demo.main
   JRE: 17
   ```
4. `OK` 클릭

### 5단계: 서버 실행

1. 상단 툴바에서 Run Configuration 선택
2. ▶️ Run 버튼 클릭 (Shift+F10)
3. 또는 🐛 Debug 버튼 클릭 (Shift+F9)

### 6단계: 확인

**콘솔 로그:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.3.5)

...
Tomcat started on port 8080
Started KotlinFastApiDemoApplicationKt in 2.5 seconds
```

**브라우저에서 확인:**
```
http://localhost:8080
```

## 🛠️ Android Studio에서 Gradle 태스크 실행

### Gradle Tool Window 사용

1. 오른쪽 사이드바에서 **Gradle** 클릭 (또는 `View` → `Tool Windows` → `Gradle`)
2. `kotlin-fastapi-demo` → `Tasks` 펼치기
3. 실행 가능한 태스크:
   - `application` → `bootRun` (더블클릭으로 실행)
   - `build` → `build` (프로젝트 빌드)
   - `build` → `clean` (빌드 결과 삭제)

### 터미널 사용

Android Studio 하단의 `Terminal` 탭에서:

```bash
# 서버 실행
./gradlew bootRun

# 빌드만
./gradlew build

# 클린 빌드
./gradlew clean build
```

## 🔧 Android Studio 설정 최적화

### 1. Kotlin 플러그인 확인

`File` → `Settings` → `Plugins`
- `Kotlin` 플러그인 활성화 확인
- 업데이트가 있다면 업데이트

### 2. Gradle JVM 설정

`File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Gradle`
- `Gradle JVM` → **Project SDK (17)** 선택

### 3. 메모리 설정 (선택사항)

Spring Boot 실행 시 메모리가 부족하다면:

`Help` → `Edit Custom VM Options`
```
-Xmx2048m
-Xms512m
```

## 🎯 Android Studio vs IntelliJ IDEA

| 기능 | Android Studio | IntelliJ IDEA |
|------|----------------|---------------|
| Spring Boot 지원 | ⚠️ 기본 제공 안됨 | ✅ Ultimate 버전 제공 |
| Kotlin 지원 | ✅ 완벽 지원 | ✅ 완벽 지원 |
| Gradle 지원 | ✅ 완벽 지원 | ✅ 완벽 지원 |
| 실행 가능 여부 | ✅ 가능 | ✅ 가능 |
| 추천도 (백엔드) | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |

**결론:** Android Studio에서도 충분히 실행 가능하지만, Spring Boot 전용 기능이 필요하다면 IntelliJ IDEA Ultimate를 권장합니다.

## 📱 Android 앱과 연동하기

Android Studio를 사용하는 이유가 Android 앱 개발이라면:

### 프로젝트 구조 제안

```
workspace/
├── kotlin-fastapi-demo/          # Spring Boot 서버 (이 프로젝트)
└── MyAndroidApp/                 # Android 앱
    └── app/src/main/java/.../
        └── ApiService.kt         # Retrofit으로 서버 호출
```

### Android 앱에서 서버 호출

```kotlin
// build.gradle (app)
dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
}

// ApiService.kt
interface ApiService {
    @GET("api/patients")
    suspend fun getPatients(): List<Patient>
    
    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080/"  // 에뮬레이터용
        // private const val BASE_URL = "http://localhost:8080/"  // 실기기용
        
        fun create(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(ApiService::class.java)
        }
    }
}

// MainActivity.kt
class MainActivity : AppCompatActivity() {
    private val apiService = ApiService.create()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch {
            try {
                val patients = apiService.getPatients()
                // UI 업데이트
            } catch (e: Exception) {
                Log.e("API", "Error: ${e.message}")
            }
        }
    }
}
```

## 🐛 디버깅

### 브레이크포인트 설정

1. 코드 라인 번호 옆 클릭 (빨간 점 생성)
2. 🐛 Debug 버튼으로 실행
3. 요청이 들어오면 해당 라인에서 멈춤
4. Variables 탭에서 변수 값 확인

### 로그 확인

```kotlin
// FastApiService.kt에 로그 추가
fun getPatients(): List<Patient> {
    println("🔍 [DEBUG] Calling FastAPI: $fastApiBaseUrl/patients")
    val result = restTemplate.getForObject<List<Patient>>(
        "$fastApiBaseUrl/patients"
    ) ?: emptyList()
    println("✅ [DEBUG] Received ${result.size} patients")
    return result
}
```

## ⚡ 핫 리로드 (선택사항)

코드 수정 시 자동 재시작:

`build.gradle.kts`에 추가:
```kotlin
dependencies {
    developmentOnly("org.springframework.boot:spring-boot-devtools")
}
```

## 🔍 문제 해결

### 1. "Cannot resolve symbol 'springframework'"

**해결:**
1. `File` → `Invalidate Caches...` → `Invalidate and Restart`
2. 또는 Gradle 새로고침

### 2. "Unresolved reference: main"

**해결:**
- Run Configuration의 Main class를 확인
- 정확한 패키지명 포함: `com.example.demo.KotlinFastApiDemoApplicationKt`

### 3. "Port 8080 already in use"

**해결:**
```bash
# 이미 실행 중인 프로세스 종료
lsof -ti:8080 | xargs kill -9
```

또는 `application.yml`에서 포트 변경:
```yaml
server:
  port: 8081  # 다른 포트 사용
```

## 📦 빌드 및 배포

### JAR 파일 생성

Gradle Tool Window에서:
1. `Tasks` → `build` → `bootJar` 더블클릭
2. 생성 위치: `build/libs/kotlin-fastapi-demo-0.0.1-SNAPSHOT.jar`

### JAR 실행

```bash
java -jar build/libs/kotlin-fastapi-demo-0.0.1-SNAPSHOT.jar
```

## 🎉 성공!

Android Studio에서 Spring Boot 서버가 정상적으로 실행되면:

1. ✅ 콘솔에 "Tomcat started on port 8080" 표시
2. ✅ `http://localhost:8080` 접속 가능
3. ✅ FastAPI 연동 정상 작동

---

**Happy Coding with Android Studio! 🤖🚀**
