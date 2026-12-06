package com.upchiapas.kt_template.presentation.features.medical

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.model.MedicalRecordType
import com.upchiapas.kt_template.domain.model.User
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.model.UserSession
import com.upchiapas.kt_template.domain.usecase.medical.CreateMedicalRecordUseCase
import com.upchiapas.kt_template.domain.usecase.medical.GetPetMedicalRecordsUseCase
import com.upchiapas.kt_template.fake.FakeAudioRecorderSource
import com.upchiapas.kt_template.fake.FakeMedicalRecordRepository
import com.upchiapas.kt_template.fake.FakeSessionManager
import com.upchiapas.kt_template.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MedicalCardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeMedicalRecordRepository
    private lateinit var fakeAudioRecorder: FakeAudioRecorderSource
    private lateinit var fakeSessionManager: FakeSessionManager
    private lateinit var viewModel: MedicalCardViewModel

    @Before
    fun setUp() = runTest {
        fakeRepository = FakeMedicalRecordRepository()
        fakeAudioRecorder = FakeAudioRecorderSource()
        fakeSessionManager = FakeSessionManager()

        val user = User(
            id = "vet_1",
            fullName = "Dr. Carlos",
            email = "carlos@vet.com",
            phone = "9611234567",
            role = UserRole.VETERINARIO_REFUGIO,
        )
        fakeSessionManager.saveSession(UserSession("token_123", user))

        val getUseCase = GetPetMedicalRecordsUseCase(fakeRepository)
        val createUseCase = CreateMedicalRecordUseCase(fakeRepository)

        viewModel = MedicalCardViewModel(
            getPetMedicalRecordsUseCase = getUseCase,
            createMedicalRecordUseCase = createUseCase,
            audioRecorderSource = fakeAudioRecorder,
            sessionManager = fakeSessionManager,
        )
    }

    @Test
    fun `loadRecords actualiza lista de registros en StateFlow`() = runTest {
        val record = MedicalRecord(
            id = "rec_100",
            petId = "pet_55",
            vetId = "vet_1",
            recordType = MedicalRecordType.VACUNA,
            title = "Vacuna Quintuple",
            diagnosis = "Excelente estado",
            voiceNoteUrl = null,
            voiceDurationSec = null,
            nextDoseDate = "2027-01-01",
            createdAt = "2026-12-02",
        )
        fakeRepository.recordsList.add(record)

        viewModel.loadRecords("pet_55")

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.records.size)
        assertEquals("Vacuna Quintuple", state.records[0].title)
        assertEquals(UserRole.VETERINARIO_REFUGIO, state.currentUserRole)
    }

    @Test
    fun `ciclo de grabacion de audio cambia isRecording a true y luego false`() = runTest {
        assertFalse(viewModel.uiState.value.isRecording)

        viewModel.startRecording()
        assertTrue(viewModel.uiState.value.isRecording)

        viewModel.stopRecording()
        assertFalse(viewModel.uiState.value.isRecording)
        assertTrue(viewModel.uiState.value.recordedVoiceFile != null)
    }

    @Test
    fun `createRecord guarda nuevo registro y actualiza lista inmediatamente`() = runTest {
        viewModel.createRecord(
            petId = "pet_55",
            recordType = MedicalRecordType.CONSULTA,
            title = "Consulta de control",
            diagnosis = "Peso adecuado, temperatura normal",
            nextDoseDate = null,
        )

        val state = viewModel.uiState.value
        assertTrue(state.isCreateSuccess)
        assertEquals(1, state.records.size)
        assertEquals("Consulta de control", state.records[0].title)
    }
}
