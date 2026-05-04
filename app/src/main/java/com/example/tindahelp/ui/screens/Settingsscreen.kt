package com.example.tindahelp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tindahelp.ui.components.TindaTopBar
import com.example.tindahelp.ui.theme.*
import com.example.tindahelp.viewmodel.AuthViewModel

// ─── Settings Screen ──────────────────────────────────────────────────────────

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val user = authState.currentUser

    Scaffold(
        topBar = {
            TindaTopBar(
                userName = user?.name ?: "User",
                userId = user?.userId ?: "00000",
                onMenuClick = onBack
            )
        },
        containerColor = GreenBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            SettingsSection("Account") {
                SettingsRow(Icons.Default.Person, "Edit profile", onClick = onNavigateProfile)
                SettingsRow(Icons.Default.Security, "Security")
                SettingsRow(Icons.Default.Notifications, "Notifications")
                SettingsRow(Icons.Default.Lock, "Privacy")
            }

            Spacer(Modifier.height(12.dp))

            SettingsSection("Support & About") {
                SettingsRow(Icons.Default.HelpOutline, "Help & Support")
                SettingsRow(Icons.Default.Info, "Terms and Policies")
            }

            Spacer(Modifier.height(12.dp))

            SettingsSection("Cache & Cellular") {
                SettingsRow(Icons.Default.Storage, "Free up space")
                SettingsRow(Icons.Default.DataSaverOn, "Data Saver")
            }

            Spacer(Modifier.height(12.dp))

            SettingsSection("Actions") {
                // Language toggle
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("English", modifier = Modifier.weight(1f))
                        var langToggle by remember { mutableStateOf(false) }
                        Switch(checked = langToggle, onCheckedChange = { langToggle = it }, colors = SwitchDefaults.colors(checkedThumbColor = GreenPrimary, checkedTrackColor = GreenLight))
                        Text("French")
                    }
                }
                Spacer(Modifier.height(4.dp))
                SettingsRow(Icons.Default.Flag, "Report a problem")
                SettingsRow(Icons.Default.PersonAdd, "Add account")
                SettingsRow(Icons.Default.Logout, "Log out", textColor = AlertRedText, onClick = onLogout)
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = SubText, modifier = Modifier.padding(bottom = 6.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(4.dp), content = content)
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    textColor: androidx.compose.ui.graphics.Color = DarkText,
    onClick: () -> Unit = {}
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = label, tint = if (textColor == DarkText) SubText else textColor, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, color = textColor, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SubText, modifier = Modifier.size(18.dp))
        }
    }
}

// ─── Profile Screen ───────────────────────────────────────────────────────────

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val authState by authViewModel.state.collectAsState()
    val user = authState.currentUser ?: return

    var name by remember { mutableStateOf(user.name) }
    var phone by remember { mutableStateOf(user.phoneNumber) }
    var dob by remember { mutableStateOf(user.dateOfBirth) }
    var country by remember { mutableStateOf(user.country) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TindaTopBar(
                userName = user.name,
                userId = user.userId,
                onMenuClick = onBack
            )
        },
        containerColor = GreenBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Edit Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GoldAccent)
                if (saved) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Saved", tint = PositiveGreen)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(GreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(56.dp))
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(GreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Change Photo", tint = White, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            ProfileField("Name", name) { name = it; saved = false }
            Spacer(Modifier.height(8.dp))

            // Read-only fields
            ProfileReadField("Phone Number", if (user.phoneNumber.isBlank()) "Not set" else "095-***-****")
            Spacer(Modifier.height(8.dp))
            ProfileReadField("User ID", user.userId)
            Spacer(Modifier.height(8.dp))

            ProfileField("Date of Birth", dob) { dob = it; saved = false }
            Spacer(Modifier.height(8.dp))
            ProfileField("Country/Region", country) { country = it; saved = false }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    authViewModel.updateProfile(
                        user.copy(name = name.trim(), phoneNumber = phone.trim(), dateOfBirth = dob.trim(), country = country.trim())
                    )
                    saved = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Text("Save Changes", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenLight
            )
        )
    }
}

@Composable
private fun ProfileReadField(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LightGray),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(value, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), fontSize = 15.sp, color = SubText)
        }
    }
}
