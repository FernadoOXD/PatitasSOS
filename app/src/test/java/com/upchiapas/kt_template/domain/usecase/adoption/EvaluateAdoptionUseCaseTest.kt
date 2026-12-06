package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeAdoptionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EvaluateAdoptionUseCaseTest {

    private lateinit var fakeRepository: FakeAdoptionRepository
    private lateinit var useCase: EvaluateAdoptionUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeAdoptionRepository()
        useCase = EvaluateAdoptionUseCase(fakeRepository)
        fakeRepository.adoptions.add(pendingAdoption())
    }

    @Test
    fun `invoke aprobar actualiza estado a APROBADA con observaciones`() = runTest {
        val result = useCase(
            adoptionId = "adoption_1",
            status = AdoptionStatus.APROBADA,
            reviewerNotes = "Hogar adecuado",
        )

        assertTrue(result is Resource.Success)
        val updated = (result as Resource.Success).data
        assertEquals(AdoptionStatus.APROBADA, updated.status)
        assertEquals("Hogar adecuado", updated.reviewerNotes)
        assertEquals(AdoptionStatus.APROBADA, fakeRepository.adoptions[0].status)
        assertEquals("Hogar adecuado", fakeRepository.adoptions[0].reviewerNotes)
        assertEquals(1, fakeRepository.evaluateCalls.size)
        assertEquals(AdoptionStatus.APROBADA, fakeRepository.evaluateCalls[0].status)
    }

    @Test
    fun `invoke rechazar actualiza estado a RECHAZADA con observaciones`() = runTest {
        val result = useCase(
            adoptionId = "adoption_1",
            status = AdoptionStatus.RECHAZADA,
            reviewerNotes = "No cuenta con espacio suficiente",
        )

        assertTrue(result is Resource.Success)
        val updated = (result as Resource.Success).data
        assertEquals(AdoptionStatus.RECHAZADA, updated.status)
        assertEquals("No cuenta con espacio suficiente", updated.reviewerNotes)
        assertEquals(AdoptionStatus.RECHAZADA, fakeRepository.adoptions[0].status)
        assertEquals("No cuenta con espacio suficiente", fakeRepository.adoptions[0].reviewerNotes)
        assertEquals(AdoptionStatus.RECHAZADA, fakeRepository.evaluateCalls[0].status)
        assertEquals("No cuenta con espacio suficiente", fakeRepository.evaluateCalls[0].reviewerNotes)
    }

    private fun pendingAdoption(): AdoptionRequest {
        return AdoptionRequest(
            id = "adoption_1",
            petId = "pet_1",
            applicantId = "applicant_1",
            housingType = "Casa",
            motivation = "Quiero adoptar",
            status = AdoptionStatus.PENDIENTE,
            reviewerNotes = null,
            createdAt = "2026-12-06",
            petName = "Luna",
        )
    }
}
