package com.hiregrid.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hiregrid.app.core.common.NetworkResult
import com.hiregrid.app.core.ui.components.HireGridButton
import com.hiregrid.app.core.ui.components.StatusBadge
import com.hiregrid.app.core.ui.theme.Shapes
import com.hiregrid.app.data.model.CandidateProfileUpdateRequest
import com.hiregrid.app.data.model.UserDto
import com.hiregrid.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authRepository: AuthRepository,
    onLogoutSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var userState by remember { mutableStateOf<NetworkResult<UserDto>>(NetworkResult.Loading) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var editError by remember { mutableStateOf<String?>(null) }

    var editFullName by remember { mutableStateOf("") }
    var editTargetRole by remember { mutableStateOf("") }
    var editSkills by remember { mutableStateOf("") }
    var editExperience by remember { mutableStateOf("0") }
    var editLocation by remember { mutableStateOf("") }
    var editEducation by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        authRepository.getCurrentUser().collect { result ->
            userState = result
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Account", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        when (val state = userState) {
            is NetworkResult.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is NetworkResult.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            scope.launch {
                                authRepository.getCurrentUser().collect { userState = it }
                            }
                        }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is NetworkResult.Success -> {
                val user = state.data
                val isEmployer = user.role.lowercase() == "employer"
                val fullName = if (isEmployer) {
                    user.employerProfile?.fullName ?: "Employer"
                } else {
                    user.candidateProfile?.fullName ?: "Candidate"
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar Icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, Shapes.extraLarge),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isEmployer) Icons.Default.Business else Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    StatusBadge(status = user.role)

                    Spacer(modifier = Modifier.height(32.dp))

                    // Profile Details Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = Shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (isEmployer) {
                                val emp = user.employerProfile
                                ProfileDetailRow("Company", emp?.companyName ?: "Not Assigned")
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                ProfileDetailRow("Designation", emp?.designation ?: "Recruiter")
                            } else {
                                val cand = user.candidateProfile
                                ProfileDetailRow(
                                    "Target Role",
                                    cand?.headline?.takeIf { it.isNotBlank() } ?: "Not set"
                                )
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                ProfileDetailRow(
                                    "Skills",
                                    cand?.skills?.takeIf { it.isNotBlank() } ?: "No skills added"
                                )
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                ProfileDetailRow(
                                    "Location",
                                    cand?.location?.takeIf { it.isNotBlank() } ?: "Remote"
                                )
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                ProfileDetailRow("Experience", "${cand?.yearsOfExperience ?: 0} Years")
                                if (!cand?.educationLevel.isNullOrBlank()) {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                    ProfileDetailRow("Education", cand?.educationLevel ?: "")
                                }
                            }
                        }
                    }

                    if (!isEmployer) {
                        Spacer(modifier = Modifier.height(20.dp))
                        HireGridButton(
                            text = "Edit Profile & Skills",
                            onClick = {
                                val cand = user.candidateProfile
                                editFullName = cand?.fullName ?: ""
                                editTargetRole = cand?.headline ?: ""
                                editSkills = cand?.skills ?: ""
                                editExperience = (cand?.yearsOfExperience ?: 0).toString()
                                editLocation = cand?.location ?: ""
                                editEducation = cand?.educationLevel ?: ""
                                editError = null
                                showEditDialog = true
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sign Out Button
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                authRepository.logout()
                                onLogoutSuccess()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = Shapes.medium
                    ) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Delete Account Button (Google Play Compliance)
                    TextButton(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Account & Personal Data")
                    }
                }
            }
        }
    }

    // Edit Candidate Profile Dialog
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSavingProfile) showEditDialog = false },
            title = { Text("Edit Candidate Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editFullName,
                        onValueChange = { editFullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editTargetRole,
                        onValueChange = { editTargetRole = it },
                        label = { Text("Target Job Role") },
                        placeholder = { Text("e.g. Android Developer") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSkills,
                        onValueChange = { editSkills = it },
                        label = { Text("Skills (comma-separated)") },
                        placeholder = { Text("Kotlin, Python, SQL") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editExperience,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 2) {
                                editExperience = input
                            }
                        },
                        label = { Text("Experience (Years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = { editLocation = it },
                        label = { Text("Preferred Location") },
                        placeholder = { Text("Remote / City") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEducation,
                        onValueChange = { editEducation = it },
                        label = { Text("Education (Optional)") },
                        placeholder = { Text("B.Tech / MCA / B.Sc") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (editError != null) {
                        Text(
                            text = editError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSavingProfile,
                    onClick = {
                        if (editFullName.trim().length < 2) {
                            editError = "Full name must be at least 2 characters"
                            return@Button
                        }
                        isSavingProfile = true
                        editError = null
                        val exp = editExperience.trim().toIntOrNull()?.coerceIn(0, 60) ?: 0
                        scope.launch {
                            val req = CandidateProfileUpdateRequest(
                                fullName = editFullName.trim(),
                                headline = editTargetRole.trim(),
                                skills = editSkills.trim(),
                                yearsOfExperience = exp,
                                location = editLocation.trim(),
                                educationLevel = editEducation.trim()
                            )
                            authRepository.updateCandidateProfile(req).collect { res ->
                                when (res) {
                                    is NetworkResult.Success -> {
                                        userState = res
                                        isSavingProfile = false
                                        showEditDialog = false
                                    }
                                    is NetworkResult.Error -> {
                                        editError = res.message
                                        isSavingProfile = false
                                    }
                                    is NetworkResult.Loading -> Unit
                                }
                            }
                        }
                    }
                ) {
                    if (isSavingProfile) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }, enabled = !isSavingProfile) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirmation Dialog for Google Play Account Deletion
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = { Text("Delete Account permanently?") },
            text = {
                Text("This action is irreversible. All your personal data, job applications, resumes, and saved items will be deleted immediately in accordance with Google Play data safety policies.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isDeleting = true
                        scope.launch {
                            authRepository.deleteAccount().collect { res ->
                                if (res is NetworkResult.Success) {
                                    showDeleteDialog = false
                                    onLogoutSuccess()
                                }
                                isDeleting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp))
                    } else {
                        Text("Permanently Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
