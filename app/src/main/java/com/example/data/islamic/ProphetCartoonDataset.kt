package com.example.data.islamic

/**
 * Complete 23-episode animated Stories of the Prophets (Qasas al-Anbiya) cartoon series (161 rich scenes).
 */
object ProphetCartoonDataset {
    val scenes: List<CartoonScene> =
        ProphetCartoonEpisodesPart1.scenes +
            ProphetCartoonEpisodesPart2.scenes +
            ProphetCartoonEpisodesPart3.scenes
}
