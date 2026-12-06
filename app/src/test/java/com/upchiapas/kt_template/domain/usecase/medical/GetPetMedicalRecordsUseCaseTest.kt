package com.upchiapas.kt_template.domain.usecase.medical

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeMedicalRecordRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetPetMedicalRecordsUseCaseTest {

    private lateinit var fakeRepository: FakeMedicalRecordRepository
    private lateinit var useCase: GetPetMedicalRecordsUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeMedicalRecordRepository()
        useCase = GetPetMedicalRecordsUseCase(fakeRepository)
    }

    @Test
    fun `invoke en modo offline retorna registros cacheados con isOfflineCache true`() = runTest {
        val cachedRecord = MedicalRecord(
            id = "rec_1",
            petId = "pet_123",
            vetId = "vet_1",
            recordType = MedicalRecordType.CONSULTA,
            title = "Consulta offline",
            diagnosis = "Diagnostico previo",
            voiceNoteUrl = null,
            voiceDurationSec = null,
            nextDoseDate = null,
            createdAt = "2026-12-01",
        )
        fakeRepository.recordsList.add(cachedRecord)
        fakeRepository.shouldFailRemote = true

        val emissions = useCase("pet_123").toList()

        assertEquals(2, emissions.size)
        assertTrue(emissions[0] is Resource.Loading)

        val successEmission = emissions[1]
        assertTrue(successEmission is Resource.Success)

        val successResult = successEmission as Resource.Success
        assertTrue(successResult.isOfflineCache)
        assertEquals(1, successResult.data.size)
        assertEquals("rec_1", successResult.data[0].id)
    }
}
