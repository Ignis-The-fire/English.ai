package com.example.data

import com.example.model.AlphabetItem
import com.example.model.Flashcard
import com.example.model.HelperLanguage
import com.example.model.LessonTopic

object AlphabetCatalog {
    val items: List<AlphabetItem> = listOf(
        AlphabetItem('A', 'a', "ah", "Apple", "🍎", 0),
        AlphabetItem('B', 'b', "buh", "Ball", "⚽", 1),
        AlphabetItem('C', 'c', "kuh", "Cat", "🐱", 2),
        AlphabetItem('D', 'd', "duh", "Dog", "🐶", 3),
        AlphabetItem('E', 'e', "eh", "Elephant", "🐘", 4),
        AlphabetItem('F', 'f', "fuh", "Fish", "🐟", 5),
        AlphabetItem('G', 'g', "guh", "Grapes", "🍇", 0),
        AlphabetItem('H', 'h', "huh", "Hat", "🎩", 1),
        AlphabetItem('I', 'i', "ih", "Ice Cream", "🍦", 2),
        AlphabetItem('J', 'j', "juh", "Juice", "🧃", 3),
        AlphabetItem('K', 'k', "kuh", "Kite", "🪁", 4),
        AlphabetItem('L', 'l', "luh", "Lion", "🦁", 5),
        AlphabetItem('M', 'm', "muh", "Monkey", "🐵", 0),
        AlphabetItem('N', 'n', "nuh", "Nest", "🪺", 1),
        AlphabetItem('O', 'o', "oh", "Orange", "🍊", 2),
        AlphabetItem('P', 'p', "puh", "Panda", "🐼", 3),
        AlphabetItem('Q', 'q', "kwuh", "Queen", "👑", 4),
        AlphabetItem('R', 'r', "ruh", "Rainbow", "🌈", 5),
        AlphabetItem('S', 's', "sss", "Sun", "☀️", 0),
        AlphabetItem('T', 't', "tuh", "Tiger", "🐯", 1),
        AlphabetItem('U', 'u', "uh", "Umbrella", "☂️", 2),
        AlphabetItem('V', 'v', "vuh", "Van", "🚐", 3),
        AlphabetItem('W', 'w', "wuh", "Whale", "🐋", 4),
        AlphabetItem('X', 'x', "ks", "Xylophone", "🎵", 5),
        AlphabetItem('Y', 'y', "yuh", "Yo-yo", "🪀", 0),
        AlphabetItem('Z', 'z', "zzz", "Zebra", "🦓", 1)
    )

