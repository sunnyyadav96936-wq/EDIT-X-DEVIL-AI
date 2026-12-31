package com.example.data

import android.content.Context
import com.example.core.VoiceoverPlayer
import com.example.data.ai.ReelAiRepository
import com.example.data.local.AppDatabase
import com.example.data.repository.ReelRepository

class AppContainer(context: Context) {
    private val database: AppDatabase = AppDatabase.getInstance(context)
    val reelRepository: ReelRepository = ReelRepository(database.reelProjectDao())
    val aiRepository: ReelAiRepository = ReelAiRepository()
    val voiceoverPlayer: VoiceoverPlayer = VoiceoverPlayer(context)
}
