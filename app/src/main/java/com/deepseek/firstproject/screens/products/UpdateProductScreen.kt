package com.deepseek.firstproject.screens.products

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.deepseek.firstproject.data.ProductViewModel
import com.deepseek.firstproject.models.Product
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProductScreen(navController: NavHostController, productId: String) {
    val context = LocalContext.current
    val productViewModel = remember { ProductViewModel(navController, context) }
    
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var currentImageUrl by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    
    val databaseReference = FirebaseDatabase.getInstance().getReference("Products").child(productId)

    // Load existing data
    LaunchedEffect(productId) {
        databaseReference.get().addOnSuccessListener { snapshot ->
            val product = snapshot.getValue(Product::class.java)
            if (product != null) {
                name = product.name
                price = product.price
                description = product.description
                currentImageUrl = product.imageUrl
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Update Product") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Cyan)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Product Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Product Price") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Product Description") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Image Preview
            val painter = rememberAsyncImagePainter(
                model = imageUri ?: currentImageUrl
            )
            Image(
                painter = painter,
                contentDescription = "Product Image",
                modifier = Modifier.size(200.dp),
                contentScale = ContentScale.Crop
            )
            
            Button(onClick = { launcher.launch("image/*") }) {
                Text("Change Image")
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = {
                    productViewModel.updateProduct(productId, name, price, description, imageUri, currentImageUrl)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("UPDATE PRODUCT")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { productViewModel.deleteProduct(productId) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("DELETE PRODUCT")
            }
        }
    }
}
