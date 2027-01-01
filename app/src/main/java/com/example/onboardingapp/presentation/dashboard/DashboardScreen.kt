package com.example.onboardingapp.presentation.dashboard

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.onboardingapp.R
import com.example.onboardingapp.domain.model.DashboardSummary
import kotlinx.coroutines.launch

val LatoFamily = FontFamily(
    Font(R.font.lato, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.Bold)
)

val ActiveColor = Color(0xFF05A9CA)
val PenaltiesColor = Color(0xFFE03939)

@Composable
fun DashboardScreen(
    onProfileClick: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    DashboardContent(
        uiState = uiState,
        onTabSelected = viewModel::selectTab,
        onProfileClick = onProfileClick
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onTabSelected: (Int) -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.selectedTabIndex,
        pageCount = { uiState.tabs.size }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.selectedTabIndex) {
        if (pagerState.currentPage != uiState.selectedTabIndex) {
            pagerState.animateScrollToPage(uiState.selectedTabIndex)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (uiState.selectedTabIndex != pagerState.currentPage) {
            onTabSelected(pagerState.currentPage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TopBar Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(ActiveColor)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.size(30.dp))
            Text(
                text = "Report",
                color = Color.White,
                fontSize = 22.sp,
                fontFamily = LatoFamily,
                fontWeight = FontWeight.Bold
            )
            Image(
                painter = painterResource(id = R.drawable.user_profile_icon),
                contentDescription = "User Profile",
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onProfileClick() }
            )
        }

        // TabLayout
        TabRow(
            selectedTabIndex = uiState.selectedTabIndex,
            containerColor = Color.White,
            contentColor = ActiveColor,
            indicator = { tabPositions ->
                if (uiState.selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTabIndex]),
                        color = ActiveColor
                    )
                }
            }
        ) {
            uiState.tabs.forEachIndexed { index, title ->
                Tab(
                    selected = uiState.selectedTabIndex == index,
                    onClick = {
                        onTabSelected(index)
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    text = {
                        Text(
                            text = title,
                            color = if (uiState.selectedTabIndex == index) ActiveColor else Color(0xFF555555),
                            fontFamily = LatoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                )
            }
        }

        // Horizontal Pager for Tab Content
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(465.dp)
                .background(Color.White)
        ) { page ->
            when (page) {
                0 -> VolumeTabContent()
                1 -> RevenueTabContent()
                else -> PenaltiesTabContent()
            }
        }

        // Financial Summary Section (Bottom)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(vertical = 6.dp)
        ) {
            SummaryRow(label = "Revenue", value = uiState.summary.revenue, fontSize = 13.sp)

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.6f),
                thickness = 1.dp,
                modifier = Modifier
                    .width(350.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(4.dp))

            SummaryRow(label = "Fuel Surcharge", value = uiState.summary.fuelSurcharge, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(3.dp))
            SummaryRow(label = "Expenses", value = uiState.summary.expenses, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(3.dp))
            SummaryRow(label = "Penalties", value = uiState.summary.penalties, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(6.dp))
            SummaryRow(label = "Total Profit", value = uiState.summary.totalProfit, fontSize = 13.sp)
        }
    }
}

@Composable
private fun VolumeTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Volume Report",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "January 2024",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        VolumeCard(
            title = "Collections",
            titleColor = PenaltiesColor,
            description = "An analysis of how many collections\nyou have made"
        )
        VolumeCard(
            title = "Deliveries",
            titleColor = ActiveColor,
            description = "An analysis of how many collections\nyou have made"
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Volume",
                    fontSize = 17.sp,
                    fontFamily = LatoFamily,
                    color = Color.Black
                )
                Text(
                    text = "80",
                    fontSize = 17.sp,
                    fontFamily = LatoFamily,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
private fun VolumeCard(
    title: String,
    titleColor: Color,
    description: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontFamily = LatoFamily,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 15.sp,
                    fontFamily = LatoFamily,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row {
                    PillChip(text = "Total: 10")
                    Spacer(modifier = Modifier.width(16.dp))
                    PillChip(text = "Total: 30")
                }
            }
            Image(
                painter = painterResource(id = R.drawable.volume_box),
                contentDescription = title,
                modifier = Modifier.size(80.dp)
            )
        }
    }
}

@Composable
private fun PillChip(text: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFC4C4C4), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontFamily = LatoFamily,
            color = Color.Black
        )
    }
}

@Composable
private fun RevenueTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Revenue Report",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "January 2024",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Revenue items...", fontFamily = LatoFamily, modifier = Modifier.padding(10.dp))
    }
}

@Composable
private fun PenaltiesTabContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Revenue Report",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                color = Color.Black
            )
            Text(
                text = "January - 2024",
                fontSize = 18.sp,
                fontFamily = LatoFamily,
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("No Record", fontFamily = LatoFamily, modifier = Modifier.padding(10.dp))
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 25.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = fontSize,
            fontFamily = LatoFamily
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = fontSize,
            fontFamily = LatoFamily
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    MaterialTheme {
        DashboardContent(
            uiState = DashboardUiState(
                selectedTabIndex = 0,
                summary = DashboardSummary(
                    revenue = "R1389.20",
                    fuelSurcharge = "R120.90",
                    expenses = "R0.00",
                    penalties = "R0.00",
                    totalProfit = "R1 486.80"
                )
            )
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun DashboardDarkPreview() {
    MaterialTheme {
        DashboardContent(
            uiState = DashboardUiState(
                selectedTabIndex = 1,
                summary = DashboardSummary()
            )
        )
    }
}
