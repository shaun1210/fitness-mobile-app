package com.fittrack.app.data

data class FoodItem(
    val name: String,
    val category: String,       // "PROTEIN", "FRUIT", "VEGETABLE", "GRAIN", "DAIRY", "MEAL"
    val mealTime: String,       // "BREAKFAST", "LUNCH_DINNER", "SNACK", "ANY"
    val emoji: String,
    val caloriesPer100g: Int,
    val proteinPer100g: Float,
    val carbsPer100g: Float,
    val sugarPer100g: Float
)

object FoodDatabase {

    // ══════════════════════════════════════════════
    //  🍳  B R E A K F A S T
    // ══════════════════════════════════════════════

    val breakfastMeals = listOf(
        // ── Indian Breakfast Meals ──
        FoodItem("Poha (Flattened Rice)", "MEAL", "BREAKFAST", "🍚", 130, 2.5f, 21.0f, 2.1f),
        FoodItem("Upma (Semolina)", "MEAL", "BREAKFAST", "🍲", 150, 3.5f, 23.8f, 2.4f),
        FoodItem("Idli (2 pcs)", "MEAL", "BREAKFAST", "🫓", 78, 2.0f, 12.2f, 1.2f),
        FoodItem("Masala Dosa", "MEAL", "BREAKFAST", "🫓", 133, 2.6f, 21.5f, 2.1f),
        FoodItem("Plain Dosa", "MEAL", "BREAKFAST", "🫓", 120, 2.0f, 19.6f, 2.0f),
        FoodItem("Rava Dosa", "MEAL", "BREAKFAST", "🫓", 145, 2.2f, 23.8f, 2.4f),
        FoodItem("Uttapam", "MEAL", "BREAKFAST", "🫓", 125, 3.0f, 19.8f, 2.0f),
        FoodItem("Aloo Paratha", "MEAL", "BREAKFAST", "🫓", 210, 4.5f, 33.6f, 3.4f),
        FoodItem("Paneer Paratha", "MEAL", "BREAKFAST", "🫓", 250, 8.0f, 38.1f, 3.8f),
        FoodItem("Gobi Paratha", "MEAL", "BREAKFAST", "🫓", 190, 3.5f, 30.8f, 3.1f),
        FoodItem("Methi Thepla", "MEAL", "BREAKFAST", "🫓", 170, 4.0f, 26.9f, 2.7f),
        FoodItem("Moong Dal Cheela", "MEAL", "BREAKFAST", "🫓", 120, 7.0f, 16.1f, 1.6f),
        FoodItem("Besan Cheela", "MEAL", "BREAKFAST", "🫓", 160, 6.5f, 23.4f, 2.3f),
        FoodItem("Medu Vada (2 pcs)", "MEAL", "BREAKFAST", "🍩", 180, 5.0f, 28.0f, 2.8f),
        FoodItem("Puri Bhaji", "MEAL", "BREAKFAST", "🫓", 270, 4.0f, 44.4f, 4.4f),
        FoodItem("Sabudana Khichdi", "MEAL", "BREAKFAST", "🍚", 180, 1.5f, 30.4f, 3.0f),
        FoodItem("Chole Bhature", "MEAL", "BREAKFAST", "🫓", 310, 7.0f, 49.3f, 4.9f),
        FoodItem("Pesarattu", "MEAL", "BREAKFAST", "🫓", 110, 6.0f, 15.0f, 1.5f),
        FoodItem("Appam", "MEAL", "BREAKFAST", "🫓", 120, 1.8f, 19.7f, 2.0f),
        FoodItem("Puttu", "MEAL", "BREAKFAST", "🍚", 135, 2.5f, 21.9f, 2.2f),

        // ── General Breakfast Items ──
        FoodItem("Oatmeal (Cooked)", "GRAIN", "BREAKFAST", "🥣", 71, 2.5f, 10.7f, 1.1f),
        FoodItem("Scrambled Eggs (2)", "PROTEIN", "BREAKFAST", "🍳", 147, 10.0f, 18.7f, 1.9f),
        FoodItem("Boiled Eggs (2)", "PROTEIN", "BREAKFAST", "🥚", 155, 13.0f, 18.0f, 1.8f),
        FoodItem("Egg White Omelette", "PROTEIN", "BREAKFAST", "🍳", 52, 11.0f, 1.4f, 0.1f),
        FoodItem("Greek Yogurt", "DAIRY", "BREAKFAST", "🥛", 97, 9.0f, 10.7f, 1.1f),
        FoodItem("Whole Wheat Toast (2)", "GRAIN", "BREAKFAST", "🍞", 247, 13.0f, 34.1f, 3.4f),
        FoodItem("Peanut Butter Toast", "GRAIN", "BREAKFAST", "🥜", 290, 10.0f, 43.8f, 4.4f),
        FoodItem("Banana Smoothie", "MEAL", "BREAKFAST", "🥤", 90, 1.5f, 14.7f, 1.5f),
        FoodItem("Protein Smoothie", "MEAL", "BREAKFAST", "🥤", 120, 15.0f, 10.5f, 1.1f),
        FoodItem("Muesli with Milk", "GRAIN", "BREAKFAST", "🥣", 170, 5.0f, 26.2f, 2.6f),
        FoodItem("Overnight Oats", "GRAIN", "BREAKFAST", "🥣", 150, 5.5f, 22.4f, 2.2f),
        FoodItem("Avocado Toast", "MEAL", "BREAKFAST", "🥑", 210, 4.5f, 33.6f, 3.4f),
        FoodItem("Fruit Bowl", "FRUIT", "BREAKFAST", "🍓", 60, 0.8f, 9.9f, 7.9f),
        FoodItem("Cornflakes with Milk", "GRAIN", "BREAKFAST", "🥣", 160, 3.0f, 25.9f, 2.6f),
        FoodItem("Sprouts Salad", "PROTEIN", "BREAKFAST", "🌱", 105, 7.0f, 13.5f, 1.4f),
        FoodItem("Dalia (Broken Wheat)", "GRAIN", "BREAKFAST", "🥣", 90, 3.5f, 13.3f, 1.3f),
        FoodItem("Ragi Porridge", "GRAIN", "BREAKFAST", "🥣", 80, 2.5f, 12.2f, 1.2f)
    )

