package id.komarasa.pos.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.komarasa.pos.features.products.ProductViewModel

@Composable
fun CategorySettingsCard(
    productViewModel: ProductViewModel,
    userRole: String,
    primaryColor: Color
) {
    var newCategoryInput by remember { mutableStateOf("") }
    var editingOldName by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }
    val darkCoffeeColor = Color(0xFF111827)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Product Categories Management", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = darkCoffeeColor)
            Text("Configure, rename, or delete category filters used across the system register dynamically.", fontSize = 17.sp, color = Color(0xFF4B5563))

            val categoriesList by productViewModel.categoriesFlow.collectAsStateWithLifecycle()
            val categories = categoriesList.map { it.name }.ifEmpty { listOf("Food", "Beverage", "Snack") }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = newCategoryInput,
                    onValueChange = { newCategoryInput = it },
                    label = { Text("Add Category Name") },
                    textStyle = LocalTextStyle.current.copy(fontSize = 22.sp, color = Color.Black),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = Color.DarkGray
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (newCategoryInput.isNotBlank()) {
                            productViewModel.addCategory(newCategoryInput.trim(), userRole)
                            newCategoryInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.White),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Active Filter Categories:", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = darkCoffeeColor)

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF9FAFB), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cat, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    editingOldName = cat
                                    renameInput = cat
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Rename", tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    productViewModel.deleteCategory(cat, userRole)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            editingOldName?.let { oldName ->
                AlertDialog(
                    onDismissRequest = { editingOldName = null },
                    title = { Text("Rename Category", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Change category name \"$oldName\". This automatically redefines existing catalog product groups.", fontSize = 22.sp, color = Color.Gray)
                            OutlinedTextField(
                                value = renameInput,
                                onValueChange = { renameInput = it },
                                label = { Text("New Name") },
                                textStyle = LocalTextStyle.current.copy(fontSize = 22.sp, color = Color.Black),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = Color.DarkGray,
                                    focusedLabelColor = primaryColor,
                                    unfocusedLabelColor = Color.DarkGray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (renameInput.isNotBlank() && renameInput.trim() != oldName) {
                                    productViewModel.renameCategory(oldName, renameInput.trim(), userRole)
                                }
                                editingOldName = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Rename", fontSize = 22.sp)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { editingOldName = null }) {
                            Text("Cancel", fontSize = 22.sp)
                        }
                    }
                )
            }
        }
    }
}
