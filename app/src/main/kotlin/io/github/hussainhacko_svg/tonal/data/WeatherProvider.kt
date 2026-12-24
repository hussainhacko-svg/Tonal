package io.github.hussainhacko_svg.tonal.data

/** One result of a city search. [region] tells places with the same name apart. */
data class FoundPlace(val place: Place, val region: String)

/** Where weather comes from. Both functions throw an [java.io.IOException] when there is no usable answer. */
interface WeatherProvider {
    suspend fun forecast(place: Place, now: Long): Weather

    /** [language] is a two-letter code for the names in the results. */
    suspend fun search(query: String, language: String): List<FoundPlace>
}
