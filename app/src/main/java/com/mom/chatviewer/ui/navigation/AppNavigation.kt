package com.mom.chatviewer.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mom.chatviewer.data.model.ChatFolder
import com.mom.chatviewer.ui.home.HomeScreen
import com.mom.chatviewer.ui.chat.ChatScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onChatClick = { folder ->
                    val encodedPath = Uri.encode(folder.path)
                    val encodedChatFile = Uri.encode(folder.chatFileName)
                    val encodedContact = Uri.encode(folder.contactName)
                    navController.navigate(
                        "chat/${folder.displayName}/$encodedPath/$encodedChatFile/$encodedContact"
                    )
                }
            )
        }
        composable(
            route = "chat/{displayName}/{path}/{chatFileName}/{contactName}",
            arguments = listOf(
                navArgument("displayName") { type = NavType.StringType },
                navArgument("path") { type = NavType.StringType },
                navArgument("chatFileName") { type = NavType.StringType },
                navArgument("contactName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments!!
            val folder = ChatFolder(
                displayName = args.getString("displayName")!!,
                path = Uri.decode(args.getString("path")!!),
                chatFileName = Uri.decode(args.getString("chatFileName")!!),
                contactName = Uri.decode(args.getString("contactName")!!)
            )
            ChatScreen(
                folder = folder,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
