package com.sami.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sami.assistant.ui.SamiColors
import com.sami.assistant.ui.SamiTheme
import com.sami.assistant.ui.SamiViewModel
import com.sami.assistant.ui.components.ApprovalDialog
import com.sami.assistant.ui.screens.*

enum class SamiRoute(val labelBn: String, val icon: ImageVector) {
    HOME("হোম", Icons.Default.Home),
    CHAT("চ্যাট", Icons.Default.ChatBubble),
    VOICE("ভয়েস", Icons.Default.Mic),
    TASKS("টাস্ক", Icons.Default.CheckCircle),
    AUTOMATION("অটোমেশন", Icons.Default.AutoAwesome),
    MEMORY("মেমরি", Icons.Default.Psychology),
    APPS("অ্যাপস", Icons.Default.Apps),
    API("API", Icons.Default.Key),
    PRIVACY("গোপনীয়তা", Icons.Default.Security),
    SETTINGS("সেটিংস", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SamiTheme {
                val vm: SamiViewModel = viewModel()
                var currentRoute by remember { mutableStateOf(SamiRoute.HOME) }
                var drawerOpen by remember { mutableStateOf(false) }
                val pendingApproval by vm.pendingApproval.collectAsState()

                pendingApproval?.let { req ->
                    ApprovalDialog(
                        request = req,
                        onApprove = { vm.approvePendingAction() },
                        onDismiss = { vm.dismissPendingAction() }
                    )
                }

                Scaffold(
                    containerColor = SamiColors.DeepBlack,
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text(currentRoute.labelBn) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = SamiColors.DarkNavy,
                                titleContentColor = SamiColors.TextPrimary
                            ),
                            actions = {
                                TextButton(onClick = { drawerOpen = true }) {
                                    Text("সব মেনু (১০)", color = SamiColors.SoftBlue)
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = SamiColors.DarkNavy) {
                            listOf(SamiRoute.HOME, SamiRoute.CHAT, SamiRoute.VOICE, SamiRoute.TASKS, SamiRoute.AUTOMATION).forEach { route ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { currentRoute = route },
                                    icon = { Icon(route.icon, contentDescription = route.labelBn) },
                                    label = { Text(route.labelBn) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize()) {
                        when (currentRoute) {
                            SamiRoute.HOME -> HomeScreen(vm) { currentRoute = SamiRoute.CHAT }
                            SamiRoute.CHAT -> ChatScreen(vm)
                            SamiRoute.VOICE -> VoiceAssistantScreen(vm)
                            SamiRoute.TASKS -> TaskManagerScreen(vm)
                            SamiRoute.AUTOMATION -> AutomationScreen(vm)
                            SamiRoute.MEMORY -> MemoryScreen(vm)
                            SamiRoute.APPS -> ConnectedAppsScreen(vm)
                            SamiRoute.API -> ApiSettingsScreen(vm)
                            SamiRoute.PRIVACY -> PrivacyAndPermissionsScreen(vm)
                            SamiRoute.SETTINGS -> AssistantSettingsScreen(vm)
                        }
                    }

                    if (drawerOpen) {
                        AlertDialog(
                            onDismissRequest = { drawerOpen = false },
                            containerColor = SamiColors.SurfaceNavy,
                            title = { Text("SAMI স্ক্রিন নেভিগেশন", color = SamiColors.TextPrimary) },
                            text = {
                                Column {
                                    SamiRoute.entries.forEach { route ->
                                        TextButton(onClick = { currentRoute = route; drawerOpen = false }) {
                                            Icon(route.icon, contentDescription = null, tint = SamiColors.SoftBlue)
                                            Spacer(Modifier.width(8.dp))
                                            Text(route.labelBn, color = SamiColors.TextPrimary)
                                        }
                                    }
                                }
                            },
                            confirmButton = { TextButton(onClick = { drawerOpen = false }) { Text("বন্ধ") } }
                        )
                    }
                }
            }
        }
    }
}
