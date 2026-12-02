package com.upchiapas.kt_template.domain.usecase.medical

import com.upchiapas.kt_template.domain.model.MedicalRecord
import com.upchiapas.kt_template.domain.repository.MedicalRecordRepository
import com.upchiapas.kt_template.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPetMedicalRecordsUseCase @Inject constructor(
    private val medicalRecordRepository: MedicalRecordRepository,
) {
    operator fun invoke(petId: String): Flow<Resource<List<MedicalRecord>>> {
        return medicalRecordRepository.getPetMedicalRecords(petId)
    }
}
