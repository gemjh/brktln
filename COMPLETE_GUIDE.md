# 🎉 Kotlin + FastAPI 연동 데모 완성!

## 📦 프로젝트 개요

이 프로젝트는 **Kotlin Spring Boot**에서 버튼을 클릭하면 **Python FastAPI**와 연동하는 실전 예제입니다.

### 아키텍처

```
┌──────────────────────────────────────┐
│         사용자 (웹 브라우저)          │
└──────────────┬───────────────────────┘
               │ HTTP
               ↓
┌──────────────────────────────────────┐
│    Kotlin Spring Boot (Port 8080)   │
│  ┌────────────────────────────────┐  │
│  │  WebController                 │  │
│  │  - 환자 목록                   │  │
│  │  - 환자 상세                   │  │
│  │  - 검사 점수                   │  │
│  └────────────┬───────────────────┘  │
│               ↓                       │
│  ┌────────────────────────────────┐  │
│  │  FastApiService                │  │
│  │  - RestTemplate로 HTTP 요청    │  │
│  └────────────┬───────────────────┘  │
└───────────────┼───────────────────────┘
                │ HTTP API
                ↓
┌──────────────────────────────────────┐
│     Python FastAPI (Port 8000)      │
│  - 환자 관리 API                     │
│  - 검사 점수 API                     │
│  - AI 모델 서빙                      │
└───────────────┬──────────────────────┘
                ↓
         ┌──────────────┐
         │    MySQL     │
         └──────────────┘
```

## 🚀 실행 방법

### 1️⃣ FastAPI 서버 실행 (필수!)

```bash
# 업로드하신 프로젝트의 api 디렉토리에서
cd api
uvicorn main:app --reload --port 8000

# 확인: http://localhost:8000/docs
```

### 2️⃣ Kotlin 서버 실행

#### 방법 A: IntelliJ IDEA 사용 (권장)

1. IntelliJ IDEA 실행
2. `File` → `Open` → `kotlin-fastapi-demo` 폴더 선택
3. Gradle 빌드가 자동으로 시작됨 (첫 실행 시 시간 소요)
4. `src/main/kotlin/.../KotlinFastApiDemoApplication.kt` 열기
5. `main()` 함수 옆 ▶️ 버튼 클릭
6. 또는 `Shift + F10`

#### 방법 B: 터미널 사용

```bash
cd kotlin-fastapi-demo

# Gradle Wrapper 실행 권한 부여
chmod +x gradlew

# 서버 실행
./gradlew bootRun

# 또는 빌드 후 실행
./gradlew build
java -jar build/libs/kotlin-fastapi-demo-0.0.1-SNAPSHOT.jar
```

### 3️⃣ 웹 브라우저 접속

```
http://localhost:8080
```

## 🎯 주요 기능

### 📋 환자 목록 페이지 (/)

```
┌─────────────────────────────────────────┐
│  🏥 CLAP                               │
│  전산화 언어 기능 선별 검사 시스템       │
│  Kotlin Spring Boot ↔️ Python FastAPI  │
├─────────────────────────────────────────┤
│  환자 목록                              │
│  ┌──────────┐  ┌──────────┐           │
│  │  P001    │  │  P002    │           │
│  │  홍길동  │  │  김철수  │           │
│  │  65세    │  │  58세    │           │
│  │  남성    │  │  남성    │           │
│  │ [상세보기] │  │ [상세보기] │          │
│  └──────────┘  └──────────┘           │
└─────────────────────────────────────────┘
```

**동작 흐름:**
1. 페이지 로드 시 FastAPI `/patients` 호출
2. 환자 데이터를 카드 형태로 표시
3. "상세보기" 버튼 클릭 → 환자 상세 페이지로 이동

### 👤 환자 상세 페이지 (/patient/{patientId})

