package gg.techinfo.p56.data

import com.google.gson.annotations.SerializedName

data class Livre(

    @SerializedName("key")
    val id: String,

    @SerializedName("title")
    val titre: String,

    @SerializedName("author_name")
    val auteurs: List<String>? = null,

    @SerializedName("first_publish_year")
    val annee: Int? = null,

    @SerializedName("cover_i")
    val couverture: Int? = null
)

data class ResultatRecherche(
    @SerializedName("docs")
    val livres: List<Livre>
)