    // ══════════════════════════════════════════════
    //  🍛  L U N C H  &  D I N N E R
    // ══════════════════════════════════════════════

    val lunchDinnerMeals = listOf(
        // ── Indian Main Courses (Veg) ──
        FoodItem("Dal Tadka", "MEAL", "LUNCH_DINNER", "🍛", 120, 7.0f, 16.1f, 1.6f),
        FoodItem("Dal Makhani", "MEAL", "LUNCH_DINNER", "🍛", 150, 6.5f, 21.7f, 2.2f),
        FoodItem("Chana Masala", "MEAL", "LUNCH_DINNER", "🍛", 165, 9.0f, 22.6f, 2.3f),
        FoodItem("Rajma Chawal", "MEAL", "LUNCH_DINNER", "🍛", 140, 6.0f, 20.3f, 2.0f),
        FoodItem("Kadhi Chawal", "MEAL", "LUNCH_DINNER", "🍛", 100, 3.0f, 15.4f, 1.5f),
        FoodItem("Palak Paneer", "MEAL", "LUNCH_DINNER", "🍛", 170, 9.0f, 23.4f, 2.3f),
        FoodItem("Shahi Paneer", "MEAL", "LUNCH_DINNER", "🍛", 220, 8.5f, 32.5f, 3.2f),
        FoodItem("Paneer Butter Masala", "MEAL", "LUNCH_DINNER", "🍛", 240, 9.0f, 35.7f, 3.6f),
        FoodItem("Matar Paneer", "MEAL", "LUNCH_DINNER", "🍛", 180, 8.0f, 25.9f, 2.6f),
        FoodItem("Paneer Tikka", "MEAL", "LUNCH_DINNER", "🧀", 250, 14.0f, 33.9f, 3.4f),
        FoodItem("Aloo Gobi", "MEAL", "LUNCH_DINNER", "🥔", 100, 2.5f, 15.7f, 1.6f),
        FoodItem("Baingan Bharta", "MEAL", "LUNCH_DINNER", "🍆", 90, 2.0f, 14.3f, 1.4f),
        FoodItem("Bhindi Masala", "MEAL", "LUNCH_DINNER", "🫑", 85, 2.0f, 13.5f, 1.4f),
        FoodItem("Mixed Veg Curry", "MEAL", "LUNCH_DINNER", "🥘", 95, 2.5f, 14.9f, 1.5f),
        FoodItem("Veg Biryani", "MEAL", "LUNCH_DINNER", "🍚", 155, 3.5f, 24.7f, 2.5f),
        FoodItem("Veg Pulao", "MEAL", "LUNCH_DINNER", "🍚", 140, 3.0f, 22.4f, 2.2f),
        FoodItem("Chole (Chickpea Curry)", "MEAL", "LUNCH_DINNER", "🍛", 165, 9.0f, 22.6f, 2.3f),
        FoodItem("Sambar Rice", "MEAL", "LUNCH_DINNER", "🍚", 130, 4.0f, 19.9f, 2.0f),
        FoodItem("Rasam Rice", "MEAL", "LUNCH_DINNER", "🍚", 80, 1.5f, 12.9f, 1.3f),
        FoodItem("Veg Khichdi", "MEAL", "LUNCH_DINNER", "🍚", 115, 4.0f, 17.3f, 1.7f),
        FoodItem("Mushroom Masala", "MEAL", "LUNCH_DINNER", "🍄", 95, 3.0f, 14.5f, 1.5f),
        FoodItem("Malai Kofta", "MEAL", "LUNCH_DINNER", "🍛", 230, 5.0f, 36.8f, 3.7f),
        FoodItem("Navratan Korma", "MEAL", "LUNCH_DINNER", "🍛", 200, 4.0f, 32.2f, 3.2f),

        // ── Indian Main Courses (Non-Veg) ──
        FoodItem("Butter Chicken", "MEAL", "LUNCH_DINNER", "🍗", 230, 14.0f, 30.4f, 3.0f),
        FoodItem("Chicken Tikka Masala", "MEAL", "LUNCH_DINNER", "🍗", 200, 15.0f, 24.5f, 2.5f),
        FoodItem("Tandoori Chicken", "MEAL", "LUNCH_DINNER", "🍗", 165, 25.0f, 11.4f, 1.1f),
        FoodItem("Chicken Biryani", "MEAL", "LUNCH_DINNER", "🍚", 190, 12.0f, 24.8f, 2.5f),
        FoodItem("Mutton Biryani", "MEAL", "LUNCH_DINNER", "🍚", 210, 11.0f, 29.0f, 2.9f),
        FoodItem("Egg Biryani", "MEAL", "LUNCH_DINNER", "🍚", 170, 8.0f, 24.1f, 2.4f),
        FoodItem("Chicken Curry", "MEAL", "LUNCH_DINNER", "🍛", 175, 16.0f, 19.4f, 1.9f),
        FoodItem("Mutton Rogan Josh", "MEAL", "LUNCH_DINNER", "🍛", 200, 18.0f, 22.4f, 2.2f),
        FoodItem("Fish Curry", "MEAL", "LUNCH_DINNER", "🐟", 135, 15.0f, 13.1f, 1.3f),
        FoodItem("Prawn Masala", "MEAL", "LUNCH_DINNER", "🦐", 150, 18.0f, 13.6f, 1.4f),
        FoodItem("Keema Matar", "MEAL", "LUNCH_DINNER", "🍛", 180, 14.0f, 21.7f, 2.2f),
        FoodItem("Egg Curry", "MEAL", "LUNCH_DINNER", "🥚", 140, 10.0f, 17.5f, 1.8f),
        FoodItem("Kadai Chicken", "MEAL", "LUNCH_DINNER", "🍗", 185, 16.0f, 21.2f, 2.1f),
        FoodItem("Chicken Korma", "MEAL", "LUNCH_DINNER", "🍗", 210, 13.0f, 27.6f, 2.8f),

        // ── Indian Breads (accompany meals) ──
        FoodItem("Roti / Chapati", "GRAIN", "LUNCH_DINNER", "🫓", 120, 3.5f, 18.5f, 1.9f),
        FoodItem("Naan", "GRAIN", "LUNCH_DINNER", "🫓", 260, 9.0f, 39.2f, 3.9f),
        FoodItem("Tandoori Roti", "GRAIN", "LUNCH_DINNER", "🫓", 120, 3.5f, 18.5f, 1.9f),
        FoodItem("Garlic Naan", "GRAIN", "LUNCH_DINNER", "🫓", 290, 8.5f, 44.8f, 4.5f),
        FoodItem("Butter Naan", "GRAIN", "LUNCH_DINNER", "🫓", 310, 8.0f, 48.6f, 4.9f),
        FoodItem("Laccha Paratha", "GRAIN", "LUNCH_DINNER", "🫓", 240, 4.0f, 39.2f, 3.9f),
        FoodItem("Missi Roti", "GRAIN", "LUNCH_DINNER", "🫓", 165, 5.5f, 25.0f, 2.5f),
        FoodItem("Kulcha", "GRAIN", "LUNCH_DINNER", "🫓", 270, 7.5f, 42.0f, 4.2f),

        // ── Rice Preparations ──
        FoodItem("Steamed Basmati Rice", "GRAIN", "LUNCH_DINNER", "🍚", 130, 2.7f, 20.9f, 2.1f),
        FoodItem("Jeera Rice", "GRAIN", "LUNCH_DINNER", "🍚", 145, 2.5f, 23.6f, 2.4f),
        FoodItem("Brown Rice", "GRAIN", "LUNCH_DINNER", "🍚", 110, 2.6f, 17.4f, 1.7f),
        FoodItem("Lemon Rice", "GRAIN", "LUNCH_DINNER", "🍚", 150, 2.5f, 24.5f, 2.5f),
        FoodItem("Curd Rice", "MEAL", "LUNCH_DINNER", "🍚", 110, 3.5f, 16.8f, 1.7f),

        // ── General Lunch/Dinner ──
        FoodItem("Grilled Chicken Breast", "PROTEIN", "LUNCH_DINNER", "🍗", 165, 31.0f, 7.2f, 0.7f),
        FoodItem("Baked Salmon", "PROTEIN", "LUNCH_DINNER", "🐟", 208, 20.0f, 22.4f, 2.2f),
        FoodItem("Tuna (Canned)", "PROTEIN", "LUNCH_DINNER", "🐟", 116, 26.0f, 2.1f, 0.2f),
        FoodItem("Tilapia", "PROTEIN", "LUNCH_DINNER", "🐟", 96, 20.0f, 2.8f, 0.3f),
        FoodItem("Shrimp", "PROTEIN", "LUNCH_DINNER", "🦐", 99, 24.0f, 0.5f, 0.1f),
        FoodItem("Tofu (Firm)", "PROTEIN", "LUNCH_DINNER", "🧈", 144, 17.0f, 13.3f, 1.3f),
        FoodItem("Lentils (Cooked)", "PROTEIN", "LUNCH_DINNER", "🫘", 116, 9.0f, 14.0f, 1.4f),
        FoodItem("Chickpeas (Cooked)", "PROTEIN", "LUNCH_DINNER", "🫘", 164, 9.0f, 22.4f, 2.2f),
        FoodItem("Black Beans (Cooked)", "PROTEIN", "LUNCH_DINNER", "🫘", 132, 9.0f, 16.8f, 1.7f),
        FoodItem("Paneer (Plain)", "PROTEIN", "LUNCH_DINNER", "🧀", 265, 18.0f, 33.8f, 3.4f),
        FoodItem("Tempeh", "PROTEIN", "LUNCH_DINNER", "🫘", 192, 20.0f, 19.6f, 2.0f),
        FoodItem("Quinoa (Cooked)", "GRAIN", "LUNCH_DINNER", "🥣", 120, 4.4f, 17.9f, 1.8f),

        // ── Salads & Sides ──
        FoodItem("Green Salad", "VEGETABLE", "LUNCH_DINNER", "🥗", 20, 1.2f, 2.7f, 0.3f),
        FoodItem("Raita", "DAIRY", "LUNCH_DINNER", "🥛", 50, 2.0f, 7.3f, 0.7f),
        FoodItem("Papad (Roasted)", "MEAL", "LUNCH_DINNER", "🫓", 120, 4.0f, 18.2f, 1.8f),
        FoodItem("Pickle (Achar)", "MEAL", "LUNCH_DINNER", "🥒", 150, 1.0f, 25.5f, 2.6f),
        FoodItem("Kachumber Salad", "VEGETABLE", "LUNCH_DINNER", "🥗", 25, 1.0f, 3.7f, 0.4f),

        // ── Vegetables (for sides) ──
        FoodItem("Broccoli", "VEGETABLE", "LUNCH_DINNER", "🥦", 34, 2.8f, 4.0f, 0.4f),
        FoodItem("Spinach (Cooked)", "VEGETABLE", "LUNCH_DINNER", "🥬", 23, 2.9f, 2.0f, 0.2f),
        FoodItem("Sweet Potato", "VEGETABLE", "LUNCH_DINNER", "🍠", 86, 1.6f, 13.9f, 12.5f),
        FoodItem("Carrot", "VEGETABLE", "LUNCH_DINNER", "🥕", 41, 0.9f, 6.5f, 0.7f),
        FoodItem("Bell Pepper", "VEGETABLE", "LUNCH_DINNER", "🫑", 31, 1.0f, 4.7f, 0.5f),
        FoodItem("Cucumber", "VEGETABLE", "LUNCH_DINNER", "🥒", 16, 0.7f, 2.3f, 0.2f),
        FoodItem("Tomato", "VEGETABLE", "LUNCH_DINNER", "🍅", 18, 0.9f, 2.5f, 0.2f),
        FoodItem("Avocado", "VEGETABLE", "LUNCH_DINNER", "🥑", 160, 2.0f, 26.6f, 2.7f)
    )

