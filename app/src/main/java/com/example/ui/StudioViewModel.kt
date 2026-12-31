package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.VoiceEngineState
import com.example.core.VoiceoverPlayer
import com.example.data.AppContainer
import com.example.data.ai.ReelAiRepository
import com.example.data.ai.formatAiErrorMessage
import com.example.data.model.GeneratedReelPackage
import com.example.data.model.ReelCatalog
import com.example.data.model.ReelProject
import com.example.data.model.ReelScene
import com.example.data.model.ReviewChecklist
import com.example.data.model.TrendingTopic
import com.example.data.repository.ReelRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "StudioViewModel"

sealed interface GeneratorUiState {
    data object Idle : GeneratorUiState
    data class Loading(val stepMessage: String) : GeneratorUiState
    data class Success(
        val generated: GeneratedReelPackage,
        val savedProjectId: Long? = null
    ) : GeneratorUiState
    data class Error(val message: String) : GeneratorUiState
}

sealed interface TrendingUiState {
    data object Idle : TrendingUiState
    data object Loading : TrendingUiState
    data class Success(val topics: List<TrendingTopic>) : TrendingUiState
    data class Error(val message: String) : TrendingUiState
}

sealed interface VoicePolishUiState {
    data object Idle : VoicePolishUiState
    data object Loading : VoicePolishUiState
    data class Success(val polishedText: String) : VoicePolishUiState
    data class Error(val message: String) : VoicePolishUiState
}

data class GeneratorFormState(
    val topic: String = "",
    val language: String = ReelCatalog.languages.first(),
    val niche: String = ReelCatalog.niches.first(),
    val tone: String = ReelCatalog.tones.first(),
    val durationSeconds: Int = 30,
    val customAngle: String = ""
)

