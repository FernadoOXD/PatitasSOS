package com.upchiapas.kt_template.domain.usecase.medical

import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeMedicalRecordRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class CreateMedicalRecordUseCaseTest {

    private lateinit var fakeRepository: FakeMedicalRecordRepository
    private lateinit var useCase: CreateMedicalRecordUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeMedicalRecordRepository()
        useCase = CreateMedicalRecordUseCase(fakeRepository)
    }

    @Test
    fun `invoke con duracion de voz mayor a 30s retorna Resource Error`() = runTest {
        val audioFile = File.createTempFile("temp_voice_", ".m4a")
        val result = useCase(
            petId = "pet_1",
            recordType = MedicalRecordType.VACUNA,
            title = "Vacuna Rabia",
            diagnosis = "Mascota sana",
            nextDoseDate = "2027-01-01",
            voiceNoteFile = audioFile,
            voiceDurationSec = 31,
        )

        assertTrue(result is Resource.Error)
        assertEquals("La nota de voz clínica no puede exceder de 30 segundos", (result as Resource.Error).message)
        assertEquals(0, fakeRepository.recordsList.size)
    }

    @Test
    fun `invoke con diagnostico vacio retorna Resource Error`() = runTest {
        val result = useCase(
            petId = "pet_1",
            recordType = MedicalRecordType.CONSULTA,
            title = "Consulta general",
            diagnosis = "   ",
            nextDoseDate = null,
            voiceNoteFile = null,
            voiceDurationSec = null,
        )

        assertTrue(result is Resource.Error)
        assertEquals("El diagnóstico es obligatorio", (result as Resource.Error).message)
        assertEquals(0, fakeRepository.recordsList.size)
    }

    @Test
    fun `invoke con datos validos retorna Resource Success`() = runTest {
        val audioFile = File.createTempFile("temp_voice_", ".m4a")
        val result = useCase(
            petId = "pet_1",
            recordType = MedicalRecordType.VACUNA,
            title = "Vacuna Rabia",
            diagnosis = "Mascota sana",
            nextDoseDate = "2027-01-01",
            voiceNoteFile = audioFile,
            voiceDurationSec = 28,
        )

        assertTrue(result is Resource.Success)
        val record = (result as Resource.Success).data
        assertEquals("pet_1", record.petId)
        assertEquals("Vacuna Rabia", record.title)
        assertEquals(1, fakeRepository.recordsList.size)
    }
}
