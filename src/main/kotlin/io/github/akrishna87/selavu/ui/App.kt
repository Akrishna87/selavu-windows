package io.github.akrishna87.selavu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import io.github.akrishna87.selavu.AppViewModel
import io.github.akrishna87.selavu.Screen

@Composable
fun SelavuApp(vm: AppViewModel) {
    val ledger by vm.ledger.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.message = null
        }
    }

    val screen = vm.screen
    val tab = vm.stack.first()
    Row(Modifier.fillMaxSize().background(palette.background)) {
        Sidebar(tab, vm::open)
        Box(Modifier.width(0.5.dp).fillMaxHeight().background(palette.separator))
        // The phone layout, centred in a column that stays a comfortable reading width.
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Scaffold(
                modifier = Modifier.widthIn(max = 760.dp),
                containerColor = palette.background,
                snackbarHost = { SnackbarHost(snackbar) },
            ) { padding ->
                val l = ledger
                if (l == null) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    return@Scaffold
                }
                when (val s = screen) {
                    Screen.Home -> HomeScreen(vm, l, padding)
                    Screen.Reports -> ReportsScreen(vm, l, padding)
                    Screen.Settings -> SettingsScreen(vm, l, padding)
                    Screen.Categories -> CategoriesScreen(vm, l, padding)
                    Screen.Repeating -> RepeatingScreen(vm, l, padding)
                    Screen.Accounts -> AccountsScreen(vm, l, padding)
                    is Screen.AccountDetail -> AccountDetailScreen(vm, l, s.accountId, padding)
                    is Screen.Edit -> androidx.compose.runtime.key(s) { EditScreen(vm, l, s.type, s.txId, padding, s.toAccountId, s.amount) }
                    is Screen.CategoryDetail -> CategoryDetailScreen(vm, l, s.categoryId, padding)
                }
            }
        }
    }
}

/** Left navigation: Home, Reports, Settings, the current one highlighted. */
@Composable
private fun Sidebar(current: Screen, onOpen: (Screen) -> Unit) {
    Column(Modifier.width(188.dp).fillMaxHeight().background(palette.bar).padding(12.dp)) {
        Text("Selavu", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.label, modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 16.dp))
        Tab("Home", Icons.Rounded.Home, current == Screen.Home) { onOpen(Screen.Home) }
        Tab("Reports", Icons.Rounded.PieChart, current == Screen.Reports) { onOpen(Screen.Reports) }
        Tab("Settings", Icons.Rounded.Settings, current == Screen.Settings) { onOpen(Screen.Settings) }
    }
}

@Composable
private fun Tab(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) palette.tint else palette.label
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(8.dp))
            .background(if (selected) palette.tint.copy(alpha = 0.14f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = color)
    }
}
