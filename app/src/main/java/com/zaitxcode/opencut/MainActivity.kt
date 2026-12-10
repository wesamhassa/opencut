package com.zaitxcode.opencut

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zaitxcode.opencut.ui.account.AccountScreen
import com.zaitxcode.opencut.ui.editor.EditorScreen
import com.zaitxcode.opencut.ui.export.ExportScreen
import com.zaitxcode.opencut.ui.home.HomeScreen
import com.zaitxcode.opencut.ui.theme.OpenCutTheme

private object AppRoute {
    const val HOME = "home"
    const val ACCOUNT = "account"
    const val EDITOR = "editor/{projectId}"
    const val EXPORT = "export/{projectId}"

    fun editor(projectId: String) = "editor/${Uri.encode(projectId)}"
    fun export(projectId: String) = "export/${Uri.encode(projectId)}"
}

/**
 * Single application entry point.
 *
 * Navigation destinations own their own lifecycle and ViewModel stores, so opening
 * another project cannot accidentally reuse the previous editor session.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OpenCutTheme {
                WeCutNavigation()
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun WeCutNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HOME,
    ) {
        composable(AppRoute.HOME) {
            HomeScreen(
                onOpenProject = { projectId ->
                    navController.navigate(AppRoute.editor(projectId))
                },
                onCreateProject = { projectId ->
                    navController.navigate(AppRoute.editor(projectId))
                },
                onOpenAccount = {
                    navController.navigate(AppRoute.ACCOUNT)
                },
            )
        }

        composable(
            route = AppRoute.EDITOR,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId")
            if (projectId != null) {
                EditorScreen(
                    projectId = projectId,
                    onBack = { navController.popBackStack() },
                    onExport = { navController.navigate(AppRoute.export(projectId)) },
                )
            }
        }

        composable(
            route = AppRoute.EXPORT,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { entry ->
            val projectId = entry.arguments?.getString("projectId")
            if (projectId != null) {
                ExportScreen(
                    projectId = projectId,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        composable(AppRoute.ACCOUNT) {
            AccountScreen(
                onBack = { navController.popBackStack() },
                onSignedOut = { navController.popBackStack(AppRoute.HOME, inclusive = false) },
            )
        }
    }
}
