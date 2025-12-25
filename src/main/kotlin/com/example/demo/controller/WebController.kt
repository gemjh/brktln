package com.example.demo.controller

import com.example.demo.service.*
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class WebController(private val fastApiService: FastApiService) {
    
    /**
     * 메인 페이지 - 환자 목록
     */
    @GetMapping("/")
    fun index(model: Model): String {
        val patients = fastApiService.getPatients()
        model.addAttribute("patients", patients)
        return "index"
    }
    
    /**
     * 환자 상세 페이지
     */
    @GetMapping("/patient/{patientId}")
    fun patientDetail(@PathVariable patientId: String, model: Model): String {
        val patient = fastApiService.getPatient(patientId)
        val assessments = fastApiService.getAssessments(patientId)
        
        model.addAttribute("patient", patient)
        model.addAttribute("assessments", assessments)
        return "patient-detail"
    }
    
    /**
     * 검사 점수 페이지
     */
    @GetMapping("/patient/{patientId}/assessment/{orderNum}")
    fun assessmentScores(
        @PathVariable patientId: String,
        @PathVariable orderNum: Int,
        model: Model
    ): String {
        val patient = fastApiService.getPatient(patientId)
        val scores = fastApiService.getAssessmentScores(patientId, orderNum)
        
        model.addAttribute("patient", patient)
        model.addAttribute("orderNum", orderNum)
        model.addAttribute("scores", scores)
        return "assessment-scores"
    }
}

/**
 * REST API 컨트롤러 (JSON 응답)
 */
@RestController
@RequestMapping("/api")
class ApiController(private val fastApiService: FastApiService) {
    
    @GetMapping("/patients")
    fun getPatients() = fastApiService.getPatients()
    
    @GetMapping("/patients/{patientId}")
    fun getPatient(@PathVariable patientId: String) = fastApiService.getPatient(patientId)
    
    @GetMapping("/assessments/{patientId}")
    fun getAssessments(
        @PathVariable patientId: String,
        @RequestParam(required = false) assessType: String?
    ) = fastApiService.getAssessments(patientId, assessType)
    
    @GetMapping("/scores/{patientId}/{orderNum}")
    fun getScores(
        @PathVariable patientId: String,
        @PathVariable orderNum: Int
    ) = fastApiService.getAssessmentScores(patientId, orderNum)
    
    @PostMapping("/scores")
    fun saveScores(@RequestBody scores: List<ScoreData>): Map<String, Any> {
        val success = fastApiService.saveScores(scores)
        return mapOf(
            "success" to success,
            "message" to if (success) "점수 저장 성공" else "점수 저장 실패"
        )
    }
}
