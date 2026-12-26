package com.example.data.islamic

/**
 * Complete 26-episode animated Ar-Raheeq Al-Makhtum Seerah cartoon series (covering all 42 chapters in 156 scenes).
 */
object SeerahCartoonDataset {
    val scenes: List<CartoonScene> =
        SeerahCartoonEpisodesPart1.scenes +
            SeerahCartoonEpisodesPart2.scenes +
            SeerahCartoonEpisodesPart3.scenes
}