class StudioViewModel(
    private val repository: ReelRepository,
    private val aiRepository: ReelAiRepository,
    private val voiceoverPlayer: VoiceoverPlayer
) : ViewModel() {

    val projects: StateFlow<List<ReelProject>> = repository.allProjects.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val voiceEngineState: StateFlow<VoiceEngineState> = voiceoverPlayer.state

    private val _generatorForm = MutableStateFlow(GeneratorFormState())
    val generatorForm: StateFlow<GeneratorFormState> = _generatorForm.asStateFlow()

    private val _generatorUiState = MutableStateFlow<GeneratorUiState>(GeneratorUiState.Idle)
    val generatorUiState: StateFlow<GeneratorUiState> = _generatorUiState.asStateFlow()

    private val _trendingUiState = MutableStateFlow<TrendingUiState>(TrendingUiState.Idle)
    val trendingUiState: StateFlow<TrendingUiState> = _trendingUiState.asStateFlow()

    private val _trendingNiche = MutableStateFlow(ReelCatalog.niches.first())
    val trendingNiche: StateFlow<String> = _trendingNiche.asStateFlow()

    private val _trendingLanguage = MutableStateFlow(ReelCatalog.languages.first())
    val trendingLanguage: StateFlow<String> = _trendingLanguage.asStateFlow()

    private val _voicePolishState = MutableStateFlow<VoicePolishUiState>(VoicePolishUiState.Idle)
    val voicePolishState: StateFlow<VoicePolishUiState> = _voicePolishState.asStateFlow()

    private val _selectedPublishProjectId = MutableStateFlow<Long?>(null)
    val selectedPublishProjectId: StateFlow<Long?> = _selectedPublishProjectId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun updateTopic(value: String) = _generatorForm.update { it.copy(topic = value) }
    fun updateLanguage(value: String) = _generatorForm.update { it.copy(language = value) }
    fun updateNiche(value: String) = _generatorForm.update { it.copy(niche = value) }
    fun updateTone(value: String) = _generatorForm.update { it.copy(tone = value) }
    fun updateDuration(value: Int) = _generatorForm.update { it.copy(durationSeconds = value) }
    fun updateCustomAngle(value: String) = _generatorForm.update { it.copy(customAngle = value) }

    fun applyTrendingTopic(topic: TrendingTopic, language: String) {
        _generatorForm.value = GeneratorFormState(
            topic = topic.topic,
            language = language,
            niche = topic.niche,
            tone = "Intense Devil",
            durationSeconds = topic.suggestedDuration,
            customAngle = "Opening hook direction: ${topic.hookPreview}. Angle: ${topic.viralAngle}"
        )
        _generatorUiState.value = GeneratorUiState.Idle
    }

    fun generateReelScript() {
        val form = _generatorForm.value
        val trimmedTopic = form.topic.trim()
        if (trimmedTopic.length < 3) {
            _generatorUiState.value = GeneratorUiState.Error(
                "Enter a clear Reel topic (at least 3 characters) before generating."
            )
            return
        }

        viewModelScope.launch {
            _generatorUiState.value = GeneratorUiState.Loading("Connecting to Gemini AI...")
            try {
                val result = aiRepository.generateReelPackage(
                    topic = trimmedTopic,
                    language = form.language,
                    niche = form.niche,
                    tone = form.tone,
                    durationSeconds = form.durationSeconds,
                    customAngle = form.customAngle.trim(),
                    onProgressHint = { hint ->
                        _generatorUiState.value = GeneratorUiState.Loading(hint)
                    }
                )
                // Save automatically to local Room library so work is never lost on restart
                val savedId = repository.saveNewProject(
                    ReelProject(
                        title = result.title,
                        topic = result.topic,
                        language = result.language,
                        niche = result.niche,
                        tone = result.tone,
                        durationSeconds = result.durationSeconds,
                        hook = result.hook,
                        voiceoverText = result.voiceoverText,
                        caption = result.caption,
                        hashtags = result.hashtags,
                        scenes = result.scenes
                    )
                )
                _selectedPublishProjectId.value = savedId
                _generatorUiState.value = GeneratorUiState.Success(
                    generated = result,
                    savedProjectId = savedId
                )
                emitMessage("Saved locally to My Reel Library")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Reel script generation timed out", e)
                _generatorUiState.value = GeneratorUiState.Error(
                    "Generation timed out. Please check your internet connection and retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Reel script generation failed", e)
                _generatorUiState.value = GeneratorUiState.Error(formatAiErrorMessage(e))
            }
        }
    }

    fun resetGeneratorState() {
        _generatorUiState.value = GeneratorUiState.Idle
    }

    fun setTrendingNiche(niche: String) {
        _trendingNiche.value = niche
    }

    fun setTrendingLanguage(language: String) {
        _trendingLanguage.value = language
    }

    fun fetchTrendingTopics() {
        val niche = _trendingNiche.value
        val language = _trendingLanguage.value
        viewModelScope.launch {
            _trendingUiState.value = TrendingUiState.Loading
            try {
                val topics = aiRepository.generateTrendingTopics(niche = niche, language = language)
                _trendingUiState.value = TrendingUiState.Success(topics)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Trending topics timed out", e)
                _trendingUiState.value = TrendingUiState.Error(
                    "Request timed out while fetching trending topics. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Trending topics fetch failed", e)
                _trendingUiState.value = TrendingUiState.Error(formatAiErrorMessage(e))
            }
        }
    }

    fun polishVoiceover(draftText: String, language: String, style: String) {
        if (draftText.trim().length < 5) {
            _voicePolishState.value = VoicePolishUiState.Error(
                "Type or select a voiceover script first."
            )
            return
        }
        viewModelScope.launch {
            _voicePolishState.value = VoicePolishUiState.Loading
            try {
                val polished = aiRepository.polishVoiceover(
                    draftText = draftText.trim(),
                    language = language,
                    deliveryStyle = style
                )
                _voicePolishState.value = VoicePolishUiState.Success(polished)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice polish timed out", e)
                _voicePolishState.value = VoicePolishUiState.Error(
                    "Voiceover polish timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice polish failed", e)
                _voicePolishState.value = VoicePolishUiState.Error(formatAiErrorMessage(e))
            }
        }
    }

    fun clearVoicePolishState() {
        _voicePolishState.value = VoicePolishUiState.Idle
    }

    fun speakVoiceover(text: String, language: String, pitch: Float, rate: Float) {
        voiceoverPlayer.speak(text = text, language = language, pitch = pitch, rate = rate)
    }

    fun stopVoiceover() {
        voiceoverPlayer.stop()
    }

    fun clearVoiceError() {
        voiceoverPlayer.clearError()
    }

    fun createManualDraftProject(onCreated: (Long) -> Unit) {
        val form = _generatorForm.value
        val title = form.topic.trim().ifBlank { "Untitled Devil Reel" }
        viewModelScope.launch {
            val defaultScenes = listOf(
                ReelScene(
                    sceneNumber = 1,
                    timeRange = "0-3s",
                    durationSec = 3,
                    visualDirection = "High-contrast close-up shot with dramatic dark lighting.",
                    onScreenText = "Stop scrolling.",
                    voiceLine = if (form.language == "Hindi") "एक सेकंड रुको..." else "Ek second ruko...",
                    editCue = "Quick zoom-in + bass riser SFX"
                ),
                ReelScene(
                    sceneNumber = 2,
                    timeRange = "3-10s",
                    durationSec = 7,
                    visualDirection = "Slow-motion B-roll sequence showing focus or transformation.",
                    onScreenText = "Main point here",
                    voiceLine = "",
                    editCue = "Hard cut on beat + subtle gold caption fade"
                ),
                ReelScene(
                    sceneNumber = 3,
                    timeRange = "10-15s",
                    durationSec = 5,
                    visualDirection = "Bold closing frame with eye contact or text card.",
                    onScreenText = "Save & Follow",
                    voiceLine = if (form.language == "Hindi") "अगर बात सही लगी तो सेव करो।" else "Agar baat sach lagi, toh abhi save karo.",
                    editCue = "Deep hit SFX + fade to black"
                )
            )
            val id = repository.saveNewProject(
                ReelProject(
                    title = title,
                    topic = title,
                    language = form.language,
                    niche = form.niche,
                    tone = form.tone,
                    durationSeconds = 15,
                    hook = if (form.language == "Hindi") "एक सेकंड रुको — ये सच कोई नहीं बताएगा।" else "Ek second ruko — ye sach koi nahi batayega.",
                    voiceoverText = "",
                    caption = "Write your Instagram Reel caption and call-to-action here.",
                    hashtags = "#ReelsIndia #EditXDevil #ViralReels #HindiReels",
                    scenes = defaultScenes
                )
            )
            _selectedPublishProjectId.value = id
            emitMessage("Blank offline draft created")
            onCreated(id)
        }
    }

    fun updateProject(project: ReelProject, toast: String = "Project saved locally") {
        viewModelScope.launch {
            repository.updateProject(project)
            emitMessage(toast)
        }
    }

    fun renameProject(id: Long, newTitle: String) {
        viewModelScope.launch {
            repository.renameProject(id, newTitle)
            emitMessage("Project renamed")
        }
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
            if (_selectedPublishProjectId.value == id) {
                _selectedPublishProjectId.value = null
            }
            emitMessage("Project deleted")
        }
    }

    fun selectPublishProject(id: Long) {
        _selectedPublishProjectId.value = id
    }

    fun updateReviewChecklist(project: ReelProject, checklist: ReviewChecklist) {
        viewModelScope.launch {
            val stillApproved = project.isApprovedForPublish && checklist.allChecked
            repository.updateReviewState(project, checklist, approved = stillApproved)
        }
    }

    fun setProjectApproval(project: ReelProject, approved: Boolean) {
        viewModelScope.launch {
            if (approved && !project.reviewChecklist.allChecked) {
                emitMessage("Complete all 5 review checks before approving")
                return@launch
            }
            repository.updateReviewState(project, project.reviewChecklist, approved = approved)
            emitMessage(
                if (approved) "Approved & ready to copy/share manually"
                else "Approval revoked — edit before posting"
            )
        }
    }

    fun saveVoiceSettingsToProject(
        project: ReelProject,
        voiceoverText: String,
        pitch: Float,
        rate: Float
    ) {
        viewModelScope.launch {
            repository.updateVoiceSettings(project, voiceoverText, pitch, rate)
            emitMessage("Deep voiceover saved to ${project.title}")
        }
    }

    fun emitMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        voiceoverPlayer.stop()
        super.onCleared()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(
                repository = container.reelRepository,
                aiRepository = container.aiRepository,
                voiceoverPlayer = container.voiceoverPlayer
            ) as T
        }
    }
}