    // ══════════════════════════════════════════════
    //  🍿  S N A C K S
    // ══════════════════════════════════════════════

    val snacks = listOf(
        FoodItem("Masala Noodles (Maggi)", "MEAL", "SNACK", "🍜", 400, 8.0f, 55.0f, 2.5f),
        FoodItem("Hakka Noodles", "MEAL", "SNACK", "🍜", 350, 7.0f, 45.0f, 3.0f),
        FoodItem("Pasta (White Sauce)", "MEAL", "SNACK", "🍝", 280, 6.0f, 35.0f, 4.0f),
        FoodItem("Pasta (Red Sauce)", "MEAL", "SNACK", "🍝", 250, 5.0f, 30.0f, 5.0f),

        // ── Indian Snacks ──
        FoodItem("Samosa (1 pc)", "MEAL", "SNACK", "🥟", 250, 3.5f, 41.3f, 4.1f),
        FoodItem("Kachori (1 pc)", "MEAL", "SNACK", "🥟", 270, 3.0f, 45.1f, 4.5f),
        FoodItem("Pakora / Bhaji", "MEAL", "SNACK", "🧆", 200, 3.0f, 32.9f, 3.3f),
        FoodItem("Dhokla", "MEAL", "SNACK", "🟡", 135, 4.0f, 20.8f, 2.1f),
        FoodItem("Khandvi", "MEAL", "SNACK", "🟡", 140, 5.0f, 21.0f, 2.1f),
        FoodItem("Chaat (Papdi)", "MEAL", "SNACK", "🥙", 175, 3.0f, 28.5f, 2.9f),
        FoodItem("Pani Puri (6 pcs)", "MEAL", "SNACK", "🥙", 150, 2.0f, 24.8f, 2.5f),
        FoodItem("Bhel Puri", "MEAL", "SNACK", "🥙", 160, 3.5f, 25.5f, 2.6f),
        FoodItem("Sev Puri", "MEAL", "SNACK", "🥙", 180, 3.0f, 29.4f, 2.9f),
        FoodItem("Dahi Puri", "MEAL", "SNACK", "🥙", 140, 3.5f, 22.0f, 2.2f),
        FoodItem("Vada Pav", "MEAL", "SNACK", "🍔", 290, 5.0f, 47.2f, 4.7f),
        FoodItem("Pav Bhaji", "MEAL", "SNACK", "🍔", 250, 5.5f, 39.9f, 4.0f),
        FoodItem("Dabeli", "MEAL", "SNACK", "🍔", 230, 4.5f, 37.1f, 3.7f),
        FoodItem("Masala Papad", "MEAL", "SNACK", "🫓", 130, 4.0f, 19.9f, 2.0f),
        FoodItem("Namkeen Mix", "MEAL", "SNACK", "🥜", 450, 10.0f, 71.8f, 7.2f),
        FoodItem("Mathri", "MEAL", "SNACK", "🫓", 400, 6.0f, 65.8f, 6.6f),
        FoodItem("Murukku", "MEAL", "SNACK", "🍘", 430, 6.5f, 70.7f, 7.1f),
        FoodItem("Banana Chips", "MEAL", "SNACK", "🍌", 520, 1.5f, 89.9f, 9.0f),
        FoodItem("Roasted Makhana", "MEAL", "SNACK", "🍿", 350, 10.0f, 54.2f, 5.4f),
        FoodItem("Roasted Chana", "PROTEIN", "SNACK", "🫘", 360, 17.0f, 51.1f, 5.1f),
        FoodItem("Sprouts Chaat", "PROTEIN", "SNACK", "🌱", 120, 7.5f, 15.7f, 1.6f),
        FoodItem("Paneer Tikka Snack", "PROTEIN", "SNACK", "🧀", 250, 14.0f, 33.9f, 3.4f),

        // ── Indian Sweets (occasional) ──
        FoodItem("Gulab Jamun (1 pc)", "MEAL", "SNACK", "🟤", 150, 1.5f, 25.2f, 22.7f),
        FoodItem("Rasgulla (1 pc)", "MEAL", "SNACK", "⚪", 120, 2.0f, 19.6f, 2.0f),
        FoodItem("Jalebi (2 pcs)", "MEAL", "SNACK", "🟡", 300, 1.0f, 51.8f, 46.6f),
        FoodItem("Ladoo (1 pc)", "MEAL", "SNACK", "🟡", 180, 3.0f, 29.4f, 2.9f),
        FoodItem("Barfi (1 pc)", "MEAL", "SNACK", "🟫", 170, 4.0f, 26.9f, 24.2f),

        // ── Drinks ──
        FoodItem("Masala Chai", "MEAL", "SNACK", "☕", 60, 1.5f, 9.4f, 0.9f),
        FoodItem("Lassi (Sweet)", "DAIRY", "SNACK", "🥛", 100, 3.0f, 15.4f, 13.9f),
        FoodItem("Lassi (Salted)", "DAIRY", "SNACK", "🥛", 55, 2.5f, 7.9f, 0.8f),
        FoodItem("Buttermilk (Chaas)", "DAIRY", "SNACK", "🥛", 35, 1.5f, 5.1f, 0.5f),
        FoodItem("Mango Lassi", "DAIRY", "SNACK", "🥭", 120, 3.5f, 18.5f, 1.9f),
        FoodItem("Coconut Water", "MEAL", "SNACK", "🥥", 19, 0.7f, 2.8f, 0.3f),
        FoodItem("Nimbu Pani", "MEAL", "SNACK", "🍋", 25, 0.2f, 4.2f, 0.4f),

        // ── General Snacks ──
        FoodItem("Almonds (30g)", "PROTEIN", "SNACK", "🥜", 579, 21.0f, 86.6f, 8.7f),
        FoodItem("Walnuts (30g)", "PROTEIN", "SNACK", "🥜", 654, 15.0f, 103.9f, 10.4f),
        FoodItem("Peanuts (Roasted)", "PROTEIN", "SNACK", "🥜", 567, 26.0f, 81.0f, 8.1f),
        FoodItem("Trail Mix", "MEAL", "SNACK", "🥜", 462, 13.0f, 71.8f, 7.2f),
        FoodItem("Protein Bar", "PROTEIN", "SNACK", "🍫", 350, 20.0f, 47.2f, 4.7f),
        FoodItem("Dark Chocolate (70%)", "MEAL", "SNACK", "🍫", 600, 8.0f, 99.4f, 89.5f),
        FoodItem("Hummus with Veggies", "MEAL", "SNACK", "🥙", 166, 8.0f, 23.4f, 2.3f),
        FoodItem("Rice Cake", "GRAIN", "SNACK", "🍘", 390, 7.0f, 63.3f, 6.3f),
        FoodItem("Granola Bar", "GRAIN", "SNACK", "🍫", 400, 8.0f, 64.4f, 6.4f),

        // ── Fruits (as snacks) ──
        FoodItem("Apple", "FRUIT", "SNACK", "🍎", 52, 0.3f, 8.9f, 7.1f),
        FoodItem("Banana", "FRUIT", "SNACK", "🍌", 89, 1.1f, 14.8f, 11.8f),
        FoodItem("Strawberries", "FRUIT", "SNACK", "🍓", 32, 0.7f, 5.1f, 4.1f),
        FoodItem("Blueberries", "FRUIT", "SNACK", "🫐", 57, 0.7f, 9.5f, 7.6f),
        FoodItem("Orange", "FRUIT", "SNACK", "🍊", 47, 0.9f, 7.6f, 6.1f),
        FoodItem("Mango", "FRUIT", "SNACK", "🥭", 60, 0.8f, 9.9f, 7.9f),
        FoodItem("Watermelon", "FRUIT", "SNACK", "🍉", 30, 0.6f, 4.8f, 3.8f),
        FoodItem("Grapes", "FRUIT", "SNACK", "🍇", 69, 0.7f, 11.6f, 9.3f),
        FoodItem("Pineapple", "FRUIT", "SNACK", "🍍", 50, 0.5f, 8.4f, 6.7f),
        FoodItem("Kiwi", "FRUIT", "SNACK", "🥝", 61, 1.1f, 9.9f, 7.9f),
        FoodItem("Papaya", "FRUIT", "SNACK", "🍈", 43, 0.5f, 7.2f, 5.8f),
        FoodItem("Guava", "FRUIT", "SNACK", "🍐", 68, 2.6f, 10.1f, 8.1f),
        FoodItem("Pomegranate", "FRUIT", "SNACK", "🍎", 83, 1.7f, 13.3f, 10.6f),
        FoodItem("Chikoo (Sapota)", "FRUIT", "SNACK", "🤎", 83, 0.4f, 14.2f, 11.4f),
        FoodItem("Custard Apple", "FRUIT", "SNACK", "💚", 94, 1.7f, 15.3f, 12.2f)
    )

    // ══════════════════════════════════════════════
    //  ALL FOODS
    // ══════════════════════════════════════════════

    val allFoods: List<FoodItem> = breakfastMeals + lunchDinnerMeals + snacks

    fun getFoodByName(name: String): FoodItem? = allFoods.find { it.name == name }

    fun getFoodsByMealTime(mealTime: String): List<FoodItem> = when (mealTime) {
        "BREAKFAST" -> breakfastMeals
        "LUNCH" -> lunchDinnerMeals
        "DINNER" -> lunchDinnerMeals
        "SNACK" -> snacks
        else -> allFoods
    }

    fun getFoodsByMealTimeAndCategory(mealTime: String, category: String): List<FoodItem> {
        val mealFoods = getFoodsByMealTime(mealTime)
        return if (category == "ALL") mealFoods
        else mealFoods.filter { it.category == category }
    }

    fun getCategoriesForMealTime(mealTime: String): List<String> {
        return getFoodsByMealTime(mealTime)
            .map { it.category }
            .distinct()
    }
}
