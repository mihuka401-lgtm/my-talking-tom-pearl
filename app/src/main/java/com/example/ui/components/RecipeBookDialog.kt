package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.CocktailRecipeInfo
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.PearlAmber
import com.example.ui.theme.PearlCream
import com.example.ui.theme.PearlDeepCocoa

@Composable
fun RecipeBookDialog(
  discoveredIds: Set<String>,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PearlCream,
      shadowElevation = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.recipe_book_title),
              style = MaterialTheme.typography.titleLarge,
              color = PearlDeepCocoa,
            )
            Text(
              text = stringResource(
                R.string.recipe_book_progress,
                discoveredIds.size,
                CocktailRecipeInfo.entries.size,
              ),
              style = MaterialTheme.typography.bodyMedium,
              color = PearlDeepCocoa.copy(alpha = 0.75f),
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.minigame_close),
              tint = PearlDeepCocoa,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.height(340.dp),
        ) {
          items(CocktailRecipeInfo.entries) { recipe ->
            val unlocked = recipe.id in discoveredIds
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = if (unlocked) Color.White else Color.White.copy(alpha = 0.55f),
              border = if (unlocked) BorderStroke(1.5.dp, PearlAmber) else null,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (unlocked) recipe.emoji else "❓",
                  fontSize = 26.sp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (unlocked) recipe.title else stringResource(R.string.recipe_locked_name),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = PearlDeepCocoa,
                  )
                  Text(
                    text = recipe.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PearlDeepCocoa.copy(alpha = 0.72f),
                  )
                }
                Icon(
                  imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                  contentDescription = null,
                  tint = if (unlocked) MeterGreen else PearlDeepCocoa.copy(alpha = 0.35f),
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
