# Kotlin Spring Boot + FastAPI 연동 데모 🚀

이 프로젝트는 **Kotlin Spring Boot** 서버에서 **Python FastAPI** 서버와 연동하는 방법을 보여주는 데모입니다.

> **🤖 Android Studio 사용자를 위한 프로젝트입니다!**

## 📋 프로젝트 구조

```
kotlin-fastapi-demo/
├── ANDROID_STUDIO_GUIDE.md           ⭐ Android Studio 실행 가이드
├── ANDROID_APP_INTEGRATION.md        📱 Android 앱 연동 예제
├── COMPLETE_GUIDE.md                 📚 완벽한 가이드
├── ERROR_FIX_GUIDE.md                🔧 에러 해결
├── build.gradle.kts                  🔧 Gradle 설정
└── src/main/
    ├── kotlin/
    │   ├── KotlinFastApiDemoApplication.kt
    │   ├── controller/WebController.kt
    │   └── service/FastApiService.kt  ⭐ FastAPI 연동 핵심
    └── resources/
        ├── application.yml
        └── templates/              🎨 HTML 페이지
```

## 🔧 기술 스택

### Kotlin 서버 (포트 8080)
- **Spring Boot 3.3.5**
- **Kotlin 1.9.25** (Android Studio 호환)
- **Gradle 8.2**
- **Thymeleaf** (템플릿 엔진)
- **RestTemplate** (HTTP 클라이언트)

### Python 서버 (포트 8000)
- **FastAPI**
- **SQLAlchemy**
- **MySQL**

## 🚀 빠른 시작

### 1. FastAPI 서버 실행 (먼저!)

```bash
cd api
uvicorn main:app --reload --port 8000
```

### 2. Android Studio에서 Kotlin 서버 실행

1. **Android Studio** 열기
2. `File` → `Open` → `kotlin-fastapi-demo` 폴더 선택
3. Gradle Sync 자동 시작 (시간 소요)
4. `src/main/kotlin/.../KotlinFastApiDemoApplication.kt` 열기
5. ▶️ Run 버튼 클릭 (Shift+F10)

### 3. 브라우저 접속

```
http://localhost:8080
```

## 📖 상세 가이드

### 🤖 Android Studio 사용자
→ **`ANDROID_STUDIO_GUIDE.md`** 읽기
- Android Studio 설정
- Run Configuration
- 디버깅 방법
- Gradle 태스크 실행

### 📱 Android 앱과 연동
→ **`ANDROID_APP_INTEGRATION.md`** 읽기
- Retrofit 설정
- API 호출 예제
- RecyclerView 구현
- 전체 소스 코드

### 🔧 에러 발생 시
→ **`ERROR_FIX_GUIDE.md`** 읽기
- Gradle 에러 해결
- JDK 설정
- 포트 충돌 해결

## 🔗 API 엔드포인트

### Kotlin 서버 (웹 페이지)
- `GET /` - 환자 목록 페이지
- `GET /patient/{patientId}` - 환자 상세 페이지
- `GET /patient/{patientId}/assessment/{orderNum}` - 검사 점수 페이지

### Kotlin 서버 (REST API) - Android 앱용
- `GET /api/patients` - 환자 목록 조회
- `GET /api/patients/{patientId}` - 특정 환자 조회
- `GET /api/assessments/{patientId}` - 검사 목록 조회
- `GET /api/scores/{patientId}/{orderNum}` - 점수 조회
- `POST /api/scores` - 점수 저장

## 💡 주요 기능

### 1. 웹 UI (Thymeleaf)
- 환자 목록 카드 표시
- 환자 상세 정보
- 검사 점수 테이블
- FastAPI 실시간 연동

### 2. REST API (Android 앱용)
- JSON 응답
- Retrofit 호환
- CORS 허용

## 🔄 연동 흐름

```
[Android 앱 / 웹 브라우저]
        ↓ HTTP 요청
[Kotlin Spring Boot - 8080]
        ↓ RestTemplate
[Python FastAPI - 8000]
        ↓ SQLAlchemy
[MySQL Database]
```

## 💻 핵심 코드

### FastApiService.kt - FastAPI 연동

```kotlin
@Service
class FastApiService(private val restTemplate: RestTemplate) {
    
    private val fastApiBaseUrl = "http://localhost:8000/api/v1"
    
    fun getPatients(): List<Patient> {
        return restTemplate.getForObject<List<Patient>>(
            "$fastApiBaseUrl/patients"
        ) ?: emptyList()
    }
}
```

### Android 앱에서 호출

```kotlin
// ApiService.kt
interface ApiService {
    @GET("api/patients")
    suspend fun getPatients(): List<Patient>
    
    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080/"  // 에뮬레이터
        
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
lifecycleScope.launch {
    val patients = apiService.getPatients()
    // UI 업데이트
}
```

## 🎨 디자인 특징

- **모던한 그라디언트**: 보라색 계열
- **카드 UI**: 호버 효과
- **반응형 디자인**: 모바일/데스크톱 대응
- **색상 코딩**: 점수별 자동 색상 변경

## 📦 버전 정보

| 항목 | 버전 | 설명 |
|------|------|------|
| JDK | 17 | 필수 |
| Gradle | 8.2 | Android Studio 호환 |
| Kotlin | 1.9.25 | Android Studio 최적화 |
| Spring Boot | 3.3.5 | 최신 안정 버전 |

## 🔍 트러블슈팅

### "Connection refused"
→ FastAPI 서버가 실행 중인지 확인

### "Port 8080 already in use"
→ 이미 실행 중인 프로세스 종료
```bash
lsof -ti:8080 | xargs kill -9
```

### Gradle 에러
→ `ERROR_FIX_GUIDE.md` 참조

## 🎯 확장 가능 영역

1. **Android 앱 개발**: 
   - `ANDROID_APP_INTEGRATION.md` 참조
   - Retrofit으로 API 호출
   - RecyclerView로 리스트 표시

2. **인증/인가**: 
   - Spring Security + JWT
   - Android에서 토큰 관리

3. **파일 업로드**: 
   - Multipart 요청
   - 음성 파일 전송

4. **실시간 통신**: 
   - WebSocket 연동
   - 알림 기능

## 📚 문서 목록

| 문서 | 설명 |
|------|------|
| `ANDROID_STUDIO_GUIDE.md` | Android Studio 실행 방법 |
| `ANDROID_APP_INTEGRATION.md` | Android 앱 연동 전체 예제 |
| `COMPLETE_GUIDE.md` | 완벽한 가이드 (상세) |
| `ERROR_FIX_GUIDE.md` | 에러 해결 방법 |
| `QUICK_START.md` | 빠른 시작 |

## 📞 문의

- GitHub Issues: [프로젝트 링크]
- 이메일: [your-email]

## 📄 라이선스

MIT License

---

**Happy Coding with Android Studio! 🤖🚀**
