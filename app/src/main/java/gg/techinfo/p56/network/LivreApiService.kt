package gg.techinfo.p56.network

import com.google.gson.JsonObject
import gg.techinfo.p56.data.ResultatRecherche
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Path

interface LivreApiService {

    @GET("search.json")
    suspend fun getLivres(
        @Query("q") recherche: String,
        @Query("limit") limite: Int = 20,
        @Query("fields") champs: String =
            "key,title,author_name,first_publish_year,cover_i"
    ): ResultatRecherche

    @GET("works/{id}.json")
    suspend fun getDetailsLivre(
        @Path("id") id: String
    ): JsonObject
}