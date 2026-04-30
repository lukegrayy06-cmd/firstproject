package com.deepseek.firstproject.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation.NavHostController
import com.deepseek.firstproject.models.Product
import com.deepseek.firstproject.navigation.ROUTE_LISTPRODUCT
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class ProductViewModel(var navController: NavHostController, var context: Context) {
    var cloudinaryUrl = "https://api.cloudinary.com/v1_1/dojp0mlml/image/upload" // use your cloud name
    val uploadPreset = "products"
    val databaseReference = FirebaseDatabase.getInstance().getReference("Products")

    //  Upload Product function
    fun uploadProduct(
        imageUri: Uri?,
        name: String,
        price: String,
        description: String
    ) {
        val ref = databaseReference.push()
        val productId = ref.key ?: ""

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) {
                    uploadToCloudinary(context, imageUri)
                } else {
                    ""
                }

                val productData = Product(
                    id = productId,
                    name = name,
                    price = price,
                    description = description,
                    imageUrl = imageUrl
                )

                ref.setValue(productData).addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(context, "Product saved successfully", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_LISTPRODUCT)
                    } else {
                        Toast.makeText(context, "Error: ${it.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // -------- Upload to Cloudinary --------
    private fun uploadToCloudinary(context: Context, uri: Uri): String {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes()
            ?: throw Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "image.jpg",
                RequestBody.create("image/*".toMediaTypeOrNull(), fileBytes)
            )
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder()
            .url(cloudinaryUrl)
            .post(requestBody)
            .build()
        val response = OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody ?: "")?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image URL")
    }

    // Fetch Products from db function
    fun allProducts(
        product: MutableState<Product>,
        products: SnapshotStateList<Product>
    ): SnapshotStateList<Product> {

        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                products.clear()
                for (snap in snapshot.children) {
                    val retrievedProduct = snap.getValue(Product::class.java)
                    if (retrievedProduct != null) {
                        product.value = retrievedProduct
                        products.add(retrievedProduct)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Database error", Toast.LENGTH_SHORT).show()
            }
        })

        return products
    }

    fun updateProduct(productId: String, name: String, price: String, description: String, imageUri: Uri?, oldImageUrl: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) {
                    uploadToCloudinary(context, imageUri)
                } else {
                    oldImageUrl
                }

                val updateData = Product(productId, name, price, description, imageUrl)
                databaseReference.child(productId).setValue(updateData).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(context, "Update successful", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_LISTPRODUCT)
                    } else {
                        Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun deleteProduct(productId: String) {
        databaseReference.child(productId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                navController.navigate(ROUTE_LISTPRODUCT)
            } else {
                Toast.makeText(context, "Deletion failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
