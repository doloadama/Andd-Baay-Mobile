package com.example.core.network

import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

// --- API DTO Data Classes ---

@JsonClass(generateAdapter = true)
data class TokenResponse(
    val access: String,
    val refresh: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val username: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: OptionalString = null, 
    val role: String,
    val telephone: String? = null
)

typealias OptionalString = String?

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val telephone: String? = null
)

@JsonClass(generateAdapter = true)
data class FermeResponse(
    val id: String,
    val nom: String,
    val region: String,
    val superficie_totale: Double,
    val owner: String,
    val membres_count: Int,
    val projets_count: Int,
    val date_creation: String
)

@JsonClass(generateAdapter = true)
data class CreateFermeRequest(
    val nom: String,
    val region: String,
    val superficie_totale: Double,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@JsonClass(generateAdapter = true)
data class ProjetResponse(
    val id: String,
    val nom: String,
    val culture: String,
    val superficie: Double,
    val statut: String, // en_cours, en_pause, cloture
    val etat_vegetatif: Int, // 1..5 stars
    val date_semis: String,
    val date_recolte_prevue: String
)

@JsonClass(generateAdapter = true)
data class CreateProjetRequest(
    val nom: String,
    val culture: String,
    val superficie: Double,
    val date_semis: String
)

@JsonClass(generateAdapter = true)
data class TacheResponse(
    val id: String,
    val titre: String,
    val description: String,
    val projet_id: String,
    val projet_nom: String,
    val echeance: String,
    val statut: String, // a_faire, terminee
    val assignee: String
)

@JsonClass(generateAdapter = true)
data class CreateTacheRequest(
    val titre: String,
    val description: String,
    val projet: String,
    val echeance: String,
    val assignee: String
)

@JsonClass(generateAdapter = true)
data class UpdateTacheStatutRequest(
    val statut: String
)

@JsonClass(generateAdapter = true)
data class UpdateEtatVegetatifRequest(
    val etat_vegetatif: Int
)

@JsonClass(generateAdapter = true)
data class PrevisionResponse(
    val id: String,
    val produit: String,
    val min_prevu_kg: Double,
    val max_prevu_kg: Double,
    val confiance_pct: Double,
    val date_calcul: String
)

@JsonClass(generateAdapter = true)
data class MarketPriceResponse(
    val id: String,
    val produit: String,
    val prix_moyen: Double,
    val variation_pct: Double,
    val region: String,
    val marche: String,
    val date: String
)

@JsonClass(generateAdapter = true)
data class MarketAlertResponse(
    val id: String,
    val produit: String,
    val variation_pct: Double,
    val niveau: String, // warning, critique
    val message: String,
    val date: String
)

@JsonClass(generateAdapter = true)
data class ArticleResponse(
    val id: String,
    val titre: String,
    val description: String,
    val source: String, // ANACIM, FAO, Ministry
    val categorie: String,
    val url: String,
    val image_url: String? = null,
    val date: String
)

@JsonClass(generateAdapter = true)
data class DiagnosticResponse(
    val task_id: String,
    val status: String, // pending, done, error
    val maladie: String? = null,
    val confiance: Double? = null,
    val recommandation: String? = null
)

@JsonClass(generateAdapter = true)
data class VoiceAssistantResponse(
    val transcription_wo: String,
    val traduction_fr: String,
    val reponse_fr: String,
    val reponse_wo: String,
    val audio_url: String? = null
)

@JsonClass(generateAdapter = true)
data class ChatConversation(
    val id: String,
    val nom_groupe: String,
    val dernier_message: String,
    val timestamp: String,
    val unread_count: Int
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val id: String,
    val auteur_nom: String,
    val contenu: String,
    val timestamp: String,
    val audio_url: String? = null
)

@JsonClass(generateAdapter = true)
data class DashboardResponse(
    val meteo_temperature: Double,
    val meteo_description: String,
    val meteo_conseil: String,
    val alertes_prix_count: Int,
    val taches_du_jour_count: Int,
    val rendement_estime_total_kg: Int
)

@JsonClass(generateAdapter = true)
data class PaginatedList<T>(
    val count: Int,
    val page: Int,
    val page_size: Int,
    val pages: Int,
    val results: List<T>
)

// --- Retrofit API Service Service ---

interface ApiService {
    @POST("api/token/")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @POST("api/mobile/auth/register/")
    suspend fun register(@Body request: RegisterRequest): UserProfile

    @GET("api/mobile/dashboard/")
    suspend fun getDashboard(@Query("ferme_id") fermeId: String?): DashboardResponse

    // Fermes
    @GET("api/mobile/fermes/")
    suspend fun getFermes(): PaginatedList<FermeResponse>

    @POST("api/mobile/fermes/")
    suspend fun createFerme(@Body request: CreateFermeRequest): FermeResponse

    @DELETE("api/mobile/fermes/{id}/")
    suspend fun deleteFerme(@Path("id") id: String)

    // Projets
    @GET("api/mobile/fermes/{fermeId}/projets/")
    suspend fun getProjets(@Path("fermeId") fermeId: String): PaginatedList<ProjetResponse>

    @POST("api/mobile/projets/")
    suspend fun createProjet(@Body request: CreateProjetRequest): ProjetResponse

    @PATCH("api/mobile/projet-produits/{id}/etat/")
    suspend fun updateEtatVegetatif(@Path("id") projectId: String, @Body request: UpdateEtatVegetatifRequest): TacheResponse

    // Taches
    @GET("api/v1/taches/")
    suspend fun getTaches(
        @Query("assignee") assignee: String = "me",
        @Query("statut") statut: String? = null
    ): List<TacheResponse>

    @POST("api/v1/taches/")
    suspend fun createTache(@Body request: CreateTacheRequest): TacheResponse

    @PATCH("api/v1/taches/{id}/statut/")
    suspend fun updateTacheStatut(@Path("id") id: String, @Body request: UpdateTacheStatutRequest): TacheResponse

    // Market Prices
    @GET("api/mobile/prix/")
    suspend fun getMarketPrices(
        @Query("produit") produit: String?,
        @Query("region") region: String?,
        @Query("periode") period: Int = 30
    ): PaginatedList<MarketPriceResponse>

    @GET("api/mobile/prix/alertes/")
    suspend fun getPriceAlertes(
        @Query("niveau") level: String = "warning",
        @Query("jours") days: Int = 7
    ): PaginatedList<MarketAlertResponse>

    // Actualités
    @GET("api/mobile/actualites/")
    suspend fun getActualites(
        @Query("source") source: String?,
        @Query("categorie") category: String?
    ): PaginatedList<ArticleResponse>

    // Yield Previsions
    @GET("api/v1/previsions/")
    suspend fun getPrevisions(@Query("projet_produit") projectProductId: String): List<PrevisionResponse>

    // Diagnostic
    @Multipart
    @POST("api/v1/diagnostic/")
    suspend fun uploadDiagnostic(
        @Part image: MultipartBody.Part,
        @Part("symptomes") symptoms: RequestBody
    ): DiagnosticResponse

    @GET("api/v1/diagnostic/{task_id}/")
    suspend fun checkDiagnostic(@Path("task_id") taskId: String): DiagnosticResponse

    // Audio upload
    @Multipart
    @POST("api/v1/assistant-vocal/")
    suspend fun uploadVocal(@Part audio: MultipartBody.Part): VoiceAssistantResponse
}
