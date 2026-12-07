package com.upchiapas.kt_template.presentation.features.adoptions

import com.upchiapas.kt_template.domain.model.AdoptionRequest
import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.model.Pet
import com.upchiapas.kt_template.domain.model.PetSpecies
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.domain.repository.PetRepository
import com.upchiapas.kt_template.domain.usecase.adoption.EvaluateAdoptionUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.GetAdoptionsUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.GetAvailablePetsUseCase
import com.upchiapas.kt_template.domain.usecase.adoption.RequestAdoptionUseCase
import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeAdoptionRepository
import com.upchiapas.kt_template.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class AdoptionsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeAdoptionRepository
    private lateinit var viewModel: AdoptionsViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeAdoptionRepository()
        viewModel = AdoptionsViewModel(
            getAvailablePetsUseCase = GetAvailablePetsUseCase(FakeAvailablePetsRepository()),
            requestAdoptionUseCase = RequestAdoptionUseCase(fakeRepository),
            getAdoptionsUseCase = GetAdoptionsUseCase(fakeRepository),
            evaluateAdoptionUseCase = EvaluateAdoptionUseCase(fakeRepository),
        )
    }

    @Test
    fun `loadData actualiza solicitudes en StateFlow`() = runTest {
        fakeRepository.adoptions.add(pendingAdoption(id = "adoption_1"))

        viewModel.loadData()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(1, state.adoptions.size)
        assertEquals("adoption_1", state.adoptions[0].id)
        assertEquals(AdoptionStatus.PENDIENTE, state.adoptions[0].status)
        assertTrue(fakeRepository.getAdoptionsCallCount > 0)
    }

    @Test
    fun `submitAdoptionRequest envia solicitud y actualiza StateFlow`() = runTest {
        viewModel.submitAdoptionRequest(
            petId = "pet_1",
            housingType = "Casa",
            motivation = "Quiero adoptar",
        )

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertFalse(state.isLoading)
        assertEquals("Solicitud de adopción enviada", state.actionSuccessMessage)
        assertNull(state.selectedPetForRequest)
        assertEquals(1, state.adoptions.size)
        assertEquals("pet_1", state.adoptions[0].petId)
        assertEquals(AdoptionStatus.PENDIENTE, state.adoptions[0].status)
        assertEquals(1, fakeRepository.requestCalls.size)
        assertEquals("Casa", fakeRepository.requestCalls[0].housingType)
    }

    @Test
    fun `evaluateAdoption dictamina solicitud y actualiza StateFlow`() = runTest {
        fakeRepository.adoptions.add(pendingAdoption(id = "adoption_1"))
        viewModel.loadData()

        viewModel.evaluateAdoption(
            adoptionId = "adoption_1",
            approve = true,
            notes = "Hogar adecuado",
        )

        val approved = viewModel.uiState.value
        assertFalse(approved.isSubmitting)
        assertEquals("Solicitud aprobada", approved.actionSuccessMessage)
        assertEquals(AdoptionStatus.APROBADA, approved.adoptions[0].status)
        assertEquals("Hogar adecuado", approved.adoptions[0].reviewerNotes)

        viewModel.evaluateAdoption(
            adoptionId = "adoption_1",
            approve = false,
            notes = "No cuenta con espacio",
        )

        val rejected = viewModel.uiState.value
        assertEquals("Solicitud rechazada", rejected.actionSuccessMessage)
        assertEquals(AdoptionStatus.RECHAZADA, rejected.adoptions[0].status)
        assertEquals("No cuenta con espacio", rejected.adoptions[0].reviewerNotes)
        assertEquals(2, fakeRepository.evaluateCalls.size)
    }

    private fun pendingAdoption(id: String): AdoptionRequest {
        return AdoptionRequest(
            id = id,
            petId = "pet_1",
            applicantId = "applicant_1",
            housingType = "Casa",
            motivation = "Quiero adoptar",
            status = AdoptionStatus.PENDIENTE,
            createdAt = "2026-12-06",
            petName = "Luna",
        )
    }
}

private class FakeAvailablePetsRepository : PetRepository {
    override suspend fun createPet(
        name: String,
        species: PetSpecies,
        breed: String,
        ageMonths: Int,
        description: String,
        photoFile: File,
        status: PetStatus,
    ): Resource<Pet> = Resource.Error("No usado en estas pruebas")

    override suspend fun getMyPets(): Resource<List<Pet>> = Resource.Success(emptyList())

    override suspend fun getAllPets(): Resource<List<Pet>> = Resource.Success(emptyList())

    override suspend fun getAvailablePets(): Resource<List<Pet>> = Resource.Success(emptyList())

    override suspend fun deletePet(petId: String): Resource<Unit> = Resource.Success(Unit)
}
