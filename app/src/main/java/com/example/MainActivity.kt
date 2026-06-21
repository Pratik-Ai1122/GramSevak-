package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Complaint
import com.example.data.model.PollState
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GramSamparkViewModel
import com.example.ui.viewmodel.GramSamparkViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: GramSamparkViewModel by viewModels {
        GramSamparkViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel)
            }
        }
    }
}

// Bottom navigation items enum
enum class GramTab(val label: String, val icon: @Composable () -> Unit) {
    DASHBOARD("Home", { Icon(Icons.Default.Home, contentDescription = "Dashboard Home") }),
    COMPLAINTS("Complaints", { Icon(Icons.Default.Add, contentDescription = "Complaints Tracker") }),
    NOTICES("Notices & Vote", { Icon(Icons.Default.Info, contentDescription = "Notices and Audits") })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: GramSamparkViewModel) {
    var selectedTab by remember { mutableStateOf(GramTab.DASHBOARD) }
    var showEmergencyDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val complaints by viewModel.allComplaints.collectAsStateWithLifecycle()
    val activePoll by viewModel.activePoll.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                GramTab.values().forEach { tab ->
                    val selected = selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        icon = tab.icon,
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Highly Accessible Top Title Header (Panchayat Colors)
                HeaderSection(
                    onEmergencyClick = { showEmergencyDialog = true }
                )

                // Swapped Content Panels (Visual Single-Screen structure)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (selectedTab) {
                        GramTab.DASHBOARD -> DashboardTab(
                            complaints = complaints,
                            onNavigateToForm = { selectedTab = GramTab.COMPLAINTS },
                            onNavigateToNotices = { selectedTab = GramTab.NOTICES },
                            onEmergencyClick = { showEmergencyDialog = true }
                        )
                        GramTab.COMPLAINTS -> ComplaintsTab(
                            complaints = complaints,
                            onSubmit = { category, description, landmark, name ->
                                viewModel.submitComplaint(category, description, landmark, name)
                                Toast.makeText(context, "Complaint filed successfully!", Toast.LENGTH_SHORT).show()
                            },
                            onStatusChange = { id, newStatus ->
                                viewModel.updateStatus(id, newStatus)
                            },
                            onDelete = { id ->
                                viewModel.deleteComplaint(id)
                                Toast.makeText(context, "Complaint removed.", Toast.LENGTH_SHORT).show()
                            }
                        )
                        GramTab.NOTICES -> NoticesTab(
                            activePoll = activePoll,
                            pollQuestion = viewModel.pollQuestion,
                            onVoteYes = { viewModel.voteYes() },
                            onVoteNo = { viewModel.voteNo() }
                        )
                    }
                }
            }

            // Emergency Contacts Modal Dialog (Polished, Huge touch buttons)
            if (showEmergencyDialog) {
                EmergencyContactsDialog(
                    onDismiss = { showEmergencyDialog = false },
                    onCallClick = { phone ->
                        try {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot dial path on this device", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HeaderSection(onEmergencyClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E3A8A), Color(0xFF0D253F))
                )
                drawRect(brush = brush)
            }
            .padding(top = 40.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ग्रामसंपर्क",
                    color = Color(0xFFFEF08A), // Bright saffron/sarsaparilla golden yellow
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "GramSampark",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Local Panchayat & Society Portal",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            // Huge Red Emergency Call-To-Action Button (Excellent accessibility for elders)
            Button(
                onClick = onEmergencyClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626) // Vivid red
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("top_emergency_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Contact Emergency Support",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🚨 SOS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun DashboardTab(
    complaints: List<Complaint>,
    onNavigateToForm: () -> Unit,
    onNavigateToNotices: () -> Unit,
    onEmergencyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcome and Live Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEFF6FF) // Crisp Light Sky Blue
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive avatar frame
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E3A8A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GP",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Namaste Citizen!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = "Welcome to your digital Panchayat administration board. Clear. Direct. Accessible.",
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B)
                    )
                }
            }
        }

        // Live Panchayat statistics grid
        Text(
            text = "LIVE ADMINISTRATION STATISTICS",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val submittedCount = complaints.count()
            val resolvedCount = complaints.count { it.status == "Resolved" }
            val activeIssues = (submittedCount - resolvedCount).coerceAtLeast(0)

            StatCard(
                title = "Active Issues",
                value = activeIssues.toString(),
                color = Color(0xFFD97706), // Saffron orange
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Solved",
                value = resolvedCount.toString(),
                color = Color(0xFF059669), // Emerald green
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Notices",
                value = "2 Live",
                color = Color(0xFF1E3A8A), // Navy blue
                modifier = Modifier.weight(1f)
            )
        }

        // Quick accessible action panels (large targets for rural users)
        Text(
            text = "QUICK COMMUNITY ACTIONS",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF64748B),
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionCardLarge(
                title = "📝 File New Complaint",
                subtitle = "Report issues like water clogging, bad streets, or garbage.",
                accentColor = Color(0xFF1E3A8A),
                description = "Instantly register your problem & track resolution progress with a unique tracking number.",
                onClick = onNavigateToForm
            )

            ActionCardLarge(
                title = "📢 Notice Board & Voting",
                subtitle = "Check official announcements & vote on major village audits.",
                accentColor = Color(0xFF059669),
                description = "Cast your vote on dynamic community light installations and health sub-centers.",
                onClick = onNavigateToNotices
            )

            ActionCardLarge(
                title = "📞 Emergency Gram Helplines",
                subtitle = "Active phone numbers of local leaders, police, and hospitals.",
                accentColor = Color(0xFFDC2626),
                description = "Directly call block development officers, primary health clinics, or the power station.",
                onClick = onEmergencyClick
            )
        }
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}

