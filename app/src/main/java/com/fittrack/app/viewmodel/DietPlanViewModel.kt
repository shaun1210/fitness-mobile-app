package com.fittrack.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fittrack.app.data.FitDatabase
import com.fittrack.app.data.FoodDatabase
import com.fittrack.app.data.FoodItem
import com.fittrack.app.data.entity.DietPlan
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class SelectedFood(
    val name: String,
    val servingGrams: Int
)

class DietPlanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitDatabase.getDatabase(application)
    private val dietPlanDao = db.dietPlanDao()

    private val _currentTab = MutableStateFlow("CUTTING")
    val currentTab: StateFlow<String> = _currentTab

    val plansForCurrentTab: StateFlow<List<DietPlan>> = _currentTab
        .flatMapLatest { type -> dietPlanDao.getDietPlansByType(type) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── For creating / editing a plan ──
    private val _editingPlan = MutableStateFlow<DietPlan?>(null)
    val editingPlan: StateFlow<DietPlan?> = _editingPlan

    private val _planName = MutableStateFlow("")
    val planName: StateFlow<String> = _planName

    private val _calorieGoal = MutableStateFlow(2000)
    val calorieGoal: StateFlow<Int> = _calorieGoal

    private val _selectedFoods = MutableStateFlow<List<SelectedFood>>(emptyList())
    val selectedFoods: StateFlow<List<SelectedFood>> = _selectedFoods

    // ── Derived state ──
    val totalCalories: StateFlow<Int> = _selectedFoods.map { foods ->
        foods.sumOf { food ->
            val item = FoodDatabase.getFoodByName(food.name)
            if (item != null) (item.caloriesPer100g * food.servingGrams) / 100 else 0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalProtein: StateFlow<Float> = _selectedFoods.map { foods ->
        foods.sumOf { food ->
            val item = FoodDatabase.getFoodByName(food.name)
            if (item != null) ((item.proteinPer100g * food.servingGrams) / 100f).toDouble() else 0.0
        }.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val remainingCalories: StateFlow<Int> = combine(_calorieGoal, totalCalories) { goal, total ->
        goal - total
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun switchTab(tab: String) {
        _currentTab.value = tab
    }

    fun startNewPlan() {
        _editingPlan.value = null
        _planName.value = ""
        _calorieGoal.value = if (_currentTab.value == "BULKING") 3000 else 1800
        _selectedFoods.value = emptyList()
    }

    fun startEditPlan(plan: DietPlan) {
        _editingPlan.value = plan
        _planName.value = plan.planName
        _calorieGoal.value = plan.calorieGoal
        _selectedFoods.value = parseFoodsJson(plan.selectedFoodsJson)
    }

    fun setPlanName(name: String) {
        _planName.value = name
    }

    fun setCalorieGoal(goal: Int) {
        _calorieGoal.value = goal
    }

    fun addFood(foodName: String, servingGrams: Int = 100) {
        val current = _selectedFoods.value.toMutableList()
        val existing = current.indexOfFirst { it.name == foodName }
        if (existing >= 0) {
            current[existing] = current[existing].copy(servingGrams = current[existing].servingGrams + servingGrams)
        } else {
            current.add(SelectedFood(foodName, servingGrams))
        }
        _selectedFoods.value = current
    }

    fun removeFood(foodName: String) {
        _selectedFoods.value = _selectedFoods.value.filter { it.name != foodName }
    }

    fun updateServingSize(foodName: String, newServing: Int) {
        val current = _selectedFoods.value.toMutableList()
        val idx = current.indexOfFirst { it.name == foodName }
        if (idx >= 0) {
            if (newServing <= 0) {
                current.removeAt(idx)
            } else {
                current[idx] = current[idx].copy(servingGrams = newServing)
            }
            _selectedFoods.value = current
        }
    }

    fun canAddFood(food: FoodItem, servingGrams: Int = 100): Boolean {
        val cals = (food.caloriesPer100g * servingGrams) / 100
        return cals <= remainingCalories.value
    }

    fun savePlan() {
        val name = _planName.value.trim()
        if (name.isEmpty()) return

        val json = foodsToJson(_selectedFoods.value)
        val plan = _editingPlan.value?.copy(
            planName = name,
            calorieGoal = _calorieGoal.value,
            selectedFoodsJson = json
        ) ?: DietPlan(
            planName = name,
            planType = _currentTab.value,
            calorieGoal = _calorieGoal.value,
            selectedFoodsJson = json
        )

        viewModelScope.launch {
            dietPlanDao.insertDietPlan(plan)
        }
    }

    fun deletePlan(plan: DietPlan) {
        viewModelScope.launch {
            dietPlanDao.deleteDietPlan(plan)
        }
    }

    fun selectPlan(plan: DietPlan) {
        viewModelScope.launch {
            dietPlanDao.selectActivePlan(plan.id, plan.planType)
        }
    }

    // ── JSON helpers ──
    private fun foodsToJson(foods: List<SelectedFood>): String {
        val arr = JSONArray()
        foods.forEach { food ->
            val obj = JSONObject()
            obj.put("name", food.name)
            obj.put("servingGrams", food.servingGrams)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun parseFoodsJson(json: String): List<SelectedFood> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                SelectedFood(obj.getString("name"), obj.getInt("servingGrams"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
