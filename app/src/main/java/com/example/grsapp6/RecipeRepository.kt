package com.example.grsapp6

object RecipeRepository {

    fun getInitialRecipes(): List<Recipe> = listOf(
        Recipe.PastaRecipe(
            id = "pasta_carbonara",
            title = "Карбонара",
            imageResId = R.drawable.pasta_carbonara,
            cookingTime = "25 мин",
            description = """
            1. Обжарьте гуанчале (или бекон) на сковороде до хрустящей корочки.
            2. В миске смешайте 3 желтка, 2 ст. л. тёртого пармезана и щепотку чёрного перца.
            3. Отварите спагетти аль денте (1 минуту меньше, чем указано на упаковке).
            4. Слейте воду, оставив полстакана. Соедините горячие спагетти с беконом.
            5. Снимите сковороду с огня, влейте яичную смесь и перемешайте, добавляя воду от пасты до кремовой консистенции.
            6. Подавайте сразу, посыпав пармезаном и перцем.
        """.trimIndent()
        ),
        Recipe.PastaRecipe(
            id = "pasta_bolognese",
            title = "Болоньезе",
            imageResId = R.drawable.pasta_bolognese,
            cookingTime = "40 мин",
            description = """
            1. Обжарьте мелко нарезанный лук, морковь и сельдерей на оливковом масле 5–7 минут.
            2. Добавьте фарш и готовьте, пока не испарится жидкость.
            3. Влейте стакан красного вина и дайте выпариться.
            4. Добавьте томаты в собственном соку, соль, перец и тушите 25–30 минут.
            5. Отварите пасту, соедините с соусом и прогрейте 1 минуту.
            6. Подавайте с тёртым пармезаном и свежим базиликом.
        """.trimIndent()
        ),
        Recipe.PizzaRecipe(
            id = "pizza_margherita",
            title = "Пицца Маргарита",
            imageResId = R.drawable.pizza_margherita,
            ingredientsCount = 6,
            description = """
            1. Разогрейте духовку до максимальной температуры (250–280 °C).
            2. Раскатайте тесто в тонкий круг, оставив бортик.
            3. Смажьте томатным соусом, выложите кусочки моцареллы.
            4. Выпекайте 8–12 минут до золотистого бортика.
            5. Достаньте и сразу украсьте свежими листьями базилика.
            6. Сбрызните оливковым маслом перед подачей.
        """.trimIndent()
        ),
        Recipe.PizzaRecipe(
            id = "pizza_pepperoni",
            title = "Пицца Пепперони",
            imageResId = R.drawable.pizza_pepperoni,
            ingredientsCount = 7,
            description = """
            1. Разогрейте духовку до 250 °C.
            2. Раскатайте тесто, смажьте томатным соусом.
            3. Выложите слой моцареллы и кружочки пепперони.
            4. Выпекайте 10–12 минут.
            5. Подавайте с щепоткой орегано и хлопьями чили.
        """.trimIndent()
        )
    )

    fun randomRecipe(): Recipe {
        val stamp = System.nanoTime()
        val pool = listOf(
            Recipe.PastaRecipe(
                id = "pasta_lasagna_$stamp",
                title = "Лазанья",
                imageResId = R.drawable.pasta_lasagna,
                cookingTime = "60 мин",
                description = "1. Приготовьте соус болоньезе и бешамель.\n2. Слоями выложите листы теста, соус и бешамель.\n3. Выпекайте 35 минут при 180 °C.\n4. Дайте постоять 10 минут перед нарезкой."
            ),
            Recipe.PastaRecipe(
                id = "pasta_risotto_$stamp",
                title = "Ризотто",
                imageResId = R.drawable.pasta_risotto,
                cookingTime = "35 мин",
                description = "1. Обжарьте лук на сливочном масле.\n2. Добавьте рис и обжаривайте 1–2 минуты.\n3. Влейте вино, дайте выпариться.\n4. Порциями добавляйте горячий бульон, помешивая, 18–20 минут.\n5. В конце вмешайте пармезан и сливочное масло."
            ),
            Recipe.PizzaRecipe(
                id = "pizza_diavola_$stamp",
                title = "Пицца Дьябло",
                imageResId = R.drawable.pizza_diavola,
                ingredientsCount = 6,
                description = "1. Раскатайте тесто и смажьте томатным соусом.\n2. Выложите моцареллу, острые колбаски и перец чили.\n3. Выпекайте 10–12 минут при 250 °C.\n4. Подавайте с орегано."
            ),
            Recipe.PizzaRecipe(
                id = "pizza_carbonara_$stamp",
                title = "Пицца Карбонара",
                imageResId = R.drawable.pizza_carbonara,
                ingredientsCount = 7,
                description = "1. Смажьте тесто сливочным соусом.\n2. Выложите моцареллу, бекон и лук.\n3. Выпекайте 10–12 минут.\n4. Перед подачей посыпьте пармезаном и чёрным перцем."
            )
        )
        return pool.random()
    }
}