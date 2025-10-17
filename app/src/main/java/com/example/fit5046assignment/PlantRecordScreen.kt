package com.example.fit5046assignment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PlantRecordScreen(viewModel: PlantRecordViewModel) {
    val records = viewModel.records

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Planting Records", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        if (records.isEmpty()) {
            Text("No planting records yet.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(records) { r ->
                    PlantRecordRow(r)
                }
            }
        }
    }
}

@Composable
private fun PlantRecordRow(record: PlantRecord) {
    val dateStr = remember(record.timestamp) {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date(record.timestamp))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(record.treeName, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(dateStr, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text(
                text = record.points.toString(),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}















