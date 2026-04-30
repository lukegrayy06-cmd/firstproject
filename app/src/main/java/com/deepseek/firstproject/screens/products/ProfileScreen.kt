package com.deepseek.firstproject.screens.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.deepseek.firstproject.data.AuthViewModel
import com.deepseek.firstproject.models.User

@Composable
fun ProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }

    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        authViewModel.getUserDetails { retrievedUser ->
            user = retrievedUser
            isLoading = false
        }
    }

    ProfileContent(
        user = user,
        isLoading = isLoading,
        onLogout = { authViewModel.logout() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    user: User?,
    isLoading: Boolean,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Profile") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Cyan
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Picture
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                if (user?.profilePicUrl != null) {
                    AsyncImage(
                        model = user.profilePicUrl,
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                if (user != null) {
                    Text(
                        text = user.fullname,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.email,
                        fontSize = 16.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            ProfileInfoRow(label = "User ID", value = user.userId)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(label = "Role", value = user.role)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(label = "Phone", value = user.phone ?: "N/A")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(label = "Location", value = user.location ?: "Nairobi, Kenya")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            ProfileInfoRow(label = "Membership", value = user.membership ?: "Standard")
                        }
                    }
                } else {
                    Text(text = "Failed to load user data", color = Color.Red)
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("LOGOUT")
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold)
        Text(text = value, color = Color.DarkGray)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        user = User(
            fullname = "John Doe",
            email = "johndoe@example.com",
            userId = "123456789",
            role = "Admin",
            phone = "+254 700 123456",
            location = "Nairobi, Kenya",
            membership = "Premium",
            profilePicUrl = "https://randomuser.me/api/portraits/men/75.jpg" // ✅ sample image
        ),
        isLoading = false,
        onLogout = {}
    )
}