```
┌─────────────────────────────────────────┐
│  홍길동 님의 검사 기록        [← 목록으로] │
│  환자 ID: P001                          │
├─────────────────────────────────────────┤
│  환자 정보                              │
│  환자 ID: P001  이름: 홍길동           │
│  나이: 65세     성별: 남성             │
├─────────────────────────────────────────┤
│  검사 기록 목록                         │
│  ┌───────────────────────────────────┐ │
│  │ CLAP-A          회차: 1          │ │
│  │ 📅 2024-01-15   🏥 충북대병원   │ │
│  │ 👨‍⚕️ 김검사                       │ │
│  │        [점수 확인하기 →]         │ │
│  └───────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

**동작 흐름:**
1. FastAPI `/assessments/{patientId}` 호출
2. 검사 기록 목록 표시
3. "점수 확인하기" 버튼 클릭 → 점수 페이지로 이동

### 📊 검사 점수 페이지 (/patient/{patientId}/assessment/{orderNum})

```
┌─────────────────────────────────────────┐
│  검사 점수 상세            [← 뒤로가기]  │
│  환자: 홍길동 | 회차: 1회               │
├─────────────────────────────────────────┤
│  총 10개 항목                           │
│  FastAPI에서 실시간으로 가져온 검사 점수 │
├─────────────────────────────────────────┤
│  검사유형 | 문항코드  | 점수           │
│  CLAP_A  | LTN_RPT  | 🟢 10점        │
│  CLAP_A  | GUESS_END| 🟡 7점         │
│  CLAP_A  | SAY_OBJ  | 🔴 3점         │
└─────────────────────────────────────────┘
```

**동작 흐름:**
1. FastAPI `/assessments/{patientId}/{orderNum}/scores` 호출
2. 점수 데이터를 테이블로 표시
3. 점수에 따라 색상 자동 변경

## 🔧 코드 구조

```
kotlin-fastapi-demo/
├── build.gradle.kts                   # Gradle 설정
├── settings.gradle.kts
├── README.md                          # 상세 문서
├── QUICK_START.md                     # 빠른 시작 가이드
└── src/main/
    ├── kotlin/com/example/demo/
    │   ├── KotlinFastApiDemoApplication.kt    # 메인 앱
    │   ├── controller/
    │   │   └── WebController.kt               # 컨트롤러
    │   └── service/
    │       └── FastApiService.kt              # FastAPI 클라이언트
    └── resources/
        ├── application.yml                    # 설정
        └── templates/                         # HTML 템플릿
            ├── index.html
            ├── patient-detail.html
            └── assessment-scores.html
```

## 💻 핵심 코드

### FastApiService.kt - FastAPI 연동 핵심

```kotlin
@Service
class FastApiService(private val restTemplate: RestTemplate) {
    
    private val fastApiBaseUrl = "http://localhost:8000/api/v1"
    
