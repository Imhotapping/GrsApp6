package com.example.grsapp6

import com.example.grsapp6.R
import com.example.grsapp6.Recipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface RecipeRepository {
    val recipes: StateFlow<List<Recipe>?>
    fun toggleLike(id: String)
    fun addRecipe()
    fun moveItem(from: Int, to: Int)
    fun removeRecipe(id: String): Pair<Recipe, Int>?
    fun restoreRecipe(recipe: Recipe, position: Int)
}

class InMemoryRecipeRepository(
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) : RecipeRepository {

    private val _recipes = MutableStateFlow<List<Recipe>?>(null)
    override val recipes: StateFlow<List<Recipe>?> = _recipes.asStateFlow()

    init {
        scope.launch {
            delay(300)
            _recipes.value = buildInitialRecipes()
        }
    }

    override fun toggleLike(id: String) {
        _recipes.update { list ->
            list?.map { if (it.id == id) it.toggleLike() else it }
        }
    }

    override fun addRecipe() {
        _recipes.update { list -> (list ?: emptyList()) + buildRandomRecipe() }
    }

    override fun moveItem(from: Int, to: Int) {
        _recipes.update { list ->
            if (list == null) return@update null
            if (from !in list.indices || to !in list.indices) return@update list
            list.toMutableList().apply {
                val item = removeAt(from)
                add(to, item)
            }
        }
    }

    override fun removeRecipe(id: String): Pair<Recipe, Int>? {
        val list = _recipes.value ?: return null
        val index = list.indexOfFirst { it.id == id }
        if (index == -1) return null
        val removed = list[index]
        _recipes.update { current -> current?.filterNot { it.id == id } }
        return removed to index
    }

    override fun restoreRecipe(recipe: Recipe, position: Int) {
        _recipes.update { list ->
            if (list == null) return@update null
            if (list.any { it.id == recipe.id }) return@update list
            list.toMutableList().apply { add(position.coerceIn(0, size), recipe) }
        }
    }


    private fun buildInitialRecipes(): List<Recipe> = listOf(
        Recipe.PastaRecipe(
            id = "pasta_carbonara", title = "Карбонара",
            imageResId = R.drawable.pasta_carbonara, cookingTime = "25 мин",
            description = """
                1. Обжарьте гуанчале до хрустящей корочки.
                2. В миске смешайте 3 желтка, тёртый пармезан и перец.
                3. Отварите спагетти аль денте.
                4. Соедините с беконом, снимите с огня, влейте яичную смесь.
                5. Разбавьте водой от пасты до кремовой консистенции.
            """.trimIndent()
        ),
        Recipe.PastaRecipe(
            id = "pasta_bolognese", title = "Болоньезе",
            imageResId = R.drawable.pasta_bolognese, cookingTime = "40 мин",
            description = """
                1. Обжарьте лук, морковь и сельдерей.
                2. Добавьте фарш, готовьте до испарения жидкости.
                3. Влейте вино, дайте выпариться.
                4. Добавьте томаты, тушите 25–30 минут.
                5. Подавайте с пастой и пармезаном.
            """.trimIndent()
        ),
        Recipe.PizzaRecipe(
            id = "pizza_margherita", title = "Пицца Маргарита",
            imageResId = R.drawable.pizza_margherita, ingredientsCount = 6,
            description = """
                1. Разогрейте духовку до 250–280 °C.
                2. Раскатайте тесто, смажьте томатным соусом.
                3. Выложите моцареллу.
                4. Выпекайте 8–12 минут.
                5. Украсьте базиликом перед подачей.
            """.trimIndent()
        ),
        Recipe.PizzaRecipe(
            id = "pizza_pepperoni", title = "Пицца Пепперони",
            imageResId = R.drawable.pizza_pepperoni, ingredientsCount = 7,
            description = """
                1. Раскатайте тесто, смажьте томатным соусом.
                2. Выложите моцареллу и пепперони.
                3. Выпекайте 10–12 минут при 250 °C.
                4. Подавайте с орегано и чили.
            """.trimIndent()
        )
    )

    private fun buildRandomRecipe(): Recipe {
        val stamp = System.nanoTime()
        val pool = listOf(
            Recipe.PastaRecipe(
                id = "pasta_lasagna_$stamp", title = "Лазанья",
                imageResId = R.drawable.pasta_lasagna, cookingTime = "60 мин",
                description = "1. Соус болоньезе и бешамель.\n2. Слоями — тесто, соус, бешамель.\n3. 35 минут при 180 °C."
            ),
            Recipe.PastaRecipe(
                id = "pasta_risotto_$stamp", title = "Ризотто",
                imageResId = R.drawable.pasta_risotto, cookingTime = "35 мин",
                description = "1. Обжарьте лук.\n2. Добавьте рис.\n3. Влейте вино.\n4. Порциями — бульон, помешивая.\n5. Пармезан в конце."
            ),
            Recipe.PizzaRecipe(
                id = "pizza_diavola_$stamp", title = "Пицца Дьябло",
                imageResId = R.drawable.pizza_diavola, ingredientsCount = 6,
                description = "1. Томатный соус.\n2. Моцарелла, острые колбаски, чили.\n3. 10–12 минут при 250 °C."
            ),
            Recipe.PizzaRecipe(
                id = "pizza_carbonara_$stamp", title = "Пицца Карбонара",
                imageResId = R.drawable.pizza_carbonara, ingredientsCount = 7,
                description = "1. Сливочный соус.\n2. Моцарелла, бекон, лук.\n3. 10–12 минут.\n4. Пармезан и перец."
            )
        )
        return pool.random()
    }
}