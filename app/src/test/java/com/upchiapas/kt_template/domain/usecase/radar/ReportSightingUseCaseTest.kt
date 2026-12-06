package com.upchiapas.kt_template.domain.usecase.radar

import com.upchiapas.kt_template.domain.util.Resource
import com.upchiapas.kt_template.fake.FakeCameraCaptureSource
import com.upchiapas.kt_template.fake.FakeLocationTrackerSource
import com.upchiapas.kt_template.fake.FakeLostAlertRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class ReportSightingUseCaseTest {

    private lateinit var fakeRepository: FakeLostAlertRepository
    private lateinit var fakeLocationTracker: FakeLocationTrackerSource
    private lateinit var fakeCamera: FakeCameraCaptureSource
    private lateinit var useCase: ReportSightingUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeLostAlertRepository()
        fakeLocationTracker = FakeLocationTrackerSource()
        fakeCamera = FakeCameraCaptureSource()
        useCase = ReportSightingUseCase(fakeRepository)
    }

    @Test
    fun `invoke con notas vacias o coordenadas invalidas retorna Resource Error`() = runTest {
        val file = File.createTempFile("photo_", ".jpg")
        val resultNotes = useCase(
            alertId = "alert_123",
            latitude = 16.75,
            longitude = -93.11,
            photoFile = file,
            notes = "   ",
        )

        assertTrue(resultNotes is Resource.Error)
        assertEquals("Las observaciones del avistamiento son obligatorias", (resultNotes as Resource.Error).message)

        val resultCoords = useCase(
            alertId = "alert_123",
            latitude = 95.0,
            longitude = -93.11,
            photoFile = file,
            notes = "Lo vi corriendo",
        )

        assertTrue(resultCoords is Resource.Error)
        assertEquals("Las coordenadas GPS no son válidas", (resultCoords as Resource.Error).message)
    }

    @Test
    fun `invoke con foto inexistente retorna Resource Error`() = runTest {
        val invalidFile = File("invalido_inexistente.jpg")
        val result = useCase(
            alertId = "alert_123",
            latitude = 16.75,
            longitude = -93.11,
            photoFile = invalidFile,
            notes = "Lo vi cerca del parque",
        )

        assertTrue(result is Resource.Error)
        assertEquals("Es obligatorio tomar o seleccionar una foto de evidencia del avistamiento", (result as Resource.Error).message)
    }

    @Test
    fun `invoke combinando LocationTrackerSource y CameraCaptureSource con datos validos retorna Resource Success`() = runTest {
        val gpsResult = fakeLocationTracker.getCurrentLocation()
        val cameraResult = fakeCamera.captureCompressedPhoto()

        assertTrue(gpsResult is Resource.Success)
        assertTrue(cameraResult is Resource.Success)

        val geoPoint = (gpsResult as Resource.Success).data
        val photoFile = (cameraResult as Resource.Success).data

        val result = useCase(
            alertId = "alert_123",
            latitude = geoPoint.latitude,
            longitude = geoPoint.longitude,
            photoFile = photoFile,
            notes = "Lo vi en la avenida central cerca del semáforo",
        )

        assertTrue(result is Resource.Success)
        val sighting = (result as Resource.Success).data
        assertEquals("alert_123", sighting.alertId)
        assertEquals(16.75, sighting.latitude, 0.001)
        assertEquals("Lo vi en la avenida central cerca del semáforo", sighting.notes)
        assertEquals(1, fakeRepository.sightings.size)
    }
}
