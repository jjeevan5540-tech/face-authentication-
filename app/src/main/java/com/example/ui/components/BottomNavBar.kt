package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VervenestOrange
import com.example.ui.viewmodel.NavigationTab

@Composable
fun BottomNavBar(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color(0xFF0A111E))
            .border(
                width = 1.dp,
                color = Color(0xFF1E2D4A),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ),
        containerColor = Color(0xFF0A111E),
        windowInsets = WindowInsets.navigationBars
    ) {
        // 1. Scanner Tab
        NavigationBarItem(
            selected = selectedTab == NavigationTab.SCANNER,
            onClick = { onTabSelected(NavigationTab.SCANNER) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Face Scanner"
                )
            },
            label = {
                Text(
                    text = "Scanner",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = VervenestOrange,
                indicatorColor = VervenestOrange,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_scanner")
        )

        // 2. Staff Roster Tab
        NavigationBarItem(
            selected = selectedTab == NavigationTab.EMPLOYEES,
            onClick = { onTabSelected(NavigationTab.EMPLOYEES) },
            icon = {
                Icon(
                    imageVector = Icons.Default.People,
                    contentDescription = "Staff Roster"
                )
            },
            label = {
                Text(
                    text = "Roster",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = VervenestOrange,
                indicatorColor = VervenestOrange,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_employees")
        )

        // 3. Shift Operations Tab
        NavigationBarItem(
            selected = selectedTab == NavigationTab.SHIFTS,
            onClick = { onTabSelected(NavigationTab.SHIFTS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Shift Operations"
                )
            },
            label = {
                Text(
                    text = "Operations",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = VervenestOrange,
                indicatorColor = VervenestOrange,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_shifts")
        )

        // 4. Analytics & Intelligence Tab
        NavigationBarItem(
            selected = selectedTab == NavigationTab.ANALYTICS,
            onClick = { onTabSelected(NavigationTab.ANALYTICS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Analytics"
                )
            },
            label = {
                Text(
                    text = "Analytics",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = VervenestOrange,
                indicatorColor = VervenestOrange,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_analytics")
        )

        // 5. Settings Tab
        NavigationBarItem(
            selected = selectedTab == NavigationTab.SETTINGS,
            onClick = { onTabSelected(NavigationTab.SETTINGS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings"
                )
            },
            label = {
                Text(
                    text = "Settings",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = VervenestOrange,
                indicatorColor = VervenestOrange,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("nav_tab_settings")
        )
    }
}
