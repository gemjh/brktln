# 📱 Android 앱에서 서버 연동하기

## 개요

이 문서는 Android 앱에서 Kotlin Spring Boot 서버(FastAPI 연동)와 통신하는 방법을 설명합니다.

## 🏗️ 프로젝트 구조

```
workspace/
├── kotlin-fastapi-demo/              # 이 Spring Boot 서버
│   └── src/main/kotlin/...
│
└── MyAndroidApp/                     # Android 앱 (별도 생성)
    ├── app/
    │   ├── build.gradle               # 앱 레벨 설정
    │   └── src/main/
    │       ├── AndroidManifest.xml
    │       └── java/com/example/myapp/
    │           ├── MainActivity.kt
    │           ├── data/
    │           │   ├── ApiService.kt
    │           │   └── models/
    │           │       └── Patient.kt
    │           └── ui/
    │               └── PatientListActivity.kt
    └── build.gradle                   # 프로젝트 레벨 설정
```

## 📦 1. Android 앱 Gradle 설정

### app/build.gradle.kts

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.myapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.myapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Android 기본
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Coroutines (비동기 처리)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    
    // Retrofit (네트워크 통신)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // RecyclerView (리스트 표시)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // Test
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
```

## 🌐 2. 네트워크 권한 설정

### AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.myapp">

    <!-- 인터넷 권한 추가 -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApp"
        android:usesCleartextTraffic="true">  <!-- HTTP 허용 (개발용) -->
        
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

## 📊 3. 데이터 모델

### data/models/Patient.kt

```kotlin
package com.example.myapp.data.models

import com.google.gson.annotations.SerializedName

data class Patient(
    @SerializedName("patient_id")
    val patientId: String,
    
    @SerializedName("patient_name")
    val patientName: String?,
    
    @SerializedName("age")
    val age: Int?,
    
    @SerializedName("sex")
    val sex: String?
)

data class Assessment(
    @SerializedName("order_num")
    val orderNum: Int,
    
    @SerializedName("patient_id")
    val patientId: String,
    
    @SerializedName("assess_type")
    val assessType: String,
    
    @SerializedName("assess_date")
    val assessDate: String?,
    
    @SerializedName("request_org")
    val requestOrg: String?
)

data class Score(
    @SerializedName("patient_id")
    val patientId: String,
    
    @SerializedName("order_num")
    val orderNum: Int,
    
    @SerializedName("assess_type")
    val assessType: String,
    
    @SerializedName("question_cd")
    val questionCd: String,
    
    @SerializedName("score")
    val score: Double
)
```

## 🔌 4. API Service

### data/ApiService.kt

```kotlin
package com.example.myapp.data