@Composable
fun ActionCardLarge(
    title: String,
    subtitle: String,
    accentColor: Color,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "→",
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                lineHeight = 18.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintsTab(
    complaints: List<Complaint>,
    onSubmit: (category: String, description: String, landmark: String, name: String) -> Unit,
    onStatusChange: (id: Int, newStatus: String) -> Unit,
    onDelete: (id: Int) -> Unit
) {
    var category by remember { mutableStateOf("Water Supply") }
    var description by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    // Dropdown list categories for clear select
    val categories = listOf("Water Supply", "Roads & Lights", "Waste Management", "Electricity Grid")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Smart interactive file section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.5.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "✍️ Register Panchayat Complaint",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E3A8A)
                )
                Text(
                    text = "Select a core problem area and write descriptions in simple language.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Large Segmented style Choice Cards for Elder Accessibility
                Text(
                    text = "1. Problem Category:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = category == cat
                        val borderCol = if (isSelected) Color(0xFF1E3A8A) else Color(0xFFCBD5E1)
                        val bg = if (isSelected) Color(0xFFEFF6FF) else Color.White
                        val textCol = if (isSelected) Color(0xFF1E3A8A) else Color(0xFF475569)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { category = cat }
                                .border(BorderStroke(2.dp, borderCol), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textCol
                            )
                        }
                    }
                }

                // Description Field
                Text(
                    text = "2. Complaint Details:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = {
                        Text(
                            text = "Describe your issue (e.g., Streetlight from street 3 is not working since Tuesday...)",
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("complaint_description_field"),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E3A8A),
                        unfocusedBorderColor = Color(0xFF94A3B8)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Landmark / Location
                Text(
                    text = "3. Village Location / Landmark (Optional):",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = landmark,
                    onValueChange = { landmark = it },
                    placeholder = { Text(text = "e.g. Near Big Banyan Tree, Ward 4", fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_landmark_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E3A8A),
                        unfocusedBorderColor = Color(0xFF94A3B8)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Citizen Name
                Text(
                    text = "4. Your Name (Optional):",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(text = "Rohan Singh (Leave blank for Anonymous)", fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_name_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E3A8A),
                        unfocusedBorderColor = Color(0xFF94A3B8)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Huge accessible submit button
                Button(
                    onClick = {
                        if (description.isBlank()) {
                            return@Button
                        }
                        onSubmit(category, description, landmark, name)
                        // Clear states
                        description = ""
                        landmark = ""
                        name = ""
                    },
                    enabled = description.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("submit_complaint_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E3A8A),
                        disabledContainerColor = Color(0xFFCBD5E1)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Submit to Panchayat Office",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Live Complaint Stream & Tracker Panel
        Text(
            text = "LIVE STATUS TRACKING STREAM",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 12.dp)
        )

        if (complaints.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No Complaints Logged Yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = "Submit your first complaint above to start live tracking.",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                complaints.forEach { complaint ->
                    ComplaintTrackerCard(
                        complaint = complaint,
                        onStatusChange = { newStatus ->
                            onStatusChange(complaint.id, newStatus)
                        },
                        onDeleteClick = {
                            onDelete(complaint.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ComplaintTrackerCard(
    complaint: Complaint,
    onStatusChange: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    var expandedStatusSelector by remember { mutableStateOf(false) }

    val statusColor = when (complaint.status) {
        "Submitted" -> Color(0xFF1E3A8A)     // Navy Blue
        "Under Review" -> Color(0xFFD97706)   // Amber Orange
        "In Progress" -> Color(0xFF2563EB)   // Royal Blue
        "Resolved" -> Color(0xFF059669)      // Emerald Green
        else -> Color(0xFF64748B)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Card Title & ID Badge + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = complaint.category,
                            color = statusColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = complaint.formattedId,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                }

                // Delete complaint button
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_complaint_${complaint.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Complaint",
                        tint = Color(0xFFDC2626)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body Detail Text
            Text(
                text = "${complaint.description}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                lineHeight = 20.sp
            )

            if (complaint.landmark.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "📍 Landmark: ",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF64748B)
                    )
                    Text(
                        text = complaint.landmark,
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "By ${complaint.citizenName}",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )

                // High Contrast Visual Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = complaint.status.uppercase(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // REVOLUTIONARY: Live Visual Progress Timeline (Horizontal indicator)
            Text(
                text = "RESOLUTION PROGRESS TIMELINE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            ProgressTimeline(currentStatus = complaint.status)

            Spacer(modifier = Modifier.height(16.dp))

            // Status simulation action for test purposes
            OutlinedButton(
                onClick = { expandedStatusSelector = !expandedStatusSelector },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("change_status_btn_${complaint.id}"),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1E3A8A))
            ) {
                Text(
                    text = "⚙️ Simulate Administrator Update",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = expandedStatusSelector) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Change local status for preview:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    val statuses = listOf("Submitted", "Under Review", "In Progress", "Resolved")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statuses.forEach { s ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (complaint.status == s) statusColor else Color.White)
                                    .clickable {
                                        onStatusChange(s)
                                        expandedStatusSelector = false
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (complaint.status == s) Color.White else Color(0xFF334155),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressTimeline(currentStatus: String) {
    val stages = listOf("Submitted", "Review", "In Progress", "Resolved")

    val activeIndex = when (currentStatus) {
        "Submitted" -> 0
        "Under Review" -> 1
        "In Progress" -> 2
        "Resolved" -> 3
        else -> 0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        stages.forEachIndexed { index, stage ->
            val isActive = index <= activeIndex
            val isCurrent = index == activeIndex

            val nodeBgColor = animateColorAsState(
                targetValue = when {
                    isCurrent && stage == "Resolved" -> Color(0xFF059669)
                    isCurrent -> Color(0xFFD97706)
                    isActive -> Color(0xFF1E3A8A)
                    else -> Color(0xFFE2E8F0)
                }
            )

            val textWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold
            val textColor = if (isActive) Color(0xFF0F172A) else Color(0xFF94A3B8)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Line leading to node (if not first)
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(if (isActive) Color(0xFF1E3A8A) else Color(0xFFE2E8F0))
                        )
                    }

                    // Node Dot
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(nodeBgColor.value),
                        contentAlignment = Alignment.Center
                    ) {
                        if (stage == "Resolved" && activeIndex == 3) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Done",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = (index + 1).toString(),
                                color = if (isActive) Color.White else Color(0xFF64748B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Line leading away from node (if not last)
                    if (index < stages.size - 1) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .background(if (index < activeIndex) Color(0xFF1E3A8A) else Color(0xFFE2E8F0))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stage,
                    fontSize = 11.sp,
                    fontWeight = textWeight,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun NoticesTab(
    activePoll: PollState?,
    pollQuestion: String,
    onVoteYes: () -> Unit,
    onVoteNo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Panchayat notice board section
        Text(
            text = "📢 OFFICIAL COMMUNITY NOTICE BOARD",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 12.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Notice Card 1
            NoticeCard(
                tag = "BUDGET AUDIT",
                tagColor = Color(0xFFD97706),
                title = "1. Solar Street Light Placement Town Hall",
                date = "Wednesday, June 24 at 10:00 AM",
                venue = "Panchayat Bhavan Main Assembly Room",
                description = "Joint discussion regarding location mapping first-phase solar installations. We will present budget distributions and take feedback. Attendance of at least one block volunteer requested.",
                isUrgent = true
            )

            // Notice Card 2
            NoticeCard(
                tag = "FREE HEALTH WORKSHOP",
                tagColor = Color(0xFF059669),
                title = "2. Pure Drinking Water Awareness Testing",
                date = "Friday, June 26 from 9:00 AM onwards",
                venue = "Primary Village Sub-Health Clinic",
                description = "Free safety testing of well water, open hand-pumps, and home pipes. Sponsoring purification packets and filters for verified households. Bring clean 200ml bottle sample.",
                isUrgent = false
            )
        }

        // Panchayat Active Poll & Voting Section
        Text(
            text = "🗳️ CITIZEN PARTICIPATION Ballot / Poll",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF475569),
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(bottom = 12.dp)
        )

        // Polling Card Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.5.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ACTIVE PANCHAYAT AUDIT",
                            color = Color(0xFF1E3A8A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Close Date: June 30",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = pollQuestion,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Statistics counts calculation
                val yesVotes = activePoll?.yesCount ?: 42
                val noVotes = activePoll?.noCount ?: 18
                val totalVotes = yesVotes + noVotes
                val yesPercent = if (totalVotes > 0) (yesVotes * 100) / totalVotes else 50
                val noPercent = 100 - yesPercent

                // Graphical progress indicators with high contrast colors
                Text(
                    text = "CURRENT VOTINGS RESULTS:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B),
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // YES statistics bar
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🟢 YES (Agree)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "$yesVotes votes ($yesPercent%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F5F9))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(yesPercent / 100f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF059669)) // Emerald Green
                            )
                        }
                    }

                    // NO statistics bar
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🔴 NO (Disagree)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "$noVotes votes ($noPercent%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F5F9))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(noPercent / 100f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFDC2626)) // Saffire red
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Voting Buttons: Large, Accessible, Ripple, marked with TestTags
                Text(
                    text = "CAST YOUR VOTE (Touch below to change at any time):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E3A8A),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                val userVoted = activePoll?.userVote

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // YES Button
                    OutlinedButton(
                        onClick = onVoteYes,
                        border = BorderStroke(
                            width = if (userVoted == "YES") 3.dp else 1.5.dp,
                            color = if (userVoted == "YES") Color(0xFF059669) else Color(0xFFCBD5E1)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (userVoted == "YES") Color(0xFFECFDF5) else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("vote_yes_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (userVoted == "YES") {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Voted Yes",
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = "YES 👍",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (userVoted == "YES") Color(0xFF059669) else Color(0xFF334155)
                            )
                        }
                    }

                    // NO Button
                    OutlinedButton(
                        onClick = onVoteNo,
                        border = BorderStroke(
                            width = if (userVoted == "NO") 3.dp else 1.5.dp,
                            color = if (userVoted == "NO") Color(0xFFDC2626) else Color(0xFFCBD5E1)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (userVoted == "NO") Color(0xFFFEF2F2) else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("vote_no_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (userVoted == "NO") {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Voted No",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = "NO 👎",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (userVoted == "NO") Color(0xFFDC2626) else Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoticeCard(
    tag: String,
    tagColor: Color,
    title: String,
    date: String,
    venue: String,
    description: String,
    isUrgent: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (isUrgent) 2.dp else 1.dp,
            color = if (isUrgent) Color(0xFFD97706) else Color(0xFFE2E8F0)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(tagColor.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tag,
                        color = tagColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }

                if (isUrgent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Urgent Notice",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "URGENT",
                            color = Color(0xFFD97706),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                    .padding(8.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "🗓️ Date: $date",
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "📍 Venue: $venue",
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 14.sp,
                color = Color(0xFF334155),
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
fun EmergencyContactsDialog(
    onDismiss: () -> Unit,
    onCallClick: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📞 Gram Emergency Helplines",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFDC2626)
                )
                Text(
                    text = "Click to directly dial any administrative or safety helpline on your mobile phone dynamically.",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                // List of contact cards with massive press areas (highly accessible for elderly)
                val contacts = listOf(
                    Triple("Sarpanch (Panchayat Head)", "+91 94420 12345", "Rohan Prasad Patel"),
                    Triple("Gram Sevak (Village Admin)", "+91 94420 22222", "Karan Sharma"),
                    Triple("Water Maintenance Dept.", "+91 94420 54321", "Toll-Free Helpline"),
                    Triple("Electricity Line Substation", "+91 94420 98765", "Power Outage Grievances"),
                    Triple("Primary Health Clinic (PHC)", "+91 94420 11111", "24/7 Ambulance & Doctor"),
                    Triple("Local Police Block Beat", "+91 94420 33333", "Emergency Protection desk")
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    contacts.forEach { contact ->
                        EmergencyListItem(
                            title = contact.first,
                            name = contact.third,
                            phone = contact.second,
                            onClick = { onCallClick(contact.second) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_emergency_dialog_btn")
                ) {
                    Text(
                        text = "CLOSE PANEL",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF475569),
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmergencyListItem(title: String, name: String, phone: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(12.dp)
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
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E3A8A)
                )
                Text(
                    text = name,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "📞 phone: $phone",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDC2626)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Press to Call",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
