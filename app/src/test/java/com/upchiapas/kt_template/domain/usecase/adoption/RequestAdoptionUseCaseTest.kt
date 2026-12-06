package com.upchiapas.kt_template.domain.usecase.adoption

import com.upchiapas.kt_template.domain.model.AdoptionStatus
import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeAdoptionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RequestAdoptionUseCaseTest {

    private lateinit var fakeRepository: FakeAdoptionRepository
    private lateinit var useCase: RequestAdoptionUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeAdoptionRepository()
        useCase = RequestAdoptionUseCase(fakeRepository)
    }

    @Test
    fun `invoke con housingType vacio retorna Resource Error sin invocar al repositorio`() = runTest {
        val result = useCase(
            petId = "pet_1",
            housingType = "   ",
            motivation = "Quiero darle un hogar",
        )

        assertTrue(result is Resource.Error)
        assertEquals("El tipo de vivienda es requerido", (result as Resource.Error).message)
        assertEquals(0, fakeRepository.requestCalls.size)
        assertEquals(0, fakeRepository.adoptions.size)
    }

    @Test
    fun `invoke con motivation vacia retorna Resource Error sin invocar al repositorio`() = runTest {
        val result = useCase(
            petId = "pet_1",
            housingType = "Casa",
            motivation = "   ",
        )

        assertTrue(result is Resource.Error)
        assertEquals("La motivación es requerida", (result as Resource.Error).message)
        assertEquals(0, fakeRepository.requestCalls.size)
    }

    @Test
    fun `invoke con motivation muy corta retorna Resource Error sin invocar al repositorio`() = runTest {
        val result = useCase(
            petId = "pet_1",
            housingType = "Departamento",
            motivation = "abcd",
        )

        assertTrue(result is Resource.Error)
        assertEquals(
            "La motivación debe tener al menos 5 caracteres",
            (result as Resource.Error).message,
        )
        assertEquals(0, fakeRepository.requestCalls.size)
    }

    @Test
    fun `invoke con datos validos retorna Resource Success`() = runTest {
        val result = useCase(
            petId = "pet_1",
            housingType = "Casa",
            motivation = "Quiero adoptar",
        )

        assertTrue(result is Resource.Success)
        val adoption = (result as Resource.Success).data
        assertEquals("pet_1", adoption.petId)
        assertEquals("Casa", adoption.housingType)
        assertEquals("Quiero adoptar", adoption.motivation)
        assertEquals(AdoptionStatus.PENDIENTE, adoption.status)
        assertEquals(1, fakeRepository.requestCalls.size)
        assertEquals(1, fakeRepository.adoptions.size)
    }
}
