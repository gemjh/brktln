package com.example.demo.service

import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.getForObject
import org.springframework.web.client.postForObject

@Service
class FastApiService(private val restTemplate: RestTemplate) {
    
    // FastAPI 서버 URL (환경에 맞게 수정하세요)
    private val fastApiBaseUrl = "http://localhost:8000/api/v1"
    
    /**
     * 환자 목록 조회
     */
    fun getPatients(): List<Patient> {
        return try {
            restTemplate.getForObject<List<Patient>>("$fastApiBaseUrl/patients") 
                ?: emptyList()
        } catch (e: Exception) {
            println("Error fetching patients: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 특정 환자 정보 조회
     */
    fun getPatient(patientId: String): Patient? {
        return try {
            restTemplate.getForObject<Patient>("$fastApiBaseUrl/patients/$patientId")
        } catch (e: Exception) {
            println("Error fetching patient $patientId: ${e.message}")
            null
        }
    }
    
    /**
     * 환자의 검사 목록 조회
     */
    fun getAssessments(patientId: String, assessType: String? = null): List<Assessment> {
        return try {
            val url = if (assessType != null) {
                "$fastApiBaseUrl/assessments/$patientId?assess_type=$assessType"
            } else {
                "$fastApiBaseUrl/assessments/$patientId"
            }
            restTemplate.getForObject<List<Assessment>>(url) ?: emptyList()
        } catch (e: Exception) {
            println("Error fetching assessments: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 검사 점수 조회
     */
    fun getAssessmentScores(patientId: String, orderNum: Int): List<Score> {
        return try {
            restTemplate.getForObject<List<Score>>(
                "$fastApiBaseUrl/assessments/$patientId/$orderNum/scores"
            ) ?: emptyList()
        } catch (e: Exception) {
            println("Error fetching scores: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 점수 일괄 저장
     */
    fun saveScores(scores: List<ScoreData>): Boolean {
        return try {
            val response = restTemplate.postForObject<Map<String, Any>>(
                "$fastApiBaseUrl/scores/bulk",
                mapOf("scores" to scores)
            )
            response?.get("success") as? Boolean ?: false
        } catch (e: Exception) {
            println("Error saving scores: ${e.message}")
            false
        }
    }
}

// DTO 클래스들
data class Patient(
    val patient_id: String,
    val patient_name: String?,
    val age: Int?,
    val sex: String?
)

data class Assessment(
    val order_num: Int,
    val patient_id: String,
    val patient_name: String?,
    val age: Int?,
    val sex: String?,
    val assess_type: String,
    val main_path: String?,
    val assess_date: String?,
    val request_org: String?,
    val assess_person: String?
)

data class Score(
    val patient_id: String,
    val order_num: Int,
    val assess_type: String,
    val question_cd: String,
    val score: Double
)

data class ScoreData(
    val patient_id: String,
    val order_num: Int,
    val assess_type: String,
    val question_cd: String,
    val question_no: Int,
    val question_minor_no: Int,
    val score: Double
)
