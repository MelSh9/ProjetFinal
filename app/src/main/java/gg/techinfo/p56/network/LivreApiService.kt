package gg.techinfo.p56.network

import gg.techinfo.p56.data.ResultatRecherche
import retrofit2.http.GET
import retrofit2.http.Query

interface LivreApiService {

    @GET("search.json")
    suspend fun getLivres(
        @Query("q") recherche: String,
        @Query("limit") limite: Int = 20,
        @Query("fields") champs: String =
            "key,title,author_name,first_publish_year,cover_i"
    ): ResultatRecherche
}
