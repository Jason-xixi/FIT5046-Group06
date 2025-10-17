@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.fit5046assignment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.eco.EcoPointsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TreeStoreScreen(
    trees: List<Tree>,
    currentUser: User?,
    recordVM: PlantRecordViewModel,
    onBack: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var ecoPoints by remember { mutableStateOf(0) }
    var showSuccessMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val displayedTress = remember(searchQuery, favorites, trees) {
        val trimmedQuery = searchQuery.trim()

        val filteredTrees = trees.filter {
            trimmedQuery.isEmpty() ||
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.location.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }

        filteredTrees.sortedByDescending { tree ->
            tree.name in favorites
        }
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser == null) {
            ecoPoints = 0
        } else {
            val repository = EcoPointsRepository(context)
            repository.ecoPointsFlow(currentUser.uid).collect { points ->
                ecoPoints = points
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Tree Store",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color(0xFF111827),
                navigationIconContentColor = Color(0xFF111827)
            )
        )

        // Search Bar
        SearchBar(searchQuery) { searchQuery = it }

        showSuccessMessage?.let { message ->
            Text(
                text = message,
                color = if (message.startsWith("Success")) Color.Green else Color.Red,
                modifier = Modifier.padding(16.dp),
                fontSize = 16.sp
            )
        }

        // LazyColumn
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            items(displayedTress) { tree ->
                val isFav = tree.name in favorites
                TreeItem(
                    tree = tree,
                    isFavorite = isFav,
                    onToggleFavorite = { toggled ->
                        favorites = favorites.toMutableSet().apply {
                            if (toggled) add(tree.name) else remove(tree.name)
                        }
                    },
                    onPlant = { plantedTree ->
                        if (currentUser == null) {
                            showSuccessMessage = "Please sign in first"
                        } else if (ecoPoints >= plantedTree.points) {
                            scope.launch {
                                EcoPointsRepository(context).adjustEcoPoints(currentUser.uid, -plantedTree.points)
                                recordVM.addRecord(treeName = plantedTree.name, points = plantedTree.points)
                                showSuccessMessage = "Successfully planted ${plantedTree.name}!"
                                delay(3000)
                                showSuccessMessage = null
                            }
                        } else {
                            showSuccessMessage = "Insufficient Points"
                            scope.launch {
                                delay(3000)
                                showSuccessMessage = null
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SearchBar(searchQuery: String, onSearchQueryChanged: (String) -> Unit) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChanged,
        label = { Text("Search") },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(56.dp),
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            unfocusedIndicatorColor = Color.LightGray)
    )
}

@Composable
fun TreeItem(
    tree: Tree,
    isFavorite: Boolean,
    onToggleFavorite: (Boolean) -> Unit,
    onPlant: (Tree) -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box() {
            IconButton(
                onClick = { onToggleFavorite(!isFavorite) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = if (isFavorite)
                        Icons.Filled.Favorite
                    else
                        Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) "Unfavorite" else "Favorite",
                    tint = if (isFavorite) Color.Red else Color.Black
                )
            }
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                    // Image
                Image(
                    painter = painterResource(id = tree.imageRes),
                    contentDescription = tree.name,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .align(Alignment.CenterVertically),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = tree.name, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = tree.location, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = tree.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .padding(1.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "${tree.points} points",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = { onPlant(tree) },
                            modifier = Modifier.align(Alignment.Bottom),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Plant")
                        }
                    }
                }
            }
        }
    }
}

data class Tree(
    val name: String,
    val location: String,
    val description: String,
    val points: Int,
    val imageRes: Int
)
