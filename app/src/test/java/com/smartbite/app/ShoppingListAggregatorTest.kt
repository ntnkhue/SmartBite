package com.smartbite.app

import com.smartbite.app.data.local.dao.MealPlanDao
import com.smartbite.app.data.local.dao.RecipeDao
import com.smartbite.app.data.local.dao.ShoppingDao
import com.smartbite.app.data.local.entity.IngredientEntity
import com.smartbite.app.data.local.entity.MealPlanEntity
import com.smartbite.app.data.local.entity.MealPlanWithRecipe
import com.smartbite.app.data.local.entity.RecipeEntity
import com.smartbite.app.data.local.entity.RecipeIngredientCrossRef
import com.smartbite.app.data.local.entity.RecipeIngredientDetail
import com.smartbite.app.data.local.entity.ShoppingItemEntity
import com.smartbite.app.data.repository.ShoppingRepository
import com.smartbite.app.domain.logic.ShoppingListAggregator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListAggregatorTest {

    private fun makeRecipe(id: Int, name: String) = RecipeEntity(
        recipeId = id,
        name = name,
        description = "",
        imageResName = "img_$id",
        prepTimeMinutes = 20,
        calories = 350,
        protein = 30f,
        carbs = 20f,
        fat = 10f,
        category = "Món chính",
        instructionsJson = "[]"
    )

    @Test
    fun tc03_mergesSameIngredientAndUnitAcrossMealsWithServingsScaling() {
        val r1 = makeRecipe(1, "Ức gà áp chảo")
        val r2 = makeRecipe(2, "Cơm gà xào nấm")
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, dayOfWeek = 1, "LUNCH", 1, servings = 1), r1),
            MealPlanWithRecipe(MealPlanEntity(2, dayOfWeek = 3, "DINNER", 2, servings = 2), r2)
        )
        val details = mapOf(
            1 to listOf(RecipeIngredientDetail(1, 10, "Thịt gà", "Thịt cá", 200f, "g")),
            2 to listOf(RecipeIngredientDetail(2, 10, "Thịt gà", "Thịt cá", 150f, "g"))
        )

        val result = ShoppingListAggregator.aggregate(plans, details)

        // 200g * 1 + 150g * 2 = 500g
        assertEquals(1, result.size)
        assertEquals("Thịt gà", result[0].ingredientName)
        assertEquals(500f, result[0].quantity, 0.01f)
        assertEquals("g", result[0].unit)
        assertFalse(result[0].isManual)
        assertFalse(result[0].isChecked)
    }

    @Test
    fun normalizesCaseAndWhitespaceWhenMerging() {
        val r1 = makeRecipe(1, "Món 1")
        val r2 = makeRecipe(2, "Món 2")
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, 1, "LUNCH", 1, servings = 1), r1),
            MealPlanWithRecipe(MealPlanEntity(2, 2, "DINNER", 2, servings = 1), r2)
        )
        val details = mapOf(
            1 to listOf(RecipeIngredientDetail(1, 10, "  Cà Chua ", "Rau củ", 2f, " QUẢ ")),
            2 to listOf(RecipeIngredientDetail(2, 11, "cà chua", "Rau củ", 3f, "quả"))
        )

        val result = ShoppingListAggregator.aggregate(plans, details)

        assertEquals(1, result.size)
        assertEquals(5f, result[0].quantity, 0.01f)
        assertEquals("quả", result[0].unit)
    }

    @Test
    fun keepsDifferentUnitsSeparateForSameIngredientName() {
        val r1 = makeRecipe(1, "Món 1")
        val r2 = makeRecipe(2, "Món 2")
        val plans = listOf(
            MealPlanWithRecipe(MealPlanEntity(1, 1, "BREAKFAST", 1, servings = 1), r1),
            MealPlanWithRecipe(MealPlanEntity(2, 1, "DINNER", 2, servings = 1), r2)
        )
        val details = mapOf(
            1 to listOf(RecipeIngredientDetail(1, 1, "Trứng gà", "Thịt cá", 3f, "quả")),
            2 to listOf(RecipeIngredientDetail(2, 1, "Trứng gà", "Thịt cá", 150f, "g"))
        )

        val result = ShoppingListAggregator.aggregate(plans, details)

        assertEquals(2, result.size)
        assertEquals(setOf("quả", "g"), result.map { it.unit }.toSet())
    }

    @Test
    fun emptyMealPlans_returnsEmptyShoppingList() {
        val result = ShoppingListAggregator.aggregate(emptyList(), emptyMap())
        assertTrue(result.isEmpty())
    }

    @Test
    fun tc04_regenerateReplacesAutoItemsAndPreservesManualItems() = runTest {
        val fakeShoppingDao = FakeShoppingDao(
            initialItems = listOf(
                ShoppingItemEntity(1, "Cà rốt cũ", 100f, "g", "Rau củ", isChecked = false, isManual = false),
                ShoppingItemEntity(2, "Sữa tươi", 1000f, "ml", "Khác", isChecked = false, isManual = true)
            )
        )
        val r1 = makeRecipe(1, "Ức gà")
        val fakeMealPlanDao = FakeMealPlanDao(
            plans = listOf(MealPlanWithRecipe(MealPlanEntity(1, 1, "LUNCH", 1, servings = 2), r1))
        )
        val fakeRecipeDao = FakeRecipeDao(
            details = listOf(RecipeIngredientDetail(1, 10, "Thịt gà", "Thịt cá", 200f, "g"))
        )

        val repository = ShoppingRepository(fakeShoppingDao, fakeMealPlanDao, fakeRecipeDao)
        repository.generateFromWeeklyPlan()

        val items = repository.observeAllShoppingItems().first()
        assertEquals(2, items.size)
        assertTrue(items.none { it.ingredientName == "Cà rốt cũ" })
        assertTrue(items.any { it.ingredientName == "Sữa tươi" && it.quantity == 1000f && it.isManual })
        assertTrue(items.any { it.ingredientName == "Thịt gà" && it.quantity == 400f && !it.isManual })
    }

    // --- Fake DAOs chạy thuần JVM để kiểm chứng ShoppingRepository ---

    private class FakeShoppingDao(initialItems: List<ShoppingItemEntity>) : ShoppingDao {
        private val itemsFlow = MutableStateFlow(initialItems)
        private var nextId = (initialItems.maxOfOrNull { it.itemId } ?: 0) + 1

        override fun observeAllShoppingItems(): Flow<List<ShoppingItemEntity>> = itemsFlow

        override suspend fun insertShoppingItem(item: ShoppingItemEntity): Long {
            val id = if (item.itemId == 0) nextId++ else item.itemId
            itemsFlow.value = itemsFlow.value + item.copy(itemId = id)
            return id.toLong()
        }

        override suspend fun insertShoppingItems(items: List<ShoppingItemEntity>) {
            val withIds = items.map { item ->
                val id = if (item.itemId == 0) nextId++ else item.itemId
                item.copy(itemId = id)
            }
            itemsFlow.value = itemsFlow.value + withIds
        }

        override suspend fun updateShoppingItem(item: ShoppingItemEntity) {
            itemsFlow.value = itemsFlow.value.map { if (it.itemId == item.itemId) item else it }
        }

        override suspend fun updateChecked(itemId: Int, isChecked: Boolean) {
            itemsFlow.value = itemsFlow.value.map {
                if (it.itemId == itemId) it.copy(isChecked = isChecked) else it
            }
        }

        override suspend fun deleteShoppingItem(item: ShoppingItemEntity) {
            itemsFlow.value = itemsFlow.value.filterNot { it.itemId == item.itemId }
        }

        override suspend fun deleteCheckedItems() {
            itemsFlow.value = itemsFlow.value.filterNot { it.isChecked }
        }

        override suspend fun deleteAutoGeneratedItems() {
            itemsFlow.value = itemsFlow.value.filter { it.isManual }
        }
    }

    private class FakeMealPlanDao(
        private val plans: List<MealPlanWithRecipe>
    ) : MealPlanDao {
        override fun observeAllMealPlansWithRecipe(): Flow<List<MealPlanWithRecipe>> = flowOf(plans)
        override fun observeMealPlansByDay(dayOfWeek: Int): Flow<List<MealPlanWithRecipe>> =
            flowOf(plans.filter { it.mealPlan.dayOfWeek == dayOfWeek })
        override suspend fun getAllMealPlansOnce(): List<MealPlanEntity> = plans.map { it.mealPlan }
        override suspend fun insertMealPlan(plan: MealPlanEntity): Long = 1L
        override suspend fun updateMealPlan(plan: MealPlanEntity) = Unit
        override suspend fun deleteMealPlan(plan: MealPlanEntity) = Unit
        override suspend fun deleteMealPlanById(planId: Int) = Unit
        override suspend fun clearAllMealPlans() = Unit
    }

    private class FakeRecipeDao(
        private val details: List<RecipeIngredientDetail>
    ) : RecipeDao {
        override fun observeAllRecipes(): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override fun observeFavoriteRecipes(): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override fun observeRecipeById(recipeId: Int): Flow<RecipeEntity?> = flowOf(null)
        override fun observeAllIngredients(): Flow<List<IngredientEntity>> = flowOf(emptyList())
        override fun observeRecipeIngredients(recipeId: Int): Flow<List<RecipeIngredientCrossRef>> = flowOf(emptyList())
        override fun observeAllCrossRefs(): Flow<List<RecipeIngredientCrossRef>> = flowOf(emptyList())
        override fun searchRecipesByName(query: String): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override fun observeRecipesByCategory(category: String): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override fun observeQuickRecipes(maxMinutes: Int): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override fun observeFilteredRecipes(
            query: String,
            category: String?,
            maxPrepTime: Int?
        ): Flow<List<RecipeEntity>> = flowOf(emptyList())
        override suspend fun updateFavorite(id: Int, isFav: Boolean) = Unit
        override suspend fun countRecipes(): Int = 0
        override suspend fun findIngredientIdByName(name: String): Int? = null
        override suspend fun getIngredientByName(name: String): IngredientEntity? = null
        override suspend fun insertRecipe(recipe: RecipeEntity): Long = 1L
        override suspend fun insertIngredient(ingredient: IngredientEntity): Long = 1L
        override suspend fun insertCrossRef(crossRef: RecipeIngredientCrossRef) = Unit
        override suspend fun insertRecipeIngredients(crossRefs: List<RecipeIngredientCrossRef>) = Unit
        override suspend fun deleteRecipeById(id: Int) = Unit
        override fun observeIngredientsForRecipe(recipeId: Int): Flow<List<RecipeIngredientDetail>> =
            flowOf(details.filter { it.recipeId == recipeId })
        override suspend fun getAllRecipeIngredientDetails(): List<RecipeIngredientDetail> = details
        override fun observeAllRecipeIngredientDetails(): Flow<List<RecipeIngredientDetail>> = flowOf(details)
    }
}