import com.example.myapp.data.models.Patient
import com.example.myapp.data.models.Assessment
import com.example.myapp.data.models.Score
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface ApiService {
    
    /**
     * 환자 목록 조회
     */
    @GET("api/patients")
    suspend fun getPatients(): List<Patient>
    
    /**
     * 특정 환자 조회
     */
    @GET("api/patients/{patientId}")
    suspend fun getPatient(@Path("patientId") patientId: String): Patient
    
    /**
     * 환자의 검사 목록 조회
     */
    @GET("api/assessments/{patientId}")
    suspend fun getAssessments(
        @Path("patientId") patientId: String,
        @Query("assess_type") assessType: String? = null
    ): List<Assessment>
    
    /**
     * 검사 점수 조회
     */
    @GET("api/scores/{patientId}/{orderNum}")
    suspend fun getScores(
        @Path("patientId") patientId: String,
        @Path("orderNum") orderNum: Int
    ): List<Score>
    
    companion object {
        // ⚠️ 주의: IP 주소 설정
        // 에뮬레이터: 10.0.2.2
        // 실기기: PC의 실제 IP (예: 192.168.0.100)
        private const val BASE_URL = "http://10.0.2.2:8080/"
        
        fun create(): ApiService {
            // 로깅 인터셉터 (디버깅용)
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            // OkHttp 클라이언트
            val client = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            // Retrofit 빌드
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            return retrofit.create(ApiService::class.java)
        }
    }
}
```

## 📱 5. MainActivity 예제

### MainActivity.kt

```kotlin
package com.example.myapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.data.ApiService
import com.example.myapp.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val apiService = ApiService.create()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        loadPatients()
    }
    
    private fun setupUI() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        
        // 새로고침 버튼
        binding.btnRefresh.setOnClickListener {
            loadPatients()
        }
    }
    
    private fun loadPatients() {
        lifecycleScope.launch {
            try {
                // 로딩 표시
                binding.progressBar.visibility = android.view.View.VISIBLE
                
                // API 호출
                val patients = apiService.getPatients()
                
                // 성공
                Log.d("API", "환자 ${patients.size}명 조회 성공")
                
                // RecyclerView 업데이트
                val adapter = PatientAdapter(patients) { patient ->
                    // 환자 클릭 시
                    loadPatientDetail(patient.patientId)
                }
                binding.recyclerView.adapter = adapter
                
                // 로딩 숨김
                binding.progressBar.visibility = android.view.View.GONE
                
            } catch (e: Exception) {
                // 에러 처리
                Log.e("API", "Error: ${e.message}", e)
                Toast.makeText(
                    this@MainActivity,
                    "데이터 로딩 실패: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun loadPatientDetail(patientId: String) {
        lifecycleScope.launch {
            try {
                // 환자 정보 + 검사 목록 동시 조회
                val patient = apiService.getPatient(patientId)
                val assessments = apiService.getAssessments(patientId)
                
                // 상세 화면으로 이동 (예시)
                Log.d("API", "환자: ${patient.patientName}, 검사: ${assessments.size}건")
                
            } catch (e: Exception) {
                Log.e("API", "Error: ${e.message}", e)
                Toast.makeText(this@MainActivity, "상세 정보 로딩 실패", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
```

## 🎨 6. RecyclerView Adapter

### PatientAdapter.kt

```kotlin
package com.example.myapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.data.models.Patient
import com.example.myapp.databinding.ItemPatientBinding

class PatientAdapter(
    private val patients: List<Patient>,
    private val onItemClick: (Patient) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientViewHolder>() {
    
    inner class PatientViewHolder(
        private val binding: ItemPatientBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(patient: Patient) {
            binding.tvPatientId.text = patient.patientId
            binding.tvPatientName.text = patient.patientName ?: "이름 없음"
            binding.tvAge.text = "${patient.age ?: 0}세"
            binding.tvSex.text = if (patient.sex == "0") "남성" else "여성"
            
            binding.root.setOnClickListener {
                onItemClick(patient)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val binding = ItemPatientBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PatientViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        holder.bind(patients[position])
    }
    
    override fun getItemCount() = patients.size
}
```

## 📐 7. Layout XML

### res/layout/activity_main.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <TextView
        android:id="@+id/tvTitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="환자 목록"
        android:textSize="24sp"
        android:textStyle="bold"
        android:layout_margin="16dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

    <Button
        android:id="@+id/btnRefresh"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="새로고침"
        android:layout_margin="16dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_margin="16dp"
        app:layout_constraintTop_toBottomOf="@id/tvTitle"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

    <ProgressBar
        android:id="@+id/progressBar"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:visibility="gone"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### res/layout/item_patient.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView 
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardCornerRadius="8dp"
    app:cardElevation="4dp">

    <androidx.constraintlayout.widget.ConstraintLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp">

        <TextView
            android:id="@+id/tvPatientId"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="P001"
            android:textStyle="bold"
            android:textSize="16sp"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintStart_toStartOf="parent" />

        <TextView
            android:id="@+id/tvPatientName"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="홍길동"
            android:textSize="18sp"
            android:textStyle="bold"
            android:layout_marginTop="8dp"
            app:layout_constraintTop_toBottomOf="@id/tvPatientId"
            app:layout_constraintStart_toStartOf="parent" />

        <TextView
            android:id="@+id/tvAge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="65세"
            android:layout_marginTop="4dp"
            app:layout_constraintTop_toBottomOf="@id/tvPatientName"
            app:layout_constraintStart_toStartOf="parent" />

        <TextView
            android:id="@+id/tvSex"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="남성"
            android:layout_marginStart="16dp"
            app:layout_constraintTop_toTopOf="@id/tvAge"
            app:layout_constraintStart_toEndOf="@id/tvAge" />

    </androidx.constraintlayout.widget.ConstraintLayout>

</androidx.cardview.widget.CardView>
```

## 🔧 8. IP 주소 설정

### 에뮬레이터 사용 시
```kotlin
private const val BASE_URL = "http://10.0.2.2:8080/"
```

### 실제 기기 사용 시
```kotlin
// PC의 IP 주소 확인
// Windows: ipconfig
// Mac/Linux: ifconfig 또는 ip addr

private const val BASE_URL = "http://192.168.0.100:8080/"  // 실제 IP로 변경
```

### 같은 네트워크에 있는지 확인
- PC와 Android 기기가 같은 Wi-Fi에 연결되어야 함
- 방화벽에서 8080 포트 허용 필요

## 🧪 9. 테스트

### 1. 서버 실행 확인
```
http://localhost:8080
```

### 2. Android 앱 실행
1. Android Studio에서 앱 실행
2. 환자 목록이 표시되는지 확인

### 3. Logcat 확인
```
D/API: 환자 10명 조회 성공
```

## 🐛 문제 해결

### "java.net.ConnectException"
- 서버가 실행 중인지 확인
- IP 주소가 올바른지 확인
- 방화벽 설정 확인

### "Cleartext HTTP traffic not permitted"
- `AndroidManifest.xml`에 `android:usesCleartextTraffic="true"` 추가

### 데이터가 안 보임
- Logcat에서 에러 메시지 확인
- Retrofit 로깅으로 API 호출 확인

---

**이제 Android 앱에서 서버와 통신할 준비가 완료되었습니다! 📱✨**