    fun starterCardsForOffline(topic: LessonTopic, language: HelperLanguage): List<Flashcard> {
        return when (topic) {
            LessonTopic.ANIMALS -> listOf(
                Flashcard("Dog", tr(language, "Kuchuk", "Собака", "Perro", "A friendly pet"), "🐶", "/dɒɡ/", "I see a happy dog."),
                Flashcard("Cat", tr(language, "Mushuk", "Кошка", "Gato", "A soft pet"), "🐱", "/kæt/", "The cat likes milk."),
                Flashcard("Bird", tr(language, "Qush", "Птица", "Pájaro", "It can fly"), "🐦", "/bɜːrd/", "The blue bird can fly."),
                Flashcard("Fish", tr(language, "Baliq", "Рыба", "Pez", "It swims in water"), "🐟", "/fɪʃ/", "A little fish swims."),
                Flashcard("Lion", tr(language, "Sher", "Лев", "León", "A big wild cat"), "🦁", "/ˈlaɪən/", "The lion is very strong.")
            )
            LessonTopic.COLORS -> listOf(
                Flashcard("Red", tr(language, "Qizil", "Красный", "Rojo", "Like an apple"), "🔴", "/red/", "The apple is red."),
                Flashcard("Blue", tr(language, "Ko'k", "Синий", "Azul", "Like the sky"), "🔵", "/bluː/", "Look at the blue sky."),
                Flashcard("Yellow", tr(language, "Sariq", "Жёлтый", "Amarillo", "Like the sun"), "🟡", "/ˈjeloʊ/", "The sun is yellow."),
                Flashcard("Green", tr(language, "Yashil", "Зелёный", "Verde", "Like grass"), "🟢", "/ɡriːn/", "Green leaves grow on trees."),
                Flashcard("Orange", tr(language, "To'q sariq", "Оранжевый", "Naranja", "Like an orange"), "🟠", "/ˈɔːrɪndʒ/", "I like my orange ball.")
            )
            LessonTopic.NUMBERS -> listOf(
                Flashcard("One", tr(language, "Bir", "Один", "Uno", "Number 1"), "1️⃣", "/wʌn/", "I have one nose."),
                Flashcard("Two", tr(language, "Ikki", "Два", "Dos", "Number 2"), "2️⃣", "/tuː/", "I have two hands."),
                Flashcard("Three", tr(language, "Uch", "Три", "Tres", "Number 3"), "3️⃣", "/θriː/", "Three ducks are swimming."),
                Flashcard("Four", tr(language, "To'rt", "Четыре", "Cuatro", "Number 4"), "4️⃣", "/fɔːr/", "The cat has four paws."),
                Flashcard("Five", tr(language, "Besh", "Пять", "Cinco", "Number 5"), "5️⃣", "/faɪv/", "I can count to five!")
            )
            LessonTopic.FOOD -> listOf(
                Flashcard("Apple", tr(language, "Olma", "Яблоко", "Manzana", "A sweet fruit"), "🍎", "/ˈæpəl/", "I eat a sweet apple."),
                Flashcard("Bread", tr(language, "Non", "Хлеб", "Pan", "Warm baked food"), "🍞", "/bred/", "We share warm bread."),
                Flashcard("Milk", tr(language, "Sut", "Молоко", "Leche", "A white drink"), "🥛", "/mɪlk/", "Drink a glass of milk."),
                Flashcard("Cake", tr(language, "Tort", "Торт", "Pastel", "A birthday treat"), "🎂", "/keɪk/", "This cake is yummy!"),
                Flashcard("Banana", tr(language, "Banan", "Банан", "Plátano", "A yellow fruit"), "🍌", "/bəˈnænə/", "Monkeys love yellow bananas.")
            )
            LessonTopic.FAMILY -> listOf(
                Flashcard("Mom", tr(language, "Ona", "Мама", "Mamá", "Mother"), "👩", "/mɒm/", "I love my mom."),
                Flashcard("Dad", tr(language, "Ota", "Папа", "Papá", "Father"), "👨", "/dæd/", "My dad plays with me."),
                Flashcard("Sister", tr(language, "Opa / Singil", "Сестра", "Hermana", "Girl sibling"), "👧", "/ˈsɪstər/", "My sister likes to draw."),
                Flashcard("Brother", tr(language, "Aka / Uka", "Брат", "Hermano", "Boy sibling"), "👦", "/ˈbrʌðər/", "My brother runs fast."),
                Flashcard("Baby", tr(language, "Chaqaloq", "Малыш", "Bebé", "A tiny child"), "👶", "/ˈbeɪbi/", "The little baby is smiling.")
            )
            LessonTopic.GREETINGS -> listOf(
                Flashcard("Hello", tr(language, "Salom", "Привет", "Hola", "Say hi"), "👋", "/həˈloʊ/", "Hello, my friend!"),
                Flashcard("Thank you", tr(language, "Rahmat", "Спасибо", "Gracias", "Be polite"), "🙏", "/ˈθæŋk juː/", "Thank you for the toy."),
                Flashcard("Please", tr(language, "Iltimos", "Пожалуйста", "Por favor", "Ask nicely"), "🌟", "/pliːz/", "Water, please!"),
                Flashcard("Good morning", tr(language, "Xayrli tong", "Доброе утро", "Buenos días", "Morning greeting"), "☀️", "/ɡʊd ˈmɔːrnɪŋ/", "Good morning, Mom!"),
                Flashcard("Goodbye", tr(language, "Xayr", "Пока", "Adiós", "When leaving"), "🫶", "/ɡʊdˈbaɪ/", "Goodbye, see you soon!")
            )
        }
    }

    private fun tr(
        lang: HelperLanguage,
        uz: String,
        ru: String,
        es: String,
        en: String
    ): String = when (lang) {
        HelperLanguage.UZBEK -> uz
        HelperLanguage.RUSSIAN -> ru
        HelperLanguage.SPANISH -> es
        HelperLanguage.ENGLISH_ONLY -> en
    }
}
