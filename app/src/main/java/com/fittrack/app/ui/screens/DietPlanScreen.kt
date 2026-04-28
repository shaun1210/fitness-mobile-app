package com.fittrack.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.fittrack.app.data.FoodDatabase
import com.fittrack.app.data.FoodItem
import com.fittrack.app.viewmodel.DietPlanViewModel
import com.fittrack.app.viewmodel.SelectedFood

// ── Color Palette ──
private val BulkAccent = Color(0xFF7C4DFF)    // Deep Purple
private val CutAccent = Color(0xFF00E676)     // Vibrant Green
private val BulkGradient = Brush.horizontalGradient(listOf(Color(0xFF7C4DFF), Color(0xFFB388FF)))
private val CutGradient = Brush.horizontalGradient(listOf(Color(0xFF00E676), Color(0xFF69F0AE)))
private val ProteinColor = Color(0xFFE57373)
private val FruitColor = Color(0xFFFFB74D)
private val VeggieColor = Color(0xFF81C784)
private val MealColor = Color(0xFFFFD54F)
private val GrainColor = Color(0xFFCE93D8)
private val DairyColor = Color(0xFF4FC3F7)

// Meal-time colors
private val BreakfastColor = Color(0xFFFFB74D)
private val LunchColor = Color(0xFF66BB6A)
private val DinnerColor = Color(0xFF7E57C2)
private val SnackColor = Color(0xFFFF7043)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietPlanScreen(
    navController: NavController,
    viewModel: DietPlanViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val plans by viewModel.plansForCurrentTab.collectAsState()

    // Sub-screen state
    var showFoodSelector by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val accentColor by animateColorAsState(
        if (currentTab == "BULKING") BulkAccent else CutAccent,
        label = "accent"
    )

    if (showFoodSelector) {
        FoodSelectorScreen(
            viewModel = viewModel,
            accentColor = accentColor,
            onDone = {
                viewModel.savePlan()
                showFoodSelector = false
            },
            onBack = { showFoodSelector = false }
        )
        return
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.startNewPlan()
                    showCreateDialog = true
                },
                containerColor = accentColor
            ) {
                Icon(Icons.Default.Add, "Add Plan", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // ── Header ──
            Text(
                "My Diet Plans",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Customize your nutrition for your goals",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Bulking / Cutting Tabs ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp)
            ) {
                TabButton(
                    text = "🔥 Cutting",
                    isSelected = currentTab == "CUTTING",
                    accentColor = CutAccent,
                    modifier = Modifier.weight(1f)
                ) { viewModel.switchTab("CUTTING") }

                Spacer(modifier = Modifier.width(4.dp))

                TabButton(
                    text = "💪 Bulking",
                    isSelected = currentTab == "BULKING",
                    accentColor = BulkAccent,
                    modifier = Modifier.weight(1f)
                ) { viewModel.switchTab("BULKING") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Plans List ──
            if (plans.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (currentTab == "BULKING") "💪" else "🔥",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No ${currentTab.lowercase()} plans yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Tap + to create your first plan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(plans, key = { it.id }) { plan ->
                        DietPlanCard(
                            plan = plan,
                            accentColor = accentColor,
                            onSelect = { viewModel.selectPlan(plan) },
                            onEdit = {
                                viewModel.startEditPlan(plan)
                                showFoodSelector = true
                            },
                            onDelete = { viewModel.deletePlan(plan) }
                        )
                    }
                }
            }
        }
    }

    // ── Create Plan Dialog ──
    if (showCreateDialog) {
        CreatePlanDialog(
            viewModel = viewModel,
            accentColor = accentColor,
            onDismiss = { showCreateDialog = false },
            onProceed = {
                showCreateDialog = false
                showFoodSelector = true
            }
        )
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) accentColor else Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 16.dp)
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun DietPlanCard(
    plan: com.fittrack.app.data.entity.DietPlan,
    accentColor: Color,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val foods = remember(plan.selectedFoodsJson) {
        parseFoodsForDisplay(plan.selectedFoodsJson)
    }
    val totalCals = remember(foods) {
        foods.sumOf { (name, grams) ->
            val item = FoodDatabase.getFoodByName(name)
            if (item != null) (item.caloriesPer100g * grams) / 100 else 0
        }
    }
    val totalProtein = remember(foods) {
        foods.sumOf { (name, grams) ->
            val item = FoodDatabase.getFoodByName(name)
            if (item != null) ((item.proteinPer100g * grams) / 100f).toDouble() else 0.0
        }.toFloat()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (plan.isSelected)
                accentColor.copy(alpha = 0.12f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        border = if (plan.isSelected)
            androidx.compose.foundation.BorderStroke(2.dp, accentColor)
        else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (plan.isSelected) {
                            Surface(
                                shape = CircleShape,
                                color = accentColor,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Active",
                                    tint = Color.White,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            plan.planName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Goal: ${plan.calorieGoal} kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Macro summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroChip("🔥 $totalCals kcal", accentColor)
                MacroChip("💪 ${String.format("%.0f", totalProtein)}g protein", ProteinColor)
                MacroChip("🍽️ ${foods.size} foods", MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Food preview
            if (foods.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    foods.take(4).joinToString(" • ") { (name, grams) ->
                        val emoji = FoodDatabase.getFoodByName(name)?.emoji ?: "🍽️"
                        "$emoji ${name.split(" ").first()} ${grams}g"
                    } + if (foods.size > 4) " +${foods.size - 4} more" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MacroChip(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePlanDialog(
    viewModel: DietPlanViewModel,
    accentColor: Color,
    onDismiss: () -> Unit,
    onProceed: () -> Unit
) {
    val planName by viewModel.planName.collectAsState()
    val calorieGoal by viewModel.calorieGoal.collectAsState()
    var calorieText by remember { mutableStateOf(calorieGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val cals = calorieText.toIntOrNull() ?: calorieGoal
                    viewModel.setCalorieGoal(cals)
                    onProceed()
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                enabled = planName.isNotBlank() && (calorieText.toIntOrNull() ?: 0) > 0
            ) {
                Text("Select Foods →", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("New Plan", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = planName,
                    onValueChange = { viewModel.setPlanName(it) },
                    label = { Text("Plan Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = calorieText,
                    onValueChange = { calorieText = it },
                    label = { Text("Calorie Goal (kcal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

// ── Food Selector Screen ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodSelectorScreen(
    viewModel: DietPlanViewModel,
    accentColor: Color,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val selectedFoods by viewModel.selectedFoods.collectAsState()
    val totalCalories by viewModel.totalCalories.collectAsState()
    val totalProtein by viewModel.totalProtein.collectAsState()
    val calorieGoal by viewModel.calorieGoal.collectAsState()
    val remaining by viewModel.remainingCalories.collectAsState()
    val planName by viewModel.planName.collectAsState()

    var selectedMealTime by remember { mutableStateOf("BREAKFAST") }
    var selectedSubCategory by remember { mutableStateOf("ALL") }

    val categoryFoods = FoodDatabase.getFoodsByMealTimeAndCategory(selectedMealTime, selectedSubCategory)
    val availableCategories = remember(selectedMealTime) {
        FoodDatabase.getCategoriesForMealTime(selectedMealTime)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(planName.ifBlank { "Select Foods" }, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onDone) {
                        Text("Save ✓", color = accentColor, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            // Calorie budget bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Progress bar
                    val progress = if (calorieGoal > 0) (totalCalories.toFloat() / calorieGoal).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (remaining >= 0) accentColor else Color(0xFFE57373),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "🔥 $totalCalories / $calorieGoal kcal",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "${remaining} kcal remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (remaining >= 0) MaterialTheme.colorScheme.onSurfaceVariant
                                else Color(0xFFE57373)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "💪 ${String.format("%.0f", totalProtein)}g",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = ProteinColor
                            )
                            Text(
                                "protein",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // ── Meal-Time Tabs ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                MealTimeTab("🌅 Breakfast", "BREAKFAST", selectedMealTime == "BREAKFAST", BreakfastColor, Modifier.weight(1f)) {
                    selectedMealTime = "BREAKFAST"; selectedSubCategory = "ALL"
                }
                MealTimeTab("🍛 Lunch", "LUNCH", selectedMealTime == "LUNCH", LunchColor, Modifier.weight(1f)) {
                    selectedMealTime = "LUNCH"; selectedSubCategory = "ALL"
                }
                MealTimeTab("🌙 Dinner", "DINNER", selectedMealTime == "DINNER", DinnerColor, Modifier.weight(1f)) {
                    selectedMealTime = "DINNER"; selectedSubCategory = "ALL"
                }
                MealTimeTab("🍿 Snacks", "SNACK", selectedMealTime == "SNACK", SnackColor, Modifier.weight(1f)) {
                    selectedMealTime = "SNACK"; selectedSubCategory = "ALL"
                }
            }

            // ── Sub-Category Filter ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val mealTimeColor = when (selectedMealTime) {
                    "BREAKFAST" -> BreakfastColor; "LUNCH" -> LunchColor
                    "DINNER" -> DinnerColor; "SNACK" -> SnackColor; else -> accentColor
                }
                CategoryChip("All", "ALL", selectedSubCategory == "ALL", mealTimeColor) {
                    selectedSubCategory = "ALL"
                }
                if ("MEAL" in availableCategories) {
                    CategoryChip("🍛 Meals", "MEAL", selectedSubCategory == "MEAL", MealColor) {
                        selectedSubCategory = "MEAL"
                    }
                }
                if ("PROTEIN" in availableCategories) {
                    CategoryChip("🍗 Protein", "PROTEIN", selectedSubCategory == "PROTEIN", ProteinColor) {
                        selectedSubCategory = "PROTEIN"
                    }
                }
                if ("GRAIN" in availableCategories) {
                    CategoryChip("🌾 Grains", "GRAIN", selectedSubCategory == "GRAIN", GrainColor) {
                        selectedSubCategory = "GRAIN"
                    }
                }
                if ("FRUIT" in availableCategories) {
                    CategoryChip("🍎 Fruits", "FRUIT", selectedSubCategory == "FRUIT", FruitColor) {
                        selectedSubCategory = "FRUIT"
                    }
                }
                if ("VEGETABLE" in availableCategories) {
                    CategoryChip("🥦 Veg", "VEGETABLE", selectedSubCategory == "VEGETABLE", VeggieColor) {
                        selectedSubCategory = "VEGETABLE"
                    }
                }
                if ("DAIRY" in availableCategories) {
                    CategoryChip("🥛 Dairy", "DAIRY", selectedSubCategory == "DAIRY", DairyColor) {
                        selectedSubCategory = "DAIRY"
                    }
                }
            }

            // Selected foods summary
            AnimatedVisibility(
                visible = selectedFoods.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Selected (${selectedFoods.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        selectedFoods.take(6).forEach { food ->
                            val item = FoodDatabase.getFoodByName(food.name)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accentColor.copy(alpha = 0.15f),
                                modifier = Modifier.clickable { viewModel.removeFood(food.name) }
                            ) {
                                Text(
                                    "${item?.emoji ?: "🍽️"} ${food.servingGrams}g",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        if (selectedFoods.size > 6) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    "+${selectedFoods.size - 6}",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                }
            }

            // Food list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoryFoods, key = { it.name }) { food ->
                    val isSelected = selectedFoods.any { it.name == food.name }
                    val selectedItem = selectedFoods.find { it.name == food.name }
                    val canAdd = viewModel.canAddFood(food)

                    FoodItemCard(
                        food = food,
                        isSelected = isSelected,
                        selectedServing = selectedItem?.servingGrams,
                        canAdd = canAdd,
                        remaining = remaining,
                        accentColor = accentColor,
                        onAdd = { viewModel.addFood(food.name, 100) },
                        onRemove = { viewModel.removeFood(food.name) },
                        onServingChange = { grams -> viewModel.updateServingSize(food.name, grams) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    text: String,
    category: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, color) else null
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MealTimeTab(
    text: String,
    mealTime: String,
    isSelected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable { onClick() },
        color = if (isSelected) color else Color.Transparent,
        shape = RoundedCornerShape(11.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FoodItemCard(
    food: FoodItem,
    isSelected: Boolean,
    selectedServing: Int?,
    canAdd: Boolean,
    remaining: Int,
    accentColor: Color,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onServingChange: (Int) -> Unit
) {
    val cardColor = when {
        isSelected -> accentColor.copy(alpha = 0.08f)
        !canAdd -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }

    val categoryColor = when (food.category) {
        "PROTEIN" -> ProteinColor
        "FRUIT" -> FruitColor
        "VEGETABLE" -> VeggieColor
        "MEAL" -> MealColor
        "GRAIN" -> GrainColor
        "DAIRY" -> DairyColor
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)) else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(food.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            food.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (!canAdd && !isSelected)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "🔥 ${food.caloriesPer100g} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "💪 ${food.proteinPer100g}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = ProteinColor.copy(alpha = 0.8f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "🌾 ${food.carbsPer100g}g carbs",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "🍬 ${food.sugarPer100g}g sugar",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "per 100g",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                if (isSelected) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Close, "Remove",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onAdd,
                        enabled = canAdd,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Add, "Add",
                            tint = if (canAdd) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Serving slider (when selected)
            if (isSelected && selectedServing != null) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = accentColor.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(4.dp))

                val servingCals = (food.caloriesPer100g * selectedServing) / 100
                val servingProtein = (food.proteinPer100g * selectedServing) / 100f
                val servingCarbs = (food.carbsPer100g * selectedServing) / 100f
                val servingSugar = (food.sugarPer100g * selectedServing) / 100f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Serving: ${selectedServing}g",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(100.dp)
                    )
                    Slider(
                        value = selectedServing.toFloat(),
                        onValueChange = { onServingChange(((it / 50).toInt() * 50).coerceAtLeast(50)) },
                        valueRange = 50f..500f,
                        steps = 8,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        )
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "→ 🔥 $servingCals kcal",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor
                    )
                    Text(
                        "→ 💪 ${String.format("%.1f", servingProtein)}g protein",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ProteinColor
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "→ 🌾 ${String.format("%.1f", servingCarbs)}g carbs",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "→ 🍬 ${String.format("%.1f", servingSugar)}g sugar",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!canAdd && remaining < 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "⚠️ Over calorie budget by ${-remaining} kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE57373)
                    )
                }
            }
        }
    }
}

// Helper to parse JSON for display
private fun parseFoodsForDisplay(json: String): List<Pair<String, Int>> {
    if (json.isBlank()) return emptyList()
    return try {
        val arr = org.json.JSONArray(json)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            Pair(obj.getString("name"), obj.getInt("servingGrams"))
        }
    } catch (e: Exception) {
        emptyList()
    }
}