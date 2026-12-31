package com.example.data.repository

import com.example.data.local.ReelProjectDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.ReelProject
import com.example.data.model.ReviewChecklist
import com.example.data.model.ReelJsonCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReelRepository(private val dao: ReelProjectDao) {
    val allProjects: Flow<List<ReelProject>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeProject(id: Long): Flow<ReelProject?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun getProject(id: Long): ReelProject? =
        dao.getById(id)?.toDomain()

    suspend fun saveNewProject(project: ReelProject): Long {
        val now = System.currentTimeMillis()
        return dao.insert(project.copy(id = 0L, createdAt = now, updatedAt = now).toEntity())
    }

    suspend fun updateProject(project: ReelProject) {
        dao.update(project.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun renameProject(id: Long, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isNotEmpty()) {
            dao.renameById(id = id, newTitle = trimmed, updatedAt = System.currentTimeMillis())
        }
    }

    suspend fun updateReviewState(
        project: ReelProject,
        checklist: ReviewChecklist,
        approved: Boolean
    ) {
        val now = System.currentTimeMillis()
        val updated = project.copy(
            reviewChecklist = checklist,
            isApprovedForPublish = approved && checklist.allChecked,
            updatedAt = now
        )
        dao.update(updated.toEntity())
    }

    suspend fun updateVoiceSettings(
        project: ReelProject,
        voiceoverText: String,
        pitch: Float,
        rate: Float
    ) {
        dao.update(
            project.copy(
                voiceoverText = voiceoverText,
                voicePitch = pitch,
                voiceRate = rate,
                updatedAt = System.currentTimeMillis()
            ).toEntity()
        )
    }

    suspend fun deleteProject(id: Long) {
        dao.deleteById(id)
    }

    fun duplicatePayloadNote(project: ReelProject): String =
        ReelJsonCodec.encodeScenes(project.scenes)
}
