package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.GoldGradientButton
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InstagramPublishScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ReelEditorScreen
import com.example.ui.screens.ReelPreviewScreen
import com.example.ui.screens.ScriptGeneratorScreen
import com.example.ui.screens.TrendingTopicsScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldTintContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SandText

object Routes {
    const val DASHBOARD = "dashboard"
    const val GENERATOR = "generator"
    const val LIBRARY = "library"
    const val PUBLISH = "publish"
    const val TRENDING = "trending"
    const val VOICE_STUDIO = "voice_studio"
    const val EDITOR = "editor/{projectId}"
    const val PREVIEW = "preview/{projectId}"

    fun editor(projectId: Long) = "editor/$projectId"
    fun preview(projectId: Long) = "preview/$projectId"
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = Routes.DASHBOARD,
        labelRes = R.string.nav_studio,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_studio"
    ),
    BottomNavTab(
        route = Routes.GENERATOR,
        labelRes = R.string.nav_create,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_create"
    ),
    BottomNavTab(
        route = Routes.LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_tab_library"
    ),
    BottomNavTab(
        route = Routes.PUBLISH,
        labelRes = R.string.nav_publish,
        selectedIcon = Icons.Filled.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_tab_publish"
    )
)

@Composable
fun StudioApp(viewModel: StudioViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val generatorForm by viewModel.generatorForm.collectAsStateWithLifecycle()
    val generatorUiState by viewModel.generatorUiState.collectAsStateWithLifecycle()
    val trendingUiState by viewModel.trendingUiState.collectAsStateWithLifecycle()
    val trendingNiche by viewModel.trendingNiche.collectAsStateWithLifecycle()
    val trendingLanguage by viewModel.trendingLanguage.collectAsStateWithLifecycle()
    val voicePolishState by viewModel.voicePolishState.collectAsStateWithLifecycle()
    val voiceEngineState by viewModel.voiceEngineState.collectAsStateWithLifecycle()
    val selectedPublishProjectId by viewModel.selectedPublishProjectId.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val topLevelRoutes = remember { bottomNavTabs.map { it.route }.toSet() }
    val showBottomBar = currentRoute in topLevelRoutes

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianSurface,
                    contentColor = GoldChampagne,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = ObsidianBorder, thickness = 1.dp)
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        contentColor = GoldChampagne,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        bottomNavTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GoldChampagne,
                                    selectedTextColor = GoldChampagne,
                                    indicatorColor = GoldTintContainer,
                                    unselectedIconColor = SandText,
                                    unselectedTextColor = SandText
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    projects = projects,
                    onOpenReelGenerator = { navigateToTab(Routes.GENERATOR) },
                    onOpenTrendingTopics = { navController.navigate(Routes.TRENDING) },
                    onOpenScriptGenerator = { navigateToTab(Routes.GENERATOR) },
                    onOpenVoiceStudio = { navController.navigate(Routes.VOICE_STUDIO) },
                    onOpenReelEditor = {
                        val latest = projects.firstOrNull()
                        if (latest != null) {
                            navController.navigate(Routes.editor(latest.id))
                        } else {
                            viewModel.createManualDraftProject { newId ->
                                navController.navigate(Routes.editor(newId))
                            }
                        }
                    },
                    onOpenLibrary = { navigateToTab(Routes.LIBRARY) },
                    onOpenInstagramPublish = { navigateToTab(Routes.PUBLISH) },
                    onPreviewProject = { id -> navController.navigate(Routes.preview(id)) }
                )
            }

            composable(Routes.GENERATOR) {
                ScriptGeneratorScreen(
                    form = generatorForm,
                    uiState = generatorUiState,
                    onTopicChange = viewModel::updateTopic,
                    onLanguageChange = viewModel::updateLanguage,
                    onNicheChange = viewModel::updateNiche,
                    onToneChange = viewModel::updateTone,
                    onDurationChange = viewModel::updateDuration,
                    onCustomAngleChange = viewModel::updateCustomAngle,
                    onGenerateClick = viewModel::generateReelScript,
                    onDismissError = viewModel::resetGeneratorState,
                    onCreateOfflineDraft = {
                        viewModel.createManualDraftProject { newId ->
                            navController.navigate(Routes.editor(newId))
                        }
                    },
                    onOpenPreview = { id -> navController.navigate(Routes.preview(id)) },
                    onOpenEditor = { id -> navController.navigate(Routes.editor(id)) },
                    onOpenPublishReview = { id ->
                        viewModel.selectPublishProject(id)
                        navigateToTab(Routes.PUBLISH)
                    },
                    onSpeakVoiceover = { text, lang ->
                        viewModel.speakVoiceover(text, lang, pitch = 0.72f, rate = 0.94f)
                    },
                    onCopyToast = viewModel::emitMessage
                )
            }

            composable(Routes.LIBRARY) {
                LibraryScreen(
                    projects = projects,
                    onCreateNewReel = { navigateToTab(Routes.GENERATOR) },
                    onPreviewProject = { id -> navController.navigate(Routes.preview(id)) },
                    onEditProject = { id -> navController.navigate(Routes.editor(id)) },
                    onReviewProject = { id ->
                        viewModel.selectPublishProject(id)
                        navigateToTab(Routes.PUBLISH)
                    },
                    onRenameProject = viewModel::renameProject,
                    onDeleteProject = viewModel::deleteProject
                )
            }

            composable(Routes.PUBLISH) {
                InstagramPublishScreen(
                    projects = projects,
                    selectedProjectId = selectedPublishProjectId,
                    onSelectProject = viewModel::selectPublishProject,
                    onUpdateChecklist = viewModel::updateReviewChecklist,
                    onSetApproval = viewModel::setProjectApproval,
                    onOpenPreview = { id -> navController.navigate(Routes.preview(id)) },
                    onCreateNewReel = { navigateToTab(Routes.GENERATOR) },
                    onCopyToast = viewModel::emitMessage
                )
            }

            composable(Routes.TRENDING) {
                TrendingTopicsScreen(
                    selectedNiche = trendingNiche,
                    selectedLanguage = trendingLanguage,
                    uiState = trendingUiState,
                    onNicheSelected = viewModel::setTrendingNiche,
                    onLanguageSelected = viewModel::setTrendingLanguage,
                    onFetchTopics = viewModel::fetchTrendingTopics,
                    onUseTopic = { topic ->
                        viewModel.applyTrendingTopic(topic, trendingLanguage)
                        navigateToTab(Routes.GENERATOR)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Routes.VOICE_STUDIO) {
                VoiceStudioScreen(
                    projects = projects,
                    voiceEngineState = voiceEngineState,
                    polishState = voicePolishState,
                    onSpeak = viewModel::speakVoiceover,
                    onStop = viewModel::stopVoiceover,
                    onPolish = viewModel::polishVoiceover,
                    onClearPolish = viewModel::clearVoicePolishState,
                    onClearVoiceError = viewModel::clearVoiceError,
                    onSaveToProject = viewModel::saveVoiceSettingsToProject,
                    onBackClick = {
                        viewModel.stopVoiceover()
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Routes.EDITOR,
                arguments = listOf(navArgument("projectId") { type = NavType.LongType })
            ) { entry ->
                val projectId = entry.arguments?.getLong("projectId") ?: -1L
                val project = projects.find { it.id == projectId }
                if (project == null) {
                    MissingProjectFallback(onBackClick = { navController.popBackStack() })
                } else {
                    ReelEditorScreen(
                        project = project,
                        onSaveProject = { updated -> viewModel.updateProject(updated) },
                        onSaveAndPreview = { updated ->
                            viewModel.updateProject(updated, toast = "Saved — opening 9:16 preview")
                            navController.navigate(Routes.preview(updated.id)) {
                                popUpTo(Routes.editor(updated.id)) { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = Routes.PREVIEW,
                arguments = listOf(navArgument("projectId") { type = NavType.LongType })
            ) { entry ->
                val projectId = entry.arguments?.getLong("projectId") ?: -1L
                val project = projects.find { it.id == projectId }
                if (project == null) {
                    MissingProjectFallback(onBackClick = { navController.popBackStack() })
                } else {
                    ReelPreviewScreen(
                        project = project,
                        onSpeakText = viewModel::speakVoiceover,
                        onStopVoice = viewModel::stopVoiceover,
                        onEditProject = { navController.navigate(Routes.editor(project.id)) },
                        onOpenInstagramReview = {
                            viewModel.selectPublishProject(project.id)
                            navigateToTab(Routes.PUBLISH)
                        },
                        onCopyToast = viewModel::emitMessage,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun MissingProjectFallback(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Project Not Found",
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "This project may have been deleted from your local library.",
                style = MaterialTheme.typography.bodyMedium,
                color = SandText
            )
            Spacer(modifier = Modifier.height(16.dp))
            GoldGradientButton(
                text = "Go Back",
                onClick = onBackClick
            )
        }
    }
}
