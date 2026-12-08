package com.example.grzeniec

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.History
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.grzeniec.data.AppDatabase
import androidx.navigation.navArgument
import com.example.grzeniec.ui.theme.NavigatorBarLight
import com.example.grzeniec.ui.theme.GrzeniecTheme
import com.example.grzeniec.ui.theme.navigationBarItemColors
import com.example.grzeniec.viewmodel.SpendingViewModel
import com.example.grzeniec.ui.TransactionDetails
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.text.TextUtils
import com.example.grzeniec.data.BudgetData
import com.example.grzeniec.data.SpendingRepository
import com.example.grzeniec.service.NotificationListener

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext)

        val repository = SpendingRepository(dao = db.spendingDao(),
            routineDao = db.routineSpendingDao(),
            categoryDao = db.categoryDao(),
            budgetData = BudgetData(applicationContext))

        val viewModel: SpendingViewModel by viewModels {
            SpendingViewModel.provideFactory(repository)
        }
        enableEdgeToEdge()
        setContent {
            GrzeniecTheme {
                ScaffoldView(viewModel = viewModel)
            }
        }
        if(!notificationServiceEnabled(this))
        {
            requestNotificationPermission(this)
        }
        else
        {
            reconnectNotificationListener(this)
        }
    }
}

@Composable
fun ScaffoldView(viewModel: SpendingViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val itemColors = navigationBarItemColors()
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = NavigatorBarLight) {
                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = { navController.navigate("home")},
                    icon = {Icon(Icons.Default.Home, contentDescription = "Strona główna")},
                    label = {Text("Strona Główna")},
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = currentRoute == "history",
                    onClick = { navController.navigate("history")},
                    icon = {Icon(Icons.Default.History, contentDescription = "Historia")},
                    label = {Text("Historia")},
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                Home(
                    onNavigateToCharts = { navController.navigate("chart_page") },
                    onNavigateToDetail = { id, title, category, date, amount ->
                        navController.navigate(
                            "details/$id/${Uri.encode(title)}/${Uri.encode(category)}/${Uri.encode(date)}/${Uri.encode(amount)}"
                        )
                    },
                    viewModel = viewModel
                )
            }

            composable("history") {
                History(
                    viewModel = viewModel,
                    onNavigateToProfile = {
                        navController.navigate("history")
                    },
                    onNavigateToDetail = { id, title, category, date, amount ->
                        navController.navigate(
                            "details/$id/${Uri.encode(title)}/${Uri.encode(category)}/${Uri.encode(date)}/${Uri.encode(amount)}"
                        )
                    }
                )
            }

            composable("chart_page") {
                ChartPage(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("routine_spendings") {
                RoutineSpendings(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "details/{id}/{title}/{category}/{date}/{amount}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("title") { type = NavType.StringType },
                    navArgument("category") { type = NavType.StringType },
                    navArgument("date") { type = NavType.StringType },
                    navArgument("amount") { type = NavType.StringType }
                )
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                TransactionDetails(
                    title = entry.arguments?.getString("title") ?: "",
                    category = entry.arguments?.getString("category") ?: "",
                    date = entry.arguments?.getString("date") ?: "",
                    amount = entry.arguments?.getString("amount") ?: "",
                    onBackClick = { navController.popBackStack() },
                    onDeleteClick = {
                        viewModel.deleteSpendingById(id)
                        navController.popBackStack()
                    }
                )
            }
        }

    }
}

fun notificationServiceEnabled(context: Context): Boolean {
    val pkgName = context.packageName
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    if (!TextUtils.isEmpty(flat)) {
        val names = flat.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (name in names) {
            val cn = ComponentName.unflattenFromString(name)
            if (cn != null && TextUtils.equals(pkgName, cn.packageName)) {
                return true
            }
        }
    }
    return false
}

fun requestNotificationPermission(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    context.startActivity(intent)
}

fun reconnectNotificationListener(context: Context) {
    val componentName = ComponentName(context, NotificationListener::class.java)
    NotificationListenerService.requestRebind(componentName)
}