    /**
     * 환자 목록 조회 - GET 요청
     */
    fun getPatients(): List<Patient> {
        return try {
            restTemplate.getForObject<List<Patient>>(
                "$fastApiBaseUrl/patients"
            ) ?: emptyList()
        } catch (e: Exception) {
            println("Error: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 점수 저장 - POST 요청
     */
    fun saveScores(scores: List<ScoreData>): Boolean {
        return try {
            val response = restTemplate.postForObject<Map<String, Any>>(
                "$fastApiBaseUrl/scores/bulk",
                mapOf("scores" to scores)
            )
            response?.get("success") as? Boolean ?: false
        } catch (e: Exception) {
            println("Error: ${e.message}")
            false
        }
    }
}
```

### WebController.kt - 웹 컨트롤러

```kotlin
@Controller
class WebController(private val fastApiService: FastApiService) {
    
    /**
     * 메인 페이지 - 환자 목록
     * 👉 버튼 클릭하면 이 메서드 호출
     */
    @GetMapping("/")
    fun index(model: Model): String {
        // FastAPI에서 데이터 가져오기
        val patients = fastApiService.getPatients()
        
        // 템플릿에 데이터 전달
        model.addAttribute("patients", patients)
        
        return "index"  // templates/index.html 렌더링
    }
    
    /**
     * 환자 상세 페이지
     */
    @GetMapping("/patient/{patientId}")
    fun patientDetail(
        @PathVariable patientId: String,
        model: Model
    ): String {
        val patient = fastApiService.getPatient(patientId)
        val assessments = fastApiService.getAssessments(patientId)
        
        model.addAttribute("patient", patient)
        model.addAttribute("assessments", assessments)
        
        return "patient-detail"
    }
}
```

## 🎨 웹 페이지 디자인

- **모던한 그라디언트**: 보라색 계열
- **카드 UI**: 호버 효과
- **반응형**: 모바일/태블릿/데스크톱 지원
- **색상 코딩**: 점수에 따라 자동 변경
  - 🟢 높음 (8점 이상)
  - 🟡 중간 (5-7점)
  - 🔴 낮음 (5점 미만)

## 🔄 데이터 흐름 상세

### 환자 목록 조회 예시

```
1. 사용자: http://localhost:8080 접속
   ↓
2. Kotlin WebController.index() 호출
   ↓
3. FastApiService.getPatients() 호출
   ↓
4. RestTemplate.getForObject()
   → HTTP GET http://localhost:8000/api/v1/patients
   ↓
5. FastAPI 서버
   → DB 쿼리: SELECT * FROM patient_info
   ↓
6. JSON 응답:
   [
     {"patient_id":"P001", "patient_name":"홍길동", ...},
     {"patient_id":"P002", "patient_name":"김철수", ...}
   ]
   ↓
7. Kotlin: JSON → List<Patient> 객체 변환
   ↓
8. Model에 데이터 추가
   ↓
9. Thymeleaf: index.html 렌더링
   ↓
10. 사용자 화면에 환자 카드 표시
```

## 🧪 테스트 방법

### 1. API 직접 호출 테스트

```bash
# Kotlin API 테스트
curl http://localhost:8080/api/patients

# FastAPI 테스트
curl http://localhost:8000/api/v1/patients
```

### 2. 브라우저 개발자 도구

1. F12 키 누르기
2. `Network` 탭 선택
3. 페이지 새로고침
4. API 호출 확인

## 🔍 트러블슈팅

### ❌ "Connection refused" 에러
**원인:** FastAPI 서버가 실행되지 않음  
**해결:** FastAPI 서버 먼저 실행

### ❌ "Whitelabel Error Page"
**원인:** 템플릿 파일을 찾을 수 없음  
**해결:** 
```bash
# 파일 위치 확인
ls src/main/resources/templates/
```

### ❌ 데이터가 표시되지 않음
**원인:** API 호출 실패 또는 데이터 없음  
**해결:**
1. FastAPI 로그 확인
2. 브라우저 콘솔(F12) 확인
3. DB에 데이터가 있는지 확인

### ❌ Gradle 빌드 실패
**원인:** JDK 버전 불일치  
**해결:**
```bash
# JDK 버전 확인 (17 이상 필요)
java -version

# IntelliJ에서 JDK 설정
File → Project Structure → Project SDK
```

## 📚 추가 학습 자료

### Kotlin 관련
- [Kotlin 공식 문서](https://kotlinlang.org/docs/home.html)
- [Spring Boot with Kotlin](https://spring.io/guides/tutorials/spring-boot-kotlin/)

### FastAPI 관련
- [FastAPI 공식 문서](https://fastapi.tiangolo.com/)
- [RestTemplate 가이드](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html)

## 🚀 실전 확장 아이디어

### 1. 파일 업로드 추가

```kotlin
// FastApiService.kt에 추가
fun uploadAudioFile(patientId: String, file: MultipartFile): Boolean {
    val formData = LinkedMultiValueMap<String, Any>()
    formData.add("file", file.resource)
    
    val headers = HttpHeaders()
    headers.contentType = MediaType.MULTIPART_FORM_DATA
    
    val requestEntity = HttpEntity(formData, headers)
    
    val response = restTemplate.postForEntity(
        "$fastApiBaseUrl/assessments/$patientId/upload",
        requestEntity,
        Map::class.java
    )
    
    return response.statusCode.is2xxSuccessful
}
```

### 2. 인증 추가

```kotlin
// Security 설정
@Configuration
@EnableWebSecurity
class SecurityConfig {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth.anyRequest().authenticated()
            }
            .formLogin()
        return http.build()
    }
}
```

### 3. 비동기 처리

```kotlin
// 비동기로 여러 API 동시 호출
@Async
fun getPatientDataAsync(patientId: String): CompletableFuture<Patient> {
    return CompletableFuture.completedFuture(
        getPatient(patientId)
    )
}
```

## 🎯 체크리스트

- [ ] JDK 17 이상 설치
- [ ] IntelliJ IDEA 설치
- [ ] FastAPI 서버 실행 중
- [ ] MySQL 데이터베이스 준비
- [ ] Kotlin 서버 실행
- [ ] 브라우저에서 접속 확인
- [ ] 환자 목록 표시 확인
- [ ] 상세 페이지 이동 확인
- [ ] 점수 페이지 표시 확인

## 📞 문의 및 지원

- GitHub Issues: [프로젝트 링크]
- 이메일: [your-email]

---

**축하합니다! 🎉**  
Kotlin과 FastAPI가 성공적으로 연동되었습니다!

이제 이 구조를 기반으로 실제 서비스를 만들어보세요! 💪
