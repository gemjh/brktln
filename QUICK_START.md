# 🎯 빠른 시작 가이드

## 📌 개요

이 프로젝트는 **Kotlin Spring Boot**에서 버튼 클릭 시 **Python FastAPI**와 연동하는 데모입니다.

```
┌─────────────────┐         HTTP API          ┌─────────────────┐
│  Kotlin Server  │ ◄──────────────────────► │  FastAPI Server │
│  (Port 8080)    │   RestTemplate 사용        │  (Port 8000)    │
│                 │                           │                 │
│  - 웹 UI        │                           │  - AI 모델      │
│  - 비즈니스로직  │                           │  - 데이터 처리   │
└─────────────────┘                           └─────────────────┘
```

## 🚀 1단계: FastAPI 서버 실행

```bash
# 업로드하신 FastAPI 프로젝트에서
cd api
uvicorn main:app --reload --port 8000
```

**확인:**
- 브라우저에서 `http://localhost:8000/docs` 접속
- Swagger UI에서 API 확인

## 🚀 2단계: Kotlin 서버 실행

### 방법 1: IntelliJ IDEA 사용 (권장)

1. IntelliJ IDEA에서 프로젝트 열기
2. `src/main/kotlin/com/example/demo/KotlinFastApiDemoApplication.kt` 파일 열기
3. `main()` 함수 옆의 ▶️ 버튼 클릭
4. 또는 `Shift + F10` 키 누르기

### 방법 2: 터미널 사용

```bash
# Gradle이 설치되어 있는 경우
./gradlew bootRun

# 또는
gradle bootRun
```

## 🌐 3단계: 웹 브라우저 접속

```
http://localhost:8080
```

## 🎨 화면 설명

### 1. 메인 화면 (환자 목록)
- FastAPI에서 환자 데이터를 실시간으로 가져옴
- 각 환자 카드 클릭 → 상세 페이지 이동

### 2. 환자 상세 화면
- 환자 기본 정보 표시
- 검사 기록 목록 표시
- "점수 확인하기" 버튼 클릭 → 점수 페이지 이동

### 3. 검사 점수 화면
- FastAPI에서 점수 데이터를 가져와 테이블로 표시
- 점수에 따라 색상 자동 변경 (높음/중간/낮음)

## 🔧 주요 코드 살펴보기

### FastApiService.kt (FastAPI 연동 핵심)

```kotlin
@Service
class FastApiService(private val restTemplate: RestTemplate) {
    
    private val fastApiBaseUrl = "http://localhost:8000/api/v1"
    
    // GET 요청 - 환자 목록 조회
    fun getPatients(): List<Patient> {
        return restTemplate.getForObject<List<Patient>>(
            "$fastApiBaseUrl/patients"
        ) ?: emptyList()
    }
    
    // POST 요청 - 점수 저장
    fun saveScores(scores: List<ScoreData>): Boolean {
        val response = restTemplate.postForObject<Map<String, Any>>(
            "$fastApiBaseUrl/scores/bulk",
            mapOf("scores" to scores)
        )
        return response?.get("success") as? Boolean ?: false
    }
}
```

### WebController.kt (웹 컨트롤러)

```kotlin
@Controller
class WebController(private val fastApiService: FastApiService) {
    
    // 환자 목록 페이지
    @GetMapping("/")
    fun index(model: Model): String {
        // 👆 버튼 클릭하면 이 메서드가 호출됨
        
        // FastAPI에서 데이터 가져오기 (여기서 연동 발생!)
        val patients = fastApiService.getPatients()
        
        // HTML 템플릿에 데이터 전달
        model.addAttribute("patients", patients)
        
        return "index"  // templates/index.html 렌더링
    }
}
```

### index.html (버튼 예시)

```html
<!-- 이 버튼을 클릭하면 FastAPI 호출 -->
<button class="view-button" 
        onclick="location.href='/patient/P001'">
    상세보기 →
</button>
```

## 🔍 데이터 흐름

```
1. 사용자가 버튼 클릭
   ↓
2. Kotlin Controller가 요청 받음
   ↓
3. FastApiService.getPatients() 호출
   ↓
4. RestTemplate이 HTTP GET 요청
   ↓
5. FastAPI 서버가 DB 조회
   ↓
6. JSON 데이터 반환
   ↓
7. Kotlin이 데이터를 받아 HTML로 렌더링
   ↓
8. 사용자 화면에 표시
```

## 🎯 핵심 포인트

1. **RestTemplate**: Kotlin에서 HTTP 요청을 보내는 도구
2. **DTO 클래스**: JSON ↔ Kotlin 객체 변환
3. **@Service**: FastAPI 통신 로직을 서비스로 분리
4. **Thymeleaf**: 서버에서 HTML을 동적으로 생성

## 💡 실전 활용 팁

### 다른 API 추가하기

```kotlin
// FastApiService.kt에 추가
fun uploadFile(patientId: String, file: MultipartFile): Boolean {
    val formData = LinkedMultiValueMap<String, Any>()
    formData.add("file", file.resource)
    
    val response = restTemplate.postForEntity(
        "$fastApiBaseUrl/assessments/$patientId/upload",
        HttpEntity(formData),
        Map::class.java
    )
    
    return response.statusCode.is2xxSuccessful
}
```

### 에러 처리 추가

```kotlin
fun getPatients(): List<Patient> {
    return try {
        restTemplate.getForObject<List<Patient>>(
            "$fastApiBaseUrl/patients"
        ) ?: emptyList()
    } catch (e: HttpClientErrorException) {
        println("HTTP 에러: ${e.statusCode}")
        emptyList()
    } catch (e: Exception) {
        println("연결 실패: ${e.message}")
        emptyList()
    }
}
```

## 📦 필요한 환경

- **JDK 17 이상**
- **Gradle 8.0 이상**
- **IntelliJ IDEA** (권장)
- **Python 3.8+ with FastAPI** (이미 실행 중)

## 🔥 트러블슈팅

### "Connection refused" 에러
→ FastAPI 서버가 실행 중인지 확인

### "Whitelabel Error Page"
→ 템플릿 파일이 `src/main/resources/templates/`에 있는지 확인

### 데이터가 안 보임
→ 브라우저 F12 → Network 탭에서 API 호출 확인

## 📞 다음 단계

1. **인증 추가**: Spring Security로 로그인 구현
2. **파일 업로드**: MultipartFile로 음성 파일 전송
3. **WebSocket**: 실시간 채팅/알림 기능
4. **Docker**: 컨테이너로 배포

---

**축하합니다! 🎉 Kotlin-FastAPI 연동이 완료되었습니다!